package com.sistaaa.erp.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.dto.OutboundDTO;
import com.sistaaa.erp.inventory.dto.OutboundItemDTO;
import com.sistaaa.erp.inventory.entity.Inventory;
import com.sistaaa.erp.inventory.entity.OutboundOrder;
import com.sistaaa.erp.inventory.entity.OutboundOrderItem;
import com.sistaaa.erp.inventory.mapper.StockInventoryMapper;
import com.sistaaa.erp.inventory.mapper.OutboundOrderItemMapper;
import com.sistaaa.erp.inventory.mapper.OutboundOrderMapper;
import com.sistaaa.erp.inventory.service.InventorySupport;
import com.sistaaa.erp.inventory.service.OutboundService;
import com.sistaaa.erp.inventory.vo.OutboundItemVO;
import com.sistaaa.erp.inventory.vo.OutboundOrderVO;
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
public class OutboundServiceImpl extends ServiceImpl<OutboundOrderMapper, OutboundOrder>
        implements OutboundService {

    private static final String[] STATUS_TEXT = {"草稿", "待审核", "已完成", "已取消"};
    private static final String[] TYPE_TEXT = {"", "生产领料", "销售出库", "其他出库"};
    private static final int[] MOVEMENT_TYPE = {0, 4, 5, 6};

    private final OutboundOrderItemMapper itemMapper;
    private final StockInventoryMapper inventoryMapper;
    private final InventorySupport support;
    private final CodingRuleService codingRuleService;

    public OutboundServiceImpl(OutboundOrderItemMapper itemMapper,
                               StockInventoryMapper inventoryMapper,
                               InventorySupport support,
                               CodingRuleService codingRuleService) {
        this.itemMapper = itemMapper;
        this.inventoryMapper = inventoryMapper;
        this.support = support;
        this.codingRuleService = codingRuleService;
    }

    @Override
    public PageResult<OutboundOrderVO> pageOutbounds(InventoryQueryDTO query) {
        QueryWrapper<OutboundOrder> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like("outbound_no", query.getKeyword().trim())
                    .or().like("source_order_no", query.getKeyword().trim()));
        }
        if (query.getType() != null) {
            wrapper.eq("outbound_type", query.getType());
        }
        if (query.getWarehouseId() != null) {
            wrapper.eq("warehouse_id", query.getWarehouseId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("outbound_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("outbound_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<OutboundOrder> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<OutboundOrder> rows = result.getRecords();
        Map<Long, List<OutboundOrderItem>> itemMap = loadItems(rows.stream()
                .map(OutboundOrder::getId).collect(Collectors.toSet()));
        Map<Long, Item> items = support.items(itemMap.values().stream()
                .flatMap(Collection::stream).map(OutboundOrderItem::getItemId).toList());
        Map<Long, Warehouse> warehouses = support.warehouses(rows.stream()
                .map(OutboundOrder::getWarehouseId).toList());
        Map<Long, WarehouseLocation> locations = support.locations(itemMap.values().stream()
                .flatMap(Collection::stream).map(OutboundOrderItem::getLocationId).toList());
        Map<Long, Employee> employees = support.employees(rows.stream()
                .map(OutboundOrder::getOperatorId).toList());
        Map<Long, SysDept> depts = support.depts(rows.stream()
                .map(OutboundOrder::getDeptId).toList());
        List<OutboundOrderVO> list = rows.stream()
                .map(row -> toVO(row, itemMap.getOrDefault(row.getId(), List.of()),
                        items, warehouses, locations, employees, depts))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public OutboundOrderVO getOutbound(Long id) {
        OutboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("出库单不存在");
        }
        List<OutboundOrderItem> items = itemMapper.selectList(new QueryWrapper<OutboundOrderItem>()
                .eq("outbound_id", id).orderByAsc("id"));
        return toVO(order, items,
                support.items(items.stream().map(OutboundOrderItem::getItemId).toList()),
                support.warehouses(List.of(order.getWarehouseId())),
                support.locations(items.stream().map(OutboundOrderItem::getLocationId).toList()),
                support.employees(List.of(order.getOperatorId() == null ? 0L : order.getOperatorId())),
                support.depts(List.of(order.getDeptId() == null ? 0L : order.getDeptId())));
    }

    @Override
    @Transactional
    public OutboundOrderVO createOutbound(OutboundDTO dto) {
        OutboundOrder order = new OutboundOrder();
        String no = dto.getOutboundNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("outbound_orders");
        }
        if (count(new QueryWrapper<OutboundOrder>().eq("outbound_no", no)) > 0) {
            throw new ServiceException("出库单号已存在");
        }
        order.setRecordId(RecordIdGenerator.generate("outbound_orders", no));
        apply(order, dto);
        order.setOutboundNo(no);
        order.setStatus(0);
        save(order);
        saveItems(order.getId(), dto);
        return getOutbound(order.getId());
    }

    @Override
    @Transactional
    public OutboundOrderVO updateOutbound(Long id, OutboundDTO dto) {
        OutboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("出库单不存在");
        }
        if (order.getStatus() != 0) {
            throw new ServiceException("只有草稿出库单可以修改");
        }
        if (StringUtils.hasText(dto.getOutboundNo()) && !dto.getOutboundNo().equals(order.getOutboundNo())
                && count(new QueryWrapper<OutboundOrder>().eq("outbound_no", dto.getOutboundNo())) > 0) {
            throw new ServiceException("出库单号已存在");
        }
        apply(order, dto);
        if (StringUtils.hasText(dto.getOutboundNo())) {
            order.setOutboundNo(dto.getOutboundNo());
        }
        updateById(order);
        itemMapper.delete(new QueryWrapper<OutboundOrderItem>().eq("outbound_id", id));
        saveItems(id, dto);
        return getOutbound(id);
    }

    @Override
    @Transactional
    public void deleteOutbound(Long id) {
        OutboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("出库单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 3) {
            throw new ServiceException("只有草稿或已取消的出库单可以删除");
        }
        itemMapper.delete(new QueryWrapper<OutboundOrderItem>().eq("outbound_id", id));
        removeById(id);
    }

    @Override
    @Transactional
    public OutboundOrderVO completeOutbound(Long id) {
        OutboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("出库单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new ServiceException("只有草稿或待审核的出库单可以完成");
        }
        List<OutboundOrderItem> items = itemMapper.selectList(new QueryWrapper<OutboundOrderItem>()
                .eq("outbound_id", id));
        if (items.isEmpty()) {
            throw new ServiceException("出库单没有明细");
        }
        Map<Long, Item> itemMap = support.items(items.stream()
                .map(OutboundOrderItem::getItemId).toList());
        int movementType = MOVEMENT_TYPE[order.getOutboundType()];
        for (OutboundOrderItem item : items) {
            Inventory stock = support.lockStock(item.getItemId(), order.getWarehouseId(),
                    item.getLocationId(), item.getBatchNo());
            if (stock == null) {
                throw new ServiceException("库存不足，物料不存在库存记录");
            }
            BigDecimal before = nvl(stock.getQuantity());
            BigDecimal available = before.subtract(nvl(stock.getReservedQuantity()));
            if (available.compareTo(item.getQuantity()) < 0) {
                Item master = itemMap.get(item.getItemId());
                String name = master == null ? String.valueOf(item.getItemId()) : master.getItemName();
                throw new ServiceException("库存不足：" + name + "，可用 " + available.stripTrailingZeros().toPlainString());
            }
            BigDecimal after = before.subtract(item.getQuantity());
            stock.setQuantity(after);
            inventoryMapper.updateById(stock);
            support.recordMovement(item.getItemId(), order.getWarehouseId(), item.getLocationId(),
                    item.getBatchNo(), movementType, item.getQuantity(), before, after,
                    item.getUnitCost(), item.getAmount(), "outbound_order", order.getId(),
                    order.getOutboundNo(), item.getRemark());
        }
        order.setStatus(2);
        updateById(order);
        return getOutbound(id);
    }

    @Override
    @Transactional
    public OutboundOrderVO cancelOutbound(Long id) {
        OutboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("出库单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new ServiceException("只有草稿或待审核的出库单可以取消");
        }
        order.setStatus(3);
        updateById(order);
        return getOutbound(id);
    }

    private void apply(OutboundOrder order, OutboundDTO dto) {
        if (dto.getOutboundType() < 1 || dto.getOutboundType() > 3) {
            throw new ServiceException("出库类型不合法");
        }
        support.requireWarehouse(dto.getWarehouseId());
        LoginUser user = LoginUserContext.getOrThrow();
        order.setOutboundType(dto.getOutboundType());
        order.setWarehouseId(dto.getWarehouseId());
        order.setOutboundDate(dto.getOutboundDate() == null ? LocalDate.now() : dto.getOutboundDate());
        order.setSourceOrderId(dto.getSourceOrderId());
        order.setSourceOrderNo(dto.getSourceOrderNo());
        order.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        order.setOperatorId(dto.getOperatorId() == null ? user.getEmployeeId() : dto.getOperatorId());
        order.setRemark(dto.getRemark());
    }

    private void saveItems(Long outboundId, OutboundDTO dto) {
        for (OutboundItemDTO dtoItem : dto.getItems()) {
            support.requireItem(dtoItem.getItemId());
            support.requireLocation(dtoItem.getLocationId(), dto.getWarehouseId());
            OutboundOrderItem row = new OutboundOrderItem();
            row.setRecordId(RecordIdGenerator.generate("outbound_order_items",
                    outboundId + "|" + dtoItem.getItemId() + "|" + dtoItem.getLocationId()));
            row.setOutboundId(outboundId);
            row.setItemId(dtoItem.getItemId());
            row.setLocationId(dtoItem.getLocationId());
            row.setBatchNo(dtoItem.getBatchNo() == null ? "" : dtoItem.getBatchNo());
            row.setQuantity(dtoItem.getQuantity());
            BigDecimal cost = dtoItem.getUnitCost() == null ? BigDecimal.ZERO : dtoItem.getUnitCost();
            row.setUnitCost(cost);
            row.setAmount(cost.multiply(dtoItem.getQuantity()).setScale(2, RoundingMode.HALF_UP));
            row.setRemark(dtoItem.getRemark());
            itemMapper.insert(row);
        }
    }

    private Map<Long, List<OutboundOrderItem>> loadItems(Set<Long> outboundIds) {
        if (outboundIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemMapper.selectList(new QueryWrapper<OutboundOrderItem>()
                        .in("outbound_id", outboundIds).orderByAsc("id"))
                .stream().collect(Collectors.groupingBy(OutboundOrderItem::getOutboundId));
    }

    private OutboundOrderVO toVO(OutboundOrder row,
                                 List<OutboundOrderItem> items,
                                 Map<Long, Item> itemsMap,
                                 Map<Long, Warehouse> warehouses,
                                 Map<Long, WarehouseLocation> locations,
                                 Map<Long, Employee> employees,
                                 Map<Long, SysDept> depts) {
        OutboundOrderVO vo = new OutboundOrderVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setOutboundNo(row.getOutboundNo());
        vo.setOutboundType(row.getOutboundType());
        vo.setOutboundTypeText(typeText(row.getOutboundType()));
        vo.setWarehouseId(row.getWarehouseId());
        Warehouse warehouse = warehouses.get(row.getWarehouseId());
        vo.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());
        vo.setSourceOrderId(row.getSourceOrderId());
        vo.setSourceOrderNo(row.getSourceOrderNo());
        vo.setOutboundDate(row.getOutboundDate());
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

        BigDecimal total = BigDecimal.ZERO;
        List<OutboundItemVO> itemVOs = new ArrayList<>();
        for (OutboundOrderItem item : items) {
            OutboundItemVO itemVO = new OutboundItemVO();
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
            itemVO.setQuantity(item.getQuantity());
            itemVO.setUnitCost(item.getUnitCost());
            itemVO.setAmount(item.getAmount());
            itemVO.setRemark(item.getRemark());
            itemVOs.add(itemVO);
            total = total.add(nvl(item.getAmount()));
        }
        vo.setTotalAmount(total);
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

    private String typeText(Integer type) {
        if (type == null || type < 0 || type >= TYPE_TEXT.length) {
            return "-";
        }
        return TYPE_TEXT[type];
    }
}
