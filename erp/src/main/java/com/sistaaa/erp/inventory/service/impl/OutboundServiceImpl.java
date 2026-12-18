package com.sistaaa.erp.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.dto.OutboundCompleteDTO;
import com.sistaaa.erp.inventory.dto.OutboundCompleteItemDTO;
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
import com.sistaaa.erp.inventory.vo.OutboundShortageVO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.purchase.entity.PoItem;
import com.sistaaa.erp.purchase.entity.PurchaseOrder;
import com.sistaaa.erp.purchase.mapper.PoItemMapper;
import com.sistaaa.erp.purchase.mapper.PurchaseOrderMapper;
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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OutboundServiceImpl extends ServiceImpl<OutboundOrderMapper, OutboundOrder>
        implements OutboundService {

    private static final String[] STATUS_TEXT = {"草稿", "待审核", "已完成", "已取消", "部分出库"};
    private static final String[] TYPE_TEXT = {"", "生产领料", "销售出库", "其他出库"};
    private static final int[] MOVEMENT_TYPE = {0, 4, 5, 6};

    private final OutboundOrderItemMapper itemMapper;
    private final StockInventoryMapper inventoryMapper;
    private final InventorySupport support;
    private final CodingRuleService codingRuleService;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PoItemMapper poItemMapper;

    public OutboundServiceImpl(OutboundOrderItemMapper itemMapper,
                               StockInventoryMapper inventoryMapper,
                               InventorySupport support,
                               CodingRuleService codingRuleService,
                               PurchaseOrderMapper purchaseOrderMapper,
                               PoItemMapper poItemMapper) {
        this.itemMapper = itemMapper;
        this.inventoryMapper = inventoryMapper;
        this.support = support;
        this.codingRuleService = codingRuleService;
        this.purchaseOrderMapper = purchaseOrderMapper;
        this.poItemMapper = poItemMapper;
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
        List<OutboundOrderItem> existingItems = itemMapper.selectList(new QueryWrapper<OutboundOrderItem>()
                .eq("outbound_id", id));
        boolean shipped = existingItems.stream()
                .anyMatch(item -> nvl(item.getShippedQuantity()).compareTo(BigDecimal.ZERO) > 0);
        if (shipped) {
            throw new ServiceException("该出库单已发生部分出库，不能删除");
        }
        itemMapper.delete(new QueryWrapper<OutboundOrderItem>().eq("outbound_id", id));
        removeById(id);
    }

    @Override
    @Transactional
    public OutboundOrderVO completeOutbound(Long id, OutboundCompleteDTO dto) {
        OutboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("出库单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1 && order.getStatus() != 4) {
            throw new ServiceException("只有草稿、待审核或部分出库的出库单可以完成");
        }
        List<OutboundOrderItem> items = itemMapper.selectList(new QueryWrapper<OutboundOrderItem>()
                .eq("outbound_id", id).orderByAsc("id"));
        if (items.isEmpty()) {
            throw new ServiceException("出库单没有明细");
        }
        Map<Long, OutboundOrderItem> itemMapById = items.stream()
                .collect(Collectors.toMap(OutboundOrderItem::getId, item -> item));
        Map<Long, BigDecimal> actualMap = new java.util.HashMap<>();
        if (dto == null || dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new ServiceException("请填写本次实出数量");
        }
        for (OutboundCompleteItemDTO dtoItem : dto.getItems()) {
            if (!itemMapById.containsKey(dtoItem.getOutboundItemId())) {
                throw new ServiceException("出库明细不存在");
            }
            BigDecimal actual = dtoItem.getQuantity() == null ? BigDecimal.ZERO : dtoItem.getQuantity();
            if (actual.compareTo(BigDecimal.ZERO) < 0) {
                throw new ServiceException("本次实出数量不能为负数");
            }
            actualMap.merge(dtoItem.getOutboundItemId(), actual, BigDecimal::add);
        }

        Map<Long, Item> itemMap = support.items(items.stream()
                .map(OutboundOrderItem::getItemId).toList());
        int movementType = MOVEMENT_TYPE[order.getOutboundType()];
        BigDecimal totalRequested = BigDecimal.ZERO;
        for (OutboundOrderItem item : items) {
            BigDecimal quantity = nvl(item.getQuantity());
            BigDecimal shipped = nvl(item.getShippedQuantity());
            BigDecimal remaining = quantity.subtract(shipped);
            if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                remaining = BigDecimal.ZERO;
            }
            BigDecimal requested = actualMap.getOrDefault(item.getId(), BigDecimal.ZERO);
            if (requested.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            Item master = itemMap.get(item.getItemId());
            String name = master == null ? String.valueOf(item.getItemId()) : master.getItemName();
            if (requested.compareTo(remaining) > 0) {
                throw new ServiceException("本次实出数量超过剩余未出数量：" + name
                        + "，剩余 " + remaining.stripTrailingZeros().toPlainString());
            }
            Inventory stock = support.lockStock(item.getItemId(), order.getWarehouseId(),
                    item.getLocationId(), item.getBatchNo());
            if (stock == null) {
                throw new ServiceException("库存不足：" + name + "，无可用库存记录");
            }
            BigDecimal before = nvl(stock.getQuantity());
            BigDecimal available = before.subtract(nvl(stock.getReservedQuantity()));
            if (available.compareTo(requested) < 0) {
                throw new ServiceException("库存不足：" + name + "，可用 "
                        + Math.max(0, available.doubleValue()) + "，本次实出 "
                        + requested.stripTrailingZeros().toPlainString());
            }
            BigDecimal after = before.subtract(requested);
            stock.setQuantity(after);
            inventoryMapper.updateById(stock);
            BigDecimal unitCost = nvl(item.getUnitCost());
            BigDecimal lineAmount = unitCost.multiply(requested).setScale(2, RoundingMode.HALF_UP);
            support.recordMovement(item.getItemId(), order.getWarehouseId(), item.getLocationId(),
                    item.getBatchNo(), movementType, requested, before, after,
                    unitCost, lineAmount, "outbound_order", order.getId(),
                    order.getOutboundNo(), item.getRemark());
            item.setShippedQuantity(shipped.add(requested));
            itemMapper.updateById(item);
            totalRequested = totalRequested.add(requested);
        }
        if (totalRequested.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("至少一行本次实出数量必须大于 0");
        }
        boolean allDone = items.stream().allMatch(item ->
                nvl(item.getShippedQuantity()).compareTo(nvl(item.getQuantity())) >= 0);
        order.setStatus(allDone ? 2 : 4);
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
        if (order.getStatus() != 0 && order.getStatus() != 1 && order.getStatus() != 4) {
            throw new ServiceException("只有草稿、待审核或部分出库的出库单可以取消");
        }
        order.setStatus(3);
        updateById(order);
        return getOutbound(id);
    }

    @Override
    public List<OutboundShortageVO> shortageForecast(Long warehouseId) {
        QueryWrapper<OutboundOrder> orderWrapper = new QueryWrapper<OutboundOrder>()
                .in("status", 0, 1, 4);
        if (warehouseId != null) {
            orderWrapper.eq("warehouse_id", warehouseId);
        }
        List<OutboundOrder> orders = list(orderWrapper);
        if (orders.isEmpty()) {
            return List.of();
        }
        Map<Long, Long> orderWarehouse = orders.stream()
                .collect(Collectors.toMap(OutboundOrder::getId, OutboundOrder::getWarehouseId, (a, b) -> a));
        List<OutboundOrderItem> demandItems = itemMapper.selectList(new QueryWrapper<OutboundOrderItem>()
                .in("outbound_id", orderWarehouse.keySet()));
        Map<String, BigDecimal> demand = new HashMap<>();
        Map<String, Long[]> keyIds = new HashMap<>();
        for (OutboundOrderItem item : demandItems) {
            BigDecimal remaining = nvl(item.getQuantity()).subtract(nvl(item.getShippedQuantity()));
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            Long whId = orderWarehouse.get(item.getOutboundId());
            if (whId == null) {
                continue;
            }
            String key = whId + ":" + item.getItemId();
            demand.merge(key, remaining, BigDecimal::add);
            keyIds.putIfAbsent(key, new Long[]{whId, item.getItemId()});
        }
        if (demand.isEmpty()) {
            return List.of();
        }
        Set<Long> whIds = demand.keySet().stream().map(key -> keyIds.get(key)[0]).collect(Collectors.toSet());
        Set<Long> itemIds = demand.keySet().stream().map(key -> keyIds.get(key)[1]).collect(Collectors.toSet());

        Map<String, BigDecimal> available = new HashMap<>();
        List<Inventory> stocks = inventoryMapper.selectList(new QueryWrapper<Inventory>()
                .in("warehouse_id", whIds).in("item_id", itemIds));
        for (Inventory stock : stocks) {
            String key = stock.getWarehouseId() + ":" + stock.getItemId();
            BigDecimal qty = nvl(stock.getQuantity()).subtract(nvl(stock.getReservedQuantity()));
            if (qty.compareTo(BigDecimal.ZERO) < 0) {
                qty = BigDecimal.ZERO;
            }
            available.merge(key, qty, BigDecimal::add);
        }

        Map<Long, BigDecimal> inTransit = new HashMap<>();
        List<PurchaseOrder> ordersInTransit = purchaseOrderMapper.selectList(new QueryWrapper<PurchaseOrder>()
                .in("status", 1, 2));
        if (!ordersInTransit.isEmpty()) {
            List<PoItem> poItems = poItemMapper.selectList(new QueryWrapper<PoItem>()
                    .in("order_id", ordersInTransit.stream().map(PurchaseOrder::getId).toList()));
            for (PoItem poItem : poItems) {
                BigDecimal remain = nvl(poItem.getQuantity()).subtract(nvl(poItem.getReceivedQuantity()));
                if (remain.compareTo(BigDecimal.ZERO) > 0) {
                    inTransit.merge(poItem.getItemId(), remain, BigDecimal::add);
                }
            }
        }

        Map<Long, Item> itemMap = support.items(new ArrayList<>(itemIds));
        Map<Long, Warehouse> warehouseMap = support.warehouses(new ArrayList<>(whIds));
        List<OutboundShortageVO> result = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : demand.entrySet()) {
            Long[] ids = keyIds.get(entry.getKey());
            BigDecimal remainingDemand = entry.getValue();
            BigDecimal availableQty = available.getOrDefault(entry.getKey(), BigDecimal.ZERO);
            BigDecimal shortage = remainingDemand.subtract(availableQty);
            if (shortage.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            OutboundShortageVO vo = new OutboundShortageVO();
            vo.setWarehouseId(ids[0]);
            Warehouse warehouse = warehouseMap.get(ids[0]);
            vo.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());
            vo.setItemId(ids[1]);
            Item item = itemMap.get(ids[1]);
            if (item != null) {
                vo.setItemCode(item.getItemCode());
                vo.setItemName(item.getItemName());
                vo.setUnit(item.getUnit());
                BigDecimal price = item.getPurchasePrice() != null
                        ? item.getPurchasePrice() : item.getCostPrice();
                vo.setReferencePrice(price == null ? BigDecimal.ZERO : price);
            }
            vo.setRemainingDemand(remainingDemand);
            vo.setAvailableQuantity(availableQty);
            vo.setInTransitQuantity(inTransit.getOrDefault(ids[1], BigDecimal.ZERO));
            vo.setShortageQuantity(shortage);
            result.add(vo);
        }
        result.sort(Comparator.comparing(OutboundShortageVO::getWarehouseId)
                .thenComparing(OutboundShortageVO::getShortageQuantity, Comparator.reverseOrder()));
        return result;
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
            row.setShippedQuantity(BigDecimal.ZERO);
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
            BigDecimal shipped = nvl(item.getShippedQuantity());
            itemVO.setShippedQuantity(shipped);
            BigDecimal remaining = nvl(item.getQuantity()).subtract(shipped);
            itemVO.setRemainingQuantity(remaining.compareTo(BigDecimal.ZERO) < 0
                    ? BigDecimal.ZERO : remaining);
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
