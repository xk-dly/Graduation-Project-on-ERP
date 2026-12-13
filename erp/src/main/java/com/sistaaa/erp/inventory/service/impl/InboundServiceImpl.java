package com.sistaaa.erp.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.inventory.dto.InboundDTO;
import com.sistaaa.erp.inventory.dto.InboundItemDTO;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.entity.InboundOrder;
import com.sistaaa.erp.inventory.entity.InboundOrderItem;
import com.sistaaa.erp.inventory.entity.Inventory;
import com.sistaaa.erp.inventory.mapper.InboundOrderItemMapper;
import com.sistaaa.erp.inventory.mapper.InboundOrderMapper;
import com.sistaaa.erp.inventory.mapper.StockInventoryMapper;
import com.sistaaa.erp.inventory.service.InboundService;
import com.sistaaa.erp.inventory.service.InventorySupport;
import com.sistaaa.erp.inventory.vo.InboundItemVO;
import com.sistaaa.erp.inventory.vo.InboundOrderVO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.entity.WarehouseLocation;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.purchase.service.GoodsReceiptService;
import com.sistaaa.erp.purchase.service.PurchaseOrderService;
import com.sistaaa.erp.purchase.vo.GoodsReceiptItemVO;
import com.sistaaa.erp.purchase.vo.GoodsReceiptVO;
import com.sistaaa.erp.purchase.vo.PoItemVO;
import com.sistaaa.erp.purchase.vo.PurchaseOrderVO;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InboundServiceImpl extends ServiceImpl<InboundOrderMapper, InboundOrder>
        implements InboundService {

    private static final String[] STATUS_TEXT = {"草稿", "待审核", "已完成", "已取消"};
    private static final String[] TYPE_TEXT = {"", "采购入库", "生产完工入库", "其他入库"};
    private static final int[] MOVEMENT_TYPE = {0, 1, 2, 3};

    private final InboundOrderItemMapper itemMapper;
    private final StockInventoryMapper inventoryMapper;
    private final InventorySupport support;
    private final CodingRuleService codingRuleService;
    private final GoodsReceiptService goodsReceiptService;
    private final PurchaseOrderService purchaseOrderService;

    public InboundServiceImpl(InboundOrderItemMapper itemMapper,
                              StockInventoryMapper inventoryMapper,
                              InventorySupport support,
                              CodingRuleService codingRuleService,
                              GoodsReceiptService goodsReceiptService,
                              PurchaseOrderService purchaseOrderService) {
        this.itemMapper = itemMapper;
        this.inventoryMapper = inventoryMapper;
        this.support = support;
        this.codingRuleService = codingRuleService;
        this.goodsReceiptService = goodsReceiptService;
        this.purchaseOrderService = purchaseOrderService;
    }

    @Override
    public PageResult<InboundOrderVO> pageInbounds(InventoryQueryDTO query) {
        QueryWrapper<InboundOrder> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like("inbound_no", query.getKeyword().trim())
                    .or().like("source_order_no", query.getKeyword().trim()));
        }
        if (query.getType() != null) {
            wrapper.eq("inbound_type", query.getType());
        }
        if (query.getWarehouseId() != null) {
            wrapper.eq("warehouse_id", query.getWarehouseId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("inbound_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("inbound_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<InboundOrder> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<InboundOrder> rows = result.getRecords();
        Map<Long, List<InboundOrderItem>> itemMap = loadItems(rows.stream()
                .map(InboundOrder::getId).collect(Collectors.toSet()));
        Map<Long, Item> items = support.items(itemMap.values().stream()
                .flatMap(Collection::stream).map(InboundOrderItem::getItemId).toList());
        Map<Long, Warehouse> warehouses = support.warehouses(rows.stream()
                .map(InboundOrder::getWarehouseId).toList());
        Map<Long, WarehouseLocation> locations = support.locations(itemMap.values().stream()
                .flatMap(Collection::stream).map(InboundOrderItem::getLocationId).toList());
        Map<Long, Employee> employees = support.employees(rows.stream()
                .map(InboundOrder::getOperatorId).toList());
        Map<Long, SysDept> depts = support.depts(rows.stream()
                .map(InboundOrder::getDeptId).toList());
        List<InboundOrderVO> list = rows.stream()
                .map(row -> toVO(row, itemMap.getOrDefault(row.getId(), List.of()),
                        items, warehouses, locations, employees, depts))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public InboundOrderVO getInbound(Long id) {
        InboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("入库单不存在");
        }
        List<InboundOrderItem> items = itemMapper.selectList(new QueryWrapper<InboundOrderItem>()
                .eq("inbound_id", id).orderByAsc("id"));
        return toVO(order, items,
                support.items(items.stream().map(InboundOrderItem::getItemId).toList()),
                support.warehouses(List.of(order.getWarehouseId())),
                support.locations(items.stream().map(InboundOrderItem::getLocationId).toList()),
                support.employees(List.of(order.getOperatorId() == null ? 0L : order.getOperatorId())),
                support.depts(List.of(order.getDeptId() == null ? 0L : order.getDeptId())));
    }

    @Override
    @Transactional
    public InboundOrderVO createInbound(InboundDTO dto) {
        InboundOrder order = new InboundOrder();
        String no = dto.getInboundNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("inbound_orders");
        }
        if (count(new QueryWrapper<InboundOrder>().eq("inbound_no", no)) > 0) {
            throw new ServiceException("入库单号已存在");
        }
        order.setRecordId(RecordIdGenerator.generate("inbound_orders", no));
        apply(order, dto);
        order.setInboundNo(no);
        order.setStatus(0);
        save(order);
        saveItems(order.getId(), dto);
        return getInbound(order.getId());
    }

    @Override
    @Transactional
    public InboundOrderVO updateInbound(Long id, InboundDTO dto) {
        InboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("入库单不存在");
        }
        if (order.getStatus() != 0) {
            throw new ServiceException("只有草稿入库单可以修改");
        }
        if (StringUtils.hasText(dto.getInboundNo()) && !dto.getInboundNo().equals(order.getInboundNo())
                && count(new QueryWrapper<InboundOrder>().eq("inbound_no", dto.getInboundNo())) > 0) {
            throw new ServiceException("入库单号已存在");
        }
        apply(order, dto);
        if (StringUtils.hasText(dto.getInboundNo())) {
            order.setInboundNo(dto.getInboundNo());
        }
        updateById(order);
        itemMapper.delete(new QueryWrapper<InboundOrderItem>().eq("inbound_id", id));
        saveItems(id, dto);
        return getInbound(id);
    }

    @Override
    @Transactional
    public void deleteInbound(Long id) {
        InboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("入库单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 3) {
            throw new ServiceException("只有草稿或已取消的入库单可以删除");
        }
        itemMapper.delete(new QueryWrapper<InboundOrderItem>().eq("inbound_id", id));
        removeById(id);
    }

    @Override
    @Transactional
    public InboundOrderVO completeInbound(Long id) {
        InboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("入库单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new ServiceException("只有草稿或待审核的入库单可以完成");
        }
        List<InboundOrderItem> items = itemMapper.selectList(new QueryWrapper<InboundOrderItem>()
                .eq("inbound_id", id));
        if (items.isEmpty()) {
            throw new ServiceException("入库单没有明细");
        }
        int movementType = MOVEMENT_TYPE[order.getInboundType()];
        for (InboundOrderItem item : items) {
            Inventory stock = support.findStock(item.getItemId(), order.getWarehouseId(),
                    item.getLocationId(), item.getBatchNo());
            BigDecimal before = stock == null ? BigDecimal.ZERO : nvl(stock.getQuantity());
            BigDecimal after = before.add(item.getQuantity());
            if (stock == null) {
                stock = new Inventory();
                stock.setRecordId(RecordIdGenerator.generate("inventory",
                        item.getItemId() + "|" + order.getWarehouseId() + "|"
                                + item.getLocationId() + "|" + item.getBatchNo()));
                stock.setItemId(item.getItemId());
                stock.setWarehouseId(order.getWarehouseId());
                stock.setLocationId(item.getLocationId());
                stock.setBatchNo(item.getBatchNo() == null ? "" : item.getBatchNo());
                stock.setQuantity(after);
                stock.setReservedQuantity(BigDecimal.ZERO);
                inventoryMapper.insert(stock);
            } else {
                stock.setQuantity(after);
                inventoryMapper.updateById(stock);
            }
            support.recordMovement(item.getItemId(), order.getWarehouseId(), item.getLocationId(),
                    item.getBatchNo(), movementType, item.getQuantity(), before, after,
                    item.getUnitCost(), item.getAmount(), "inbound_order", order.getId(),
                    order.getInboundNo(), item.getRemark());
        }
        order.setStatus(2);
        updateById(order);
        return getInbound(id);
    }

    @Override
    @Transactional
    public InboundOrderVO cancelInbound(Long id) {
        InboundOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("入库单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new ServiceException("只有草稿或待审核的入库单可以取消");
        }
        order.setStatus(3);
        updateById(order);
        return getInbound(id);
    }

    @Override
    @Transactional
    public InboundOrderVO createFromReceipt(Long receiptId) {
        GoodsReceiptVO receipt = goodsReceiptService.getReceipt(receiptId);
        if (receipt.getStatus() == null || receipt.getStatus() != 2) {
            throw new ServiceException("只有已完成的到货验收单可以生成入库单");
        }
        long exists = count(new QueryWrapper<InboundOrder>()
                .eq("source_order_id", receiptId)
                .eq("inbound_type", 1)
                .ne("status", 3));
        if (exists > 0) {
            throw new ServiceException("该到货验收单已生成入库单");
        }
        WarehouseLocation location = support.firstLocation(receipt.getWarehouseId());
        if (location == null) {
            throw new ServiceException("所选仓库没有启用的库位，请先维护库位");
        }
        Map<Long, BigDecimal> prices = new HashMap<>();
        PurchaseOrderVO order = purchaseOrderService.getOrder(receipt.getOrderId());
        for (PoItemVO poItem : order.getItems() == null ? List.<PoItemVO>of() : order.getItems()) {
            prices.put(poItem.getId(), poItem.getUnitPrice());
        }

        InboundOrder inbound = new InboundOrder();
        String no = codingRuleService.generateCode("inbound_orders");
        inbound.setRecordId(RecordIdGenerator.generate("inbound_orders", no));
        inbound.setInboundNo(no);
        inbound.setInboundType(1);
        inbound.setWarehouseId(receipt.getWarehouseId());
        inbound.setSourceOrderId(receiptId);
        inbound.setSourceOrderNo(receipt.getReceiptNo());
        inbound.setInboundDate(LocalDate.now());
        inbound.setStatus(0);
        inbound.setDeptId(receipt.getDeptId());
        inbound.setOperatorId(receipt.getReceiverId());
        inbound.setRemark("由到货验收单 " + receipt.getReceiptNo() + " 生成");
        LoginUser user = LoginUserContext.getOrThrow();
        if (inbound.getDeptId() == null) {
            inbound.setDeptId(user.getDeptId());
        }
        save(inbound);

        for (GoodsReceiptItemVO receiptItem : receipt.getItems() == null
                ? List.<GoodsReceiptItemVO>of() : receipt.getItems()) {
            BigDecimal quantity = receiptItem.getQualifiedQty();
            if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal unitCost = prices.getOrDefault(receiptItem.getPoItemId(), BigDecimal.ZERO);
            InboundOrderItem row = new InboundOrderItem();
            row.setRecordId(RecordIdGenerator.generate("inbound_order_items",
                    inbound.getInboundNo() + "|" + receiptItem.getItemId()));
            row.setInboundId(inbound.getId());
            row.setItemId(receiptItem.getItemId());
            row.setLocationId(location.getId());
            row.setBatchNo("");
            row.setQuantity(quantity);
            row.setUnitCost(unitCost);
            row.setAmount(unitCost.multiply(quantity).setScale(2, RoundingMode.HALF_UP));
            row.setRemark("验收合格数量");
            itemMapper.insert(row);
        }
        if (itemMapper.selectCount(new QueryWrapper<InboundOrderItem>()
                .eq("inbound_id", inbound.getId())) == 0) {
            throw new ServiceException("到货验收单没有合格数量，无法生成入库单");
        }
        return getInbound(inbound.getId());
    }

    private void apply(InboundOrder order, InboundDTO dto) {
        if (dto.getInboundType() < 1 || dto.getInboundType() > 3) {
            throw new ServiceException("入库类型不合法");
        }
        support.requireWarehouse(dto.getWarehouseId());
        LoginUser user = LoginUserContext.getOrThrow();
        order.setInboundType(dto.getInboundType());
        order.setWarehouseId(dto.getWarehouseId());
        order.setInboundDate(dto.getInboundDate() == null ? LocalDate.now() : dto.getInboundDate());
        order.setSourceOrderId(dto.getSourceOrderId());
        order.setSourceOrderNo(dto.getSourceOrderNo());
        order.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        order.setOperatorId(dto.getOperatorId() == null ? user.getEmployeeId() : dto.getOperatorId());
        order.setRemark(dto.getRemark());
    }

    private void saveItems(Long inboundId, InboundDTO dto) {
        for (InboundItemDTO dtoItem : dto.getItems()) {
            support.requireItem(dtoItem.getItemId());
            support.requireLocation(dtoItem.getLocationId(), dto.getWarehouseId());
            InboundOrderItem row = new InboundOrderItem();
            row.setRecordId(RecordIdGenerator.generate("inbound_order_items",
                    inboundId + "|" + dtoItem.getItemId() + "|" + dtoItem.getLocationId()));
            row.setInboundId(inboundId);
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

    private Map<Long, List<InboundOrderItem>> loadItems(Set<Long> inboundIds) {
        if (inboundIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemMapper.selectList(new QueryWrapper<InboundOrderItem>()
                        .in("inbound_id", inboundIds).orderByAsc("id"))
                .stream().collect(Collectors.groupingBy(InboundOrderItem::getInboundId));
    }

    private InboundOrderVO toVO(InboundOrder row,
                                List<InboundOrderItem> items,
                                Map<Long, Item> itemsMap,
                                Map<Long, Warehouse> warehouses,
                                Map<Long, WarehouseLocation> locations,
                                Map<Long, Employee> employees,
                                Map<Long, SysDept> depts) {
        InboundOrderVO vo = new InboundOrderVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setInboundNo(row.getInboundNo());
        vo.setInboundType(row.getInboundType());
        vo.setInboundTypeText(typeText(row.getInboundType()));
        vo.setWarehouseId(row.getWarehouseId());
        Warehouse warehouse = warehouses.get(row.getWarehouseId());
        vo.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());
        vo.setSourceOrderId(row.getSourceOrderId());
        vo.setSourceOrderNo(row.getSourceOrderNo());
        vo.setInboundDate(row.getInboundDate());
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
        List<InboundItemVO> itemVOs = new ArrayList<>();
        for (InboundOrderItem item : items) {
            InboundItemVO itemVO = new InboundItemVO();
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
