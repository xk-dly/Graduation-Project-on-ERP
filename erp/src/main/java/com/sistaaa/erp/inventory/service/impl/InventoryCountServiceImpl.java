package com.sistaaa.erp.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.inventory.dto.CountDTO;
import com.sistaaa.erp.inventory.dto.CountItemDTO;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.entity.Inventory;
import com.sistaaa.erp.inventory.entity.InventoryCount;
import com.sistaaa.erp.inventory.entity.InventoryCountItem;
import com.sistaaa.erp.inventory.mapper.InventoryCountItemMapper;
import com.sistaaa.erp.inventory.mapper.InventoryCountMapper;
import com.sistaaa.erp.inventory.mapper.StockInventoryMapper;
import com.sistaaa.erp.inventory.service.InventoryCountService;
import com.sistaaa.erp.inventory.service.InventorySupport;
import com.sistaaa.erp.inventory.vo.CountItemVO;
import com.sistaaa.erp.inventory.vo.InventoryCountVO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class InventoryCountServiceImpl extends ServiceImpl<InventoryCountMapper, InventoryCount>
        implements InventoryCountService {

    private static final String[] STATUS_TEXT = {"草稿", "盘点中", "待审核", "已完成", "已取消"};

    private final InventoryCountItemMapper itemMapper;
    private final StockInventoryMapper inventoryMapper;
    private final InventorySupport support;
    private final CodingRuleService codingRuleService;

    public InventoryCountServiceImpl(InventoryCountItemMapper itemMapper,
                                     StockInventoryMapper inventoryMapper,
                                     InventorySupport support,
                                     CodingRuleService codingRuleService) {
        this.itemMapper = itemMapper;
        this.inventoryMapper = inventoryMapper;
        this.support = support;
        this.codingRuleService = codingRuleService;
    }

    @Override
    public PageResult<InventoryCountVO> pageCounts(InventoryQueryDTO query) {
        QueryWrapper<InventoryCount> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("count_no", query.getKeyword().trim());
        }
        if (query.getWarehouseId() != null) {
            wrapper.eq("warehouse_id", query.getWarehouseId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("count_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("count_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<InventoryCount> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<InventoryCount> rows = result.getRecords();
        Map<Long, List<InventoryCountItem>> itemMap = loadItems(rows.stream()
                .map(InventoryCount::getId).collect(Collectors.toSet()));
        Map<Long, Item> items = support.items(itemMap.values().stream()
                .flatMap(Collection::stream).map(InventoryCountItem::getItemId).toList());
        Map<Long, Warehouse> warehouses = support.warehouses(rows.stream()
                .map(InventoryCount::getWarehouseId).toList());
        Map<Long, WarehouseLocation> locations = support.locations(itemMap.values().stream()
                .flatMap(Collection::stream).map(InventoryCountItem::getLocationId).toList());
        Map<Long, Employee> employees = support.employees(rows.stream()
                .map(InventoryCount::getOperatorId).toList());
        Map<Long, SysDept> depts = support.depts(rows.stream()
                .map(InventoryCount::getDeptId).toList());
        List<InventoryCountVO> list = rows.stream()
                .map(row -> toVO(row, itemMap.getOrDefault(row.getId(), List.of()),
                        items, warehouses, locations, employees, depts))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public InventoryCountVO getCount(Long id) {
        InventoryCount count = getById(id);
        if (count == null) {
            throw new ServiceException("盘点单不存在");
        }
        List<InventoryCountItem> items = itemMapper.selectList(new QueryWrapper<InventoryCountItem>()
                .eq("count_id", id).orderByAsc("id"));
        return toVO(count, items,
                support.items(items.stream().map(InventoryCountItem::getItemId).toList()),
                support.warehouses(List.of(count.getWarehouseId())),
                support.locations(items.stream().map(InventoryCountItem::getLocationId).toList()),
                support.employees(List.of(count.getOperatorId() == null ? 0L : count.getOperatorId())),
                support.depts(List.of(count.getDeptId() == null ? 0L : count.getDeptId())));
    }

    @Override
    @Transactional
    public InventoryCountVO createCount(CountDTO dto) {
        support.requireWarehouse(dto.getWarehouseId());
        InventoryCount count = new InventoryCount();
        String no = dto.getCountNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("inventory_counts");
        }
        if (count(new QueryWrapper<InventoryCount>().eq("count_no", no)) > 0) {
            throw new ServiceException("盘点单号已存在");
        }
        count.setRecordId(RecordIdGenerator.generate("inventory_counts", no));
        apply(count, dto);
        count.setCountNo(no);
        count.setStatus(0);
        save(count);
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            generateItems(count);
        } else {
            saveItems(count.getId(), dto.getWarehouseId(), dto.getItems());
        }
        return getCount(count.getId());
    }

    @Override
    @Transactional
    public InventoryCountVO updateCount(Long id, CountDTO dto) {
        InventoryCount count = getById(id);
        if (count == null) {
            throw new ServiceException("盘点单不存在");
        }
        if (count.getStatus() != 0 && count.getStatus() != 1) {
            throw new ServiceException("只有草稿或盘点中的盘点单可以修改");
        }
        if (StringUtils.hasText(dto.getCountNo()) && !dto.getCountNo().equals(count.getCountNo())
                && count(new QueryWrapper<InventoryCount>().eq("count_no", dto.getCountNo())) > 0) {
            throw new ServiceException("盘点单号已存在");
        }
        apply(count, dto);
        if (StringUtils.hasText(dto.getCountNo())) {
            count.setCountNo(dto.getCountNo());
        }
        updateById(count);
        if (dto.getItems() != null) {
            itemMapper.delete(new QueryWrapper<InventoryCountItem>().eq("count_id", id));
            saveItems(id, dto.getWarehouseId(), dto.getItems());
        }
        return getCount(id);
    }

    @Override
    @Transactional
    public void deleteCount(Long id) {
        InventoryCount count = getById(id);
        if (count == null) {
            throw new ServiceException("盘点单不存在");
        }
        if (count.getStatus() != 0 && count.getStatus() != 4) {
            throw new ServiceException("只有草稿或已取消的盘点单可以删除");
        }
        itemMapper.delete(new QueryWrapper<InventoryCountItem>().eq("count_id", id));
        removeById(id);
    }

    @Override
    @Transactional
    public InventoryCountVO startCount(Long id) {
        InventoryCount count = getById(id);
        if (count == null) {
            throw new ServiceException("盘点单不存在");
        }
        if (count.getStatus() != 0) {
            throw new ServiceException("只有草稿盘点单可以开始盘点");
        }
        count.setStatus(1);
        updateById(count);
        return getCount(id);
    }

    @Override
    @Transactional
    public InventoryCountVO completeCount(Long id) {
        InventoryCount count = getById(id);
        if (count == null) {
            throw new ServiceException("盘点单不存在");
        }
        if (count.getStatus() != 0 && count.getStatus() != 1) {
            throw new ServiceException("只有草稿或盘点中的盘点单可以完成");
        }
        List<InventoryCountItem> items = itemMapper.selectList(new QueryWrapper<InventoryCountItem>()
                .eq("count_id", id));
        if (items.isEmpty()) {
            throw new ServiceException("盘点单没有明细");
        }
        for (InventoryCountItem item : items) {
            BigDecimal book = nvl(item.getBookQuantity());
            BigDecimal actual = nvl(item.getActualQuantity());
            BigDecimal diff = actual.subtract(book);
            if (diff.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            Inventory stock = support.lockStock(item.getItemId(), count.getWarehouseId(),
                    item.getLocationId(), item.getBatchNo());
            BigDecimal before = stock == null ? BigDecimal.ZERO : nvl(stock.getQuantity());
            BigDecimal after = actual;
            if (after.compareTo(BigDecimal.ZERO) < 0) {
                throw new ServiceException("实盘数量不能为负数");
            }
            if (stock == null) {
                stock = new Inventory();
                stock.setRecordId(RecordIdGenerator.generate("inventory",
                        item.getItemId() + "|" + count.getWarehouseId() + "|"
                                + item.getLocationId() + "|" + item.getBatchNo()));
                stock.setItemId(item.getItemId());
                stock.setWarehouseId(count.getWarehouseId());
                stock.setLocationId(item.getLocationId());
                stock.setBatchNo(item.getBatchNo() == null ? "" : item.getBatchNo());
                stock.setQuantity(after);
                stock.setReservedQuantity(BigDecimal.ZERO);
                inventoryMapper.insert(stock);
            } else {
                stock.setQuantity(after);
                inventoryMapper.updateById(stock);
            }
            BigDecimal movementQty = actual.subtract(before).abs();
            int movementType = diff.compareTo(BigDecimal.ZERO) > 0 ? 7 : 8;
            support.recordMovement(item.getItemId(), count.getWarehouseId(), item.getLocationId(),
                    item.getBatchNo(), movementType, movementQty, before, after,
                    item.getUnitCost(), item.getDiffAmount(), "inventory_count", count.getId(),
                    count.getCountNo(), item.getRemark());
        }
        count.setStatus(3);
        updateById(count);
        return getCount(id);
    }

    @Override
    @Transactional
    public InventoryCountVO cancelCount(Long id) {
        InventoryCount count = getById(id);
        if (count == null) {
            throw new ServiceException("盘点单不存在");
        }
        if (count.getStatus() != 0 && count.getStatus() != 1) {
            throw new ServiceException("只有草稿或盘点中的盘点单可以取消");
        }
        count.setStatus(4);
        updateById(count);
        return getCount(id);
    }

    private void generateItems(InventoryCount count) {
        List<Inventory> stocks = inventoryMapper.selectList(new QueryWrapper<Inventory>()
                .eq("warehouse_id", count.getWarehouseId())
                .orderByAsc("item_id").orderByAsc("location_id"));
        if (stocks.isEmpty()) {
            throw new ServiceException("该仓库没有库存记录，无法生成盘点明细");
        }
        Map<Long, Item> items = support.items(stocks.stream().map(Inventory::getItemId).toList());
        for (Inventory stock : stocks) {
            InventoryCountItem row = new InventoryCountItem();
            row.setRecordId(RecordIdGenerator.generate("inventory_count_items",
                    count.getCountNo() + "|" + stock.getItemId() + "|" + stock.getLocationId()));
            row.setCountId(count.getId());
            row.setItemId(stock.getItemId());
            row.setLocationId(stock.getLocationId());
            row.setBatchNo(stock.getBatchNo() == null ? "" : stock.getBatchNo());
            BigDecimal book = nvl(stock.getQuantity());
            row.setBookQuantity(book);
            row.setActualQuantity(book);
            Item item = items.get(stock.getItemId());
            BigDecimal cost = item == null || item.getCostPrice() == null
                    ? BigDecimal.ZERO : item.getCostPrice();
            row.setUnitCost(cost);
            row.setDiffAmount(BigDecimal.ZERO);
            itemMapper.insert(row);
        }
    }

    private void saveItems(Long countId, Long warehouseId, List<CountItemDTO> items) {
        for (CountItemDTO dto : items) {
            support.requireItem(dto.getItemId());
            support.requireLocation(dto.getLocationId(), warehouseId);
            InventoryCountItem row = new InventoryCountItem();
            row.setRecordId(RecordIdGenerator.generate("inventory_count_items",
                    countId + "|" + dto.getItemId() + "|" + dto.getLocationId()));
            row.setCountId(countId);
            row.setItemId(dto.getItemId());
            row.setLocationId(dto.getLocationId());
            row.setBatchNo(dto.getBatchNo() == null ? "" : dto.getBatchNo());
            BigDecimal book = dto.getBookQuantity() == null ? BigDecimal.ZERO : dto.getBookQuantity();
            if (dto.getBookQuantity() == null) {
                Inventory stock = support.findStock(dto.getItemId(), warehouseId,
                        dto.getLocationId(), dto.getBatchNo());
                book = stock == null ? BigDecimal.ZERO : nvl(stock.getQuantity());
            }
            BigDecimal actual = dto.getActualQuantity() == null ? book : dto.getActualQuantity();
            row.setBookQuantity(book);
            row.setActualQuantity(actual);
            BigDecimal cost = dto.getUnitCost() == null ? BigDecimal.ZERO : dto.getUnitCost();
            row.setUnitCost(cost);
            row.setDiffAmount(actual.subtract(book).multiply(cost).setScale(2, RoundingMode.HALF_UP));
            row.setRemark(dto.getRemark());
            itemMapper.insert(row);
        }
    }

    private void apply(InventoryCount count, CountDTO dto) {
        LoginUser user = LoginUserContext.getOrThrow();
        count.setWarehouseId(dto.getWarehouseId());
        count.setCountDate(dto.getCountDate() == null ? LocalDate.now() : dto.getCountDate());
        count.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        count.setOperatorId(dto.getOperatorId() == null ? user.getEmployeeId() : dto.getOperatorId());
        count.setRemark(dto.getRemark());
    }

    private Map<Long, List<InventoryCountItem>> loadItems(Set<Long> countIds) {
        if (countIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemMapper.selectList(new QueryWrapper<InventoryCountItem>()
                        .in("count_id", countIds).orderByAsc("id"))
                .stream().collect(Collectors.groupingBy(InventoryCountItem::getCountId));
    }

    private InventoryCountVO toVO(InventoryCount row,
                                  List<InventoryCountItem> items,
                                  Map<Long, Item> itemsMap,
                                  Map<Long, Warehouse> warehouses,
                                  Map<Long, WarehouseLocation> locations,
                                  Map<Long, Employee> employees,
                                  Map<Long, SysDept> depts) {
        InventoryCountVO vo = new InventoryCountVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setCountNo(row.getCountNo());
        vo.setWarehouseId(row.getWarehouseId());
        Warehouse warehouse = warehouses.get(row.getWarehouseId());
        vo.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());
        vo.setCountDate(row.getCountDate());
        vo.setStatus(row.getStatus());
        vo.setStatusText(statusText(row.getStatus()));
        vo.setDeptId(row.getDeptId());
        SysDept dept = row.getDeptId() == null ? null : depts.get(row.getDeptId());
        vo.setDeptName(dept == null ? null : dept.getDeptName());
        vo.setOperatorId(row.getOperatorId());
        Employee operator = row.getOperatorId() == null ? null : employees.get(row.getOperatorId());
        vo.setOperatorName(operator == null ? null : operator.getName());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        vo.setItemCount(items.size());

        int diffCount = 0;
        List<CountItemVO> itemVOs = new ArrayList<>();
        for (InventoryCountItem item : items) {
            CountItemVO itemVO = new CountItemVO();
            itemVO.setId(item.getId());
            itemVO.setRecordId(item.getRecordId());
            itemVO.setItemId(item.getItemId());
            Item master = itemsMap.get(item.getItemId());
            if (master != null) {
                itemVO.setItemCode(master.getItemCode());
                itemVO.setItemName(master.getItemName());
                itemVO.setUnit(master.getUnit());
            }
            itemVO.setLocationId(item.getLocationId());
            WarehouseLocation location = locations.get(item.getLocationId());
            itemVO.setLocationCode(location == null ? null : location.getLocationCode());
            itemVO.setBatchNo(item.getBatchNo());
            itemVO.setBookQuantity(item.getBookQuantity());
            itemVO.setActualQuantity(item.getActualQuantity());
            BigDecimal diff = nvl(item.getActualQuantity()).subtract(nvl(item.getBookQuantity()));
            itemVO.setDiffQuantity(diff);
            if (diff.compareTo(BigDecimal.ZERO) != 0) {
                diffCount++;
            }
            itemVO.setUnitCost(item.getUnitCost());
            itemVO.setDiffAmount(item.getDiffAmount());
            itemVO.setRemark(item.getRemark());
            itemVOs.add(itemVO);
        }
        vo.setDiffCount(diffCount);
        vo.setItems(itemVOs);
        return vo;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String statusText(Integer status) {
        if (status == null || status < 0 || status >= STATUS_TEXT.length) {
            return "-";
        }
        return STATUS_TEXT[status];
    }
}
