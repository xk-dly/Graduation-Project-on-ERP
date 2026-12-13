package com.sistaaa.erp.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.service.EmployeeService;
import com.sistaaa.erp.inventory.entity.InboundOrder;
import com.sistaaa.erp.inventory.mapper.InboundOrderMapper;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Supplier;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.masterdata.service.SupplierService;
import com.sistaaa.erp.masterdata.service.WarehouseService;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.dto.ReceiptDTO;
import com.sistaaa.erp.purchase.dto.ReceiptItemDTO;
import com.sistaaa.erp.purchase.entity.GoodsReceipt;
import com.sistaaa.erp.purchase.entity.GoodsReceiptItem;
import com.sistaaa.erp.purchase.entity.PoItem;
import com.sistaaa.erp.purchase.entity.PurchaseOrder;
import com.sistaaa.erp.purchase.mapper.GoodsReceiptItemMapper;
import com.sistaaa.erp.purchase.mapper.GoodsReceiptMapper;
import com.sistaaa.erp.purchase.mapper.PoItemMapper;
import com.sistaaa.erp.purchase.mapper.PurchaseOrderMapper;
import com.sistaaa.erp.purchase.service.GoodsReceiptService;
import com.sistaaa.erp.purchase.vo.GoodsReceiptItemVO;
import com.sistaaa.erp.purchase.vo.GoodsReceiptVO;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.service.SysDeptService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GoodsReceiptServiceImpl extends ServiceImpl<GoodsReceiptMapper, GoodsReceipt>
        implements GoodsReceiptService {

    private static final String[] STATUS_TEXT = {"待验收", "验收中", "已完成", "已取消"};

    private final GoodsReceiptItemMapper itemMapper;
    private final PurchaseOrderMapper orderMapper;
    private final PoItemMapper poItemMapper;
    private final CodingRuleService codingRuleService;
    private final ItemService itemService;
    private final SupplierService supplierService;
    private final WarehouseService warehouseService;
    private final EmployeeService employeeService;
    private final SysDeptService deptService;
    private final InboundOrderMapper inboundOrderMapper;

    public GoodsReceiptServiceImpl(GoodsReceiptItemMapper itemMapper,
                                   PurchaseOrderMapper orderMapper,
                                   PoItemMapper poItemMapper,
                                   CodingRuleService codingRuleService,
                                   ItemService itemService,
                                   SupplierService supplierService,
                                   WarehouseService warehouseService,
                                   EmployeeService employeeService,
                                   SysDeptService deptService,
                                   InboundOrderMapper inboundOrderMapper) {
        this.itemMapper = itemMapper;
        this.orderMapper = orderMapper;
        this.poItemMapper = poItemMapper;
        this.codingRuleService = codingRuleService;
        this.itemService = itemService;
        this.supplierService = supplierService;
        this.warehouseService = warehouseService;
        this.employeeService = employeeService;
        this.deptService = deptService;
        this.inboundOrderMapper = inboundOrderMapper;
    }

    @Override
    public PageResult<GoodsReceiptVO> pageReceipts(PurchaseQueryDTO query) {
        QueryWrapper<GoodsReceipt> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("receipt_no", query.getKeyword().trim());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getOrderId() != null) {
            wrapper.eq("order_id", query.getOrderId());
        }
        if (query.getWarehouseId() != null) {
            wrapper.eq("warehouse_id", query.getWarehouseId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("receipt_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("receipt_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<GoodsReceipt> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);

        List<GoodsReceipt> records = result.getRecords();
        Map<Long, List<GoodsReceiptItem>> items = loadItems(records.stream()
                .map(GoodsReceipt::getId).collect(Collectors.toSet()));
        Map<Long, Item> itemMap = loadItemMap(items.values().stream()
                .flatMap(Collection::stream).map(GoodsReceiptItem::getItemId).collect(Collectors.toSet()));
        Map<Long, PurchaseOrder> orders = loadOrderMap(records);
        Map<Long, Supplier> suppliers = loadSupplierMap(orders.values());
        Map<Long, Warehouse> warehouses = loadWarehouseMap(records);
        Map<Long, Employee> employees = loadEmployeeMap(records);
        Map<Long, SysDept> depts = loadDeptMap(records);

        List<GoodsReceiptVO> list = records.stream()
                .map(row -> toVO(row, items.getOrDefault(row.getId(), List.of()), itemMap,
                        orders, suppliers, warehouses, employees, depts))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public GoodsReceiptVO getReceipt(Long id) {
        GoodsReceipt receipt = getById(id);
        if (receipt == null) {
            throw new ServiceException("到货验收单不存在");
        }
        List<GoodsReceiptItem> items = itemMapper.selectList(new QueryWrapper<GoodsReceiptItem>()
                .eq("receipt_id", id).orderByAsc("id"));
        Map<Long, Item> itemMap = loadItemMap(items.stream()
                .map(GoodsReceiptItem::getItemId).collect(Collectors.toSet()));
        Map<Long, PurchaseOrder> orders = loadOrderMap(List.of(receipt));
        return toVO(receipt, items, itemMap, orders,
                loadSupplierMap(orders.values()), loadWarehouseMap(List.of(receipt)),
                loadEmployeeMap(List.of(receipt)), loadDeptMap(List.of(receipt)));
    }

    @Override
    @Transactional
    public GoodsReceiptVO createReceipt(ReceiptDTO dto) {
        PurchaseOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new ServiceException("只有已确认或部分到货的采购订单可以登记到货");
        }
        Warehouse warehouse = warehouseService.getById(dto.getWarehouseId());
        if (warehouse == null) {
            throw new ServiceException("入库仓库不存在");
        }
        GoodsReceipt receipt = new GoodsReceipt();
        String no = dto.getReceiptNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("goods_receipts");
        }
        if (count(new QueryWrapper<GoodsReceipt>().eq("receipt_no", no)) > 0) {
            throw new ServiceException("到货验收单号已存在");
        }
        receipt.setRecordId(RecordIdGenerator.generate("goods_receipts", no));
        receipt.setReceiptNo(no);
        receipt.setOrderId(dto.getOrderId());
        receipt.setWarehouseId(dto.getWarehouseId());
        receipt.setReceiptDate(dto.getReceiptDate() == null ? LocalDate.now() : dto.getReceiptDate());
        receipt.setReceiverId(dto.getReceiverId());
        receipt.setDeptId(dto.getDeptId());
        receipt.setRemark(dto.getRemark());
        receipt.setStatus(0);
        save(receipt);
        validateAndSaveItems(receipt, order, dto.getItems(), null);
        return getReceipt(receipt.getId());
    }

    @Override
    @Transactional
    public GoodsReceiptVO updateReceipt(Long id, ReceiptDTO dto) {
        GoodsReceipt receipt = getById(id);
        if (receipt == null) {
            throw new ServiceException("到货验收单不存在");
        }
        if (receipt.getStatus() != 0) {
            throw new ServiceException("只有待验收的到货验收单可以修改");
        }
        PurchaseOrder order = orderMapper.selectById(receipt.getOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (dto.getWarehouseId() != null && warehouseService.getById(dto.getWarehouseId()) == null) {
            throw new ServiceException("入库仓库不存在");
        }
        if (StringUtils.hasText(dto.getReceiptNo()) && !dto.getReceiptNo().equals(receipt.getReceiptNo())
                && count(new QueryWrapper<GoodsReceipt>().eq("receipt_no", dto.getReceiptNo())) > 0) {
            throw new ServiceException("到货验收单号已存在");
        }
        if (StringUtils.hasText(dto.getReceiptNo())) {
            receipt.setReceiptNo(dto.getReceiptNo());
        }
        receipt.setWarehouseId(dto.getWarehouseId() == null ? receipt.getWarehouseId() : dto.getWarehouseId());
        receipt.setReceiptDate(dto.getReceiptDate() == null ? receipt.getReceiptDate() : dto.getReceiptDate());
        receipt.setReceiverId(dto.getReceiverId());
        receipt.setDeptId(dto.getDeptId());
        receipt.setRemark(dto.getRemark());
        updateById(receipt);
        itemMapper.delete(new QueryWrapper<GoodsReceiptItem>().eq("receipt_id", id));
        validateAndSaveItems(receipt, order, dto.getItems(), id);
        return getReceipt(id);
    }

    @Override
    @Transactional
    public void deleteReceipt(Long id) {
        GoodsReceipt receipt = getById(id);
        if (receipt == null) {
            throw new ServiceException("到货验收单不存在");
        }
        if (receipt.getStatus() != 0 && receipt.getStatus() != 3) {
            throw new ServiceException("只有待验收或已取消的到货验收单可以删除");
        }
        itemMapper.delete(new QueryWrapper<GoodsReceiptItem>().eq("receipt_id", id));
        removeById(id);
    }

    @Override
    @Transactional
    public GoodsReceiptVO completeReceipt(Long id) {
        GoodsReceipt receipt = getById(id);
        if (receipt == null) {
            throw new ServiceException("到货验收单不存在");
        }
        if (receipt.getStatus() != 0 && receipt.getStatus() != 1) {
            throw new ServiceException("只有待验收或验收中的到货验收单可以完成");
        }
        List<GoodsReceiptItem> items = itemMapper.selectList(new QueryWrapper<GoodsReceiptItem>()
                .eq("receipt_id", id));
        if (items.isEmpty()) {
            throw new ServiceException("到货验收单没有明细");
        }
        for (GoodsReceiptItem item : items) {
            PoItem poItem = poItemMapper.selectById(item.getPoItemId());
            if (poItem == null) {
                throw new ServiceException("采购明细不存在");
            }
            BigDecimal received = poItem.getReceivedQuantity() == null
                    ? BigDecimal.ZERO : poItem.getReceivedQuantity();
            poItem.setReceivedQuantity(received.add(item.getReceivedQty()));
            poItemMapper.updateById(poItem);
        }
        receipt.setStatus(2);
        updateById(receipt);

        PurchaseOrder order = orderMapper.selectById(receipt.getOrderId());
        if (order != null) {
            List<PoItem> poItems = poItemMapper.selectList(new QueryWrapper<PoItem>()
                    .eq("order_id", order.getId()));
            boolean allReceived = poItems.stream().allMatch(po ->
                    po.getReceivedQuantity() != null && po.getQuantity() != null
                            && po.getReceivedQuantity().compareTo(po.getQuantity()) >= 0);
            order.setStatus(allReceived ? 3 : 2);
            orderMapper.updateById(order);
        }
        return getReceipt(id);
    }

    @Override
    @Transactional
    public GoodsReceiptVO cancelReceipt(Long id) {
        GoodsReceipt receipt = getById(id);
        if (receipt == null) {
            throw new ServiceException("到货验收单不存在");
        }
        if (receipt.getStatus() != 0 && receipt.getStatus() != 1) {
            throw new ServiceException("只有待验收或验收中的到货验收单可以取消");
        }
        receipt.setStatus(3);
        updateById(receipt);
        return getReceipt(id);
    }

    private void validateAndSaveItems(GoodsReceipt receipt, PurchaseOrder order,
                                      List<ReceiptItemDTO> items, Long excludeReceiptId) {
        Map<Long, PoItem> poItems = poItemMapper.selectList(new QueryWrapper<PoItem>()
                        .eq("order_id", order.getId()))
                .stream().collect(Collectors.toMap(PoItem::getId, Function.identity()));
        Map<Long, BigDecimal> pending = loadPending(receipt.getOrderId(), excludeReceiptId);
        for (ReceiptItemDTO dto : items) {
            PoItem poItem = poItems.get(dto.getPoItemId());
            if (poItem == null) {
                throw new ServiceException("采购明细不属于该采购订单");
            }
            BigDecimal received = dto.getReceivedQty() == null ? BigDecimal.ZERO : dto.getReceivedQty();
            if (received.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ServiceException("到货数量必须大于 0");
            }
            BigDecimal qualified = dto.getQualifiedQty();
            BigDecimal rejected = dto.getRejectedQty();
            if (qualified == null && rejected == null) {
                qualified = received;
                rejected = BigDecimal.ZERO;
            } else if (qualified == null) {
                qualified = received.subtract(rejected);
            } else if (rejected == null) {
                rejected = received.subtract(qualified);
            }
            if (qualified.compareTo(BigDecimal.ZERO) < 0 || rejected.compareTo(BigDecimal.ZERO) < 0) {
                throw new ServiceException("合格数量和不合格数量不能为负数");
            }
            if (qualified.add(rejected).compareTo(received) != 0) {
                throw new ServiceException("合格数量 + 不合格数量必须等于到货数量");
            }
            BigDecimal alreadyReceived = poItem.getReceivedQuantity() == null
                    ? BigDecimal.ZERO : poItem.getReceivedQuantity();
            BigDecimal alreadyPending = pending.getOrDefault(poItem.getId(), BigDecimal.ZERO);
            BigDecimal total = alreadyReceived.add(alreadyPending).add(received);
            if (poItem.getQuantity() != null && total.compareTo(poItem.getQuantity()) > 0) {
                throw new ServiceException("到货数量超过采购订单剩余数量："
                        + (poItem.getQuantity().subtract(alreadyReceived).subtract(alreadyPending)));
            }

            GoodsReceiptItem row = new GoodsReceiptItem();
            row.setRecordId(RecordIdGenerator.generate("goods_receipt_items",
                    receipt.getReceiptNo() + "|" + poItem.getId()));
            row.setReceiptId(receipt.getId());
            row.setPoItemId(poItem.getId());
            row.setItemId(poItem.getItemId());
            row.setReceivedQty(received);
            row.setQualifiedQty(qualified);
            row.setRejectedQty(rejected);
            row.setRemark(dto.getRemark());
            itemMapper.insert(row);
        }
    }

    private Map<Long, BigDecimal> loadPending(Long orderId, Long excludeReceiptId) {
        List<GoodsReceipt> receipts = list(new QueryWrapper<GoodsReceipt>()
                .eq("order_id", orderId).in("status", 0, 1));
        Set<Long> ids = receipts.stream().map(GoodsReceipt::getId)
                .filter(id -> !id.equals(excludeReceiptId)).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemMapper.selectList(new QueryWrapper<GoodsReceiptItem>().in("receipt_id", ids))
                .stream().collect(Collectors.groupingBy(GoodsReceiptItem::getPoItemId,
                        Collectors.reducing(BigDecimal.ZERO,
                                item -> item.getReceivedQty() == null ? BigDecimal.ZERO : item.getReceivedQty(),
                                BigDecimal::add)));
    }

    private Map<Long, List<GoodsReceiptItem>> loadItems(Set<Long> receiptIds) {
        if (receiptIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemMapper.selectList(new QueryWrapper<GoodsReceiptItem>()
                        .in("receipt_id", receiptIds).orderByAsc("id"))
                .stream().collect(Collectors.groupingBy(GoodsReceiptItem::getReceiptId));
    }

    private Map<Long, Item> loadItemMap(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemService.listByIds(ids).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
    }

    private Map<Long, PurchaseOrder> loadOrderMap(Collection<GoodsReceipt> rows) {
        Set<Long> ids = rows.stream().map(GoodsReceipt::getOrderId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return orderMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(PurchaseOrder::getId, Function.identity()));
    }

    private Map<Long, Supplier> loadSupplierMap(Collection<PurchaseOrder> orders) {
        Set<Long> ids = orders.stream().map(PurchaseOrder::getSupplierId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return supplierService.listByIds(ids).stream()
                .collect(Collectors.toMap(Supplier::getId, Function.identity()));
    }

    private Map<Long, Warehouse> loadWarehouseMap(Collection<GoodsReceipt> rows) {
        Set<Long> ids = rows.stream().map(GoodsReceipt::getWarehouseId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return warehouseService.listByIds(ids).stream()
                .collect(Collectors.toMap(Warehouse::getId, Function.identity()));
    }

    private Map<Long, Employee> loadEmployeeMap(Collection<GoodsReceipt> rows) {
        Set<Long> ids = rows.stream().map(GoodsReceipt::getReceiverId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return employeeService.listByIds(ids).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
    }

    private Map<Long, SysDept> loadDeptMap(Collection<GoodsReceipt> rows) {
        Set<Long> ids = rows.stream().map(GoodsReceipt::getDeptId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return deptService.listByIds(ids).stream()
                .collect(Collectors.toMap(SysDept::getId, Function.identity()));
    }

    private GoodsReceiptVO toVO(GoodsReceipt row,
                                List<GoodsReceiptItem> items,
                                Map<Long, Item> itemMap,
                                Map<Long, PurchaseOrder> orders,
                                Map<Long, Supplier> suppliers,
                                Map<Long, Warehouse> warehouses,
                                Map<Long, Employee> employees,
                                Map<Long, SysDept> depts) {
        GoodsReceiptVO vo = new GoodsReceiptVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setReceiptNo(row.getReceiptNo());
        vo.setOrderId(row.getOrderId());
        PurchaseOrder order = orders.get(row.getOrderId());
        if (order != null) {
            vo.setOrderNo(order.getOrderNo());
            Supplier supplier = suppliers.get(order.getSupplierId());
            vo.setSupplierName(supplier == null ? null : supplier.getSupplierName());
        }
        vo.setWarehouseId(row.getWarehouseId());
        Warehouse warehouse = row.getWarehouseId() == null ? null : warehouses.get(row.getWarehouseId());
        vo.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());
        vo.setReceiptDate(row.getReceiptDate());
        vo.setReceiverId(row.getReceiverId());
        Employee receiver = row.getReceiverId() == null ? null : employees.get(row.getReceiverId());
        vo.setReceiverName(receiver == null ? null : receiver.getName());
        vo.setDeptId(row.getDeptId());
        SysDept dept = row.getDeptId() == null ? null : depts.get(row.getDeptId());
        vo.setDeptName(dept == null ? null : dept.getDeptName());
        vo.setStatus(row.getStatus());
        vo.setStatusText(statusText(row.getStatus()));
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        vo.setItemCount(items.size());
        vo.setInboundGenerated(inboundOrderMapper.selectCount(new QueryWrapper<InboundOrder>()
                .eq("source_order_id", row.getId())
                .eq("inbound_type", 1)
                .ne("status", 3)) > 0);

        List<GoodsReceiptItemVO> itemVOs = new ArrayList<>();
        for (GoodsReceiptItem item : items) {
            GoodsReceiptItemVO itemVO = new GoodsReceiptItemVO();
            itemVO.setId(item.getId());
            itemVO.setRecordId(item.getRecordId());
            itemVO.setPoItemId(item.getPoItemId());
            itemVO.setItemId(item.getItemId());
            Item master = itemMap.get(item.getItemId());
            if (master != null) {
                itemVO.setItemCode(master.getItemCode());
                itemVO.setItemName(master.getItemName());
                itemVO.setUnit(master.getUnit());
            }
            itemVO.setReceivedQty(item.getReceivedQty());
            itemVO.setQualifiedQty(item.getQualifiedQty());
            itemVO.setRejectedQty(item.getRejectedQty());
            itemVO.setRemark(item.getRemark());
            itemVOs.add(itemVO);
        }
        vo.setItems(itemVOs);
        return vo;
    }

    private String statusText(Integer status) {
        if (status == null || status < 0 || status >= STATUS_TEXT.length) {
            return "-";
        }
        return STATUS_TEXT[status];
    }
}
