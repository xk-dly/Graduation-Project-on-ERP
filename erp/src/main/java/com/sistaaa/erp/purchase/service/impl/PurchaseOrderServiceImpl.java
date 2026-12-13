package com.sistaaa.erp.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.service.EmployeeService;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Supplier;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.masterdata.service.SupplierService;
import com.sistaaa.erp.purchase.dto.AuditDTO;
import com.sistaaa.erp.purchase.dto.OrderChangeDTO;
import com.sistaaa.erp.purchase.dto.OrderDTO;
import com.sistaaa.erp.purchase.dto.OrderItemDTO;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.entity.GoodsReceipt;
import com.sistaaa.erp.purchase.entity.PoItem;
import com.sistaaa.erp.purchase.entity.PurchaseOrder;
import com.sistaaa.erp.purchase.entity.PurchaseOrderChange;
import com.sistaaa.erp.purchase.entity.PurchaseRequisition;
import com.sistaaa.erp.purchase.entity.SupplierPrice;
import com.sistaaa.erp.purchase.mapper.GoodsReceiptMapper;
import com.sistaaa.erp.purchase.mapper.PoItemMapper;
import com.sistaaa.erp.purchase.mapper.PurchaseOrderChangeMapper;
import com.sistaaa.erp.purchase.mapper.PurchaseOrderMapper;
import com.sistaaa.erp.purchase.mapper.PurchaseRequisitionMapper;
import com.sistaaa.erp.purchase.mapper.SupplierPriceMapper;
import com.sistaaa.erp.purchase.service.PurchaseOrderService;
import com.sistaaa.erp.purchase.vo.OrderChangeVO;
import com.sistaaa.erp.purchase.vo.PoItemVO;
import com.sistaaa.erp.purchase.vo.PurchaseOrderVO;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.entity.SysUser;
import com.sistaaa.erp.system.service.SysDeptService;
import com.sistaaa.erp.system.service.SysUserService;
import org.springframework.boot.json.JacksonJsonParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder>
        implements PurchaseOrderService {

    private static final String[] STATUS_TEXT = {"待确认", "已确认", "部分到货", "已完成", "已取消"};
    private static final String[] CHANGE_STATUS_TEXT = {"待审批", "已通过", "已拒绝"};
    private static final String[] CHANGE_TYPE_TEXT = {"", "数量变更", "单价变更", "交期变更", "供应商变更", "其他变更"};

    private final PoItemMapper poItemMapper;
    private final PurchaseOrderChangeMapper changeMapper;
    private final PurchaseRequisitionMapper requisitionMapper;
    private final SupplierPriceMapper supplierPriceMapper;
    private final GoodsReceiptMapper receiptMapper;
    private final CodingRuleService codingRuleService;
    private final ItemService itemService;
    private final SupplierService supplierService;
    private final EmployeeService employeeService;
    private final SysDeptService deptService;
    private final SysUserService userService;
    private final JacksonJsonParser jsonParser = new JacksonJsonParser();

    public PurchaseOrderServiceImpl(PoItemMapper poItemMapper,
                                    PurchaseOrderChangeMapper changeMapper,
                                    PurchaseRequisitionMapper requisitionMapper,
                                    SupplierPriceMapper supplierPriceMapper,
                                    GoodsReceiptMapper receiptMapper,
                                    CodingRuleService codingRuleService,
                                    ItemService itemService,
                                    SupplierService supplierService,
                                    EmployeeService employeeService,
                                    SysDeptService deptService,
                                    SysUserService userService) {
        this.poItemMapper = poItemMapper;
        this.changeMapper = changeMapper;
        this.requisitionMapper = requisitionMapper;
        this.supplierPriceMapper = supplierPriceMapper;
        this.receiptMapper = receiptMapper;
        this.codingRuleService = codingRuleService;
        this.itemService = itemService;
        this.supplierService = supplierService;
        this.employeeService = employeeService;
        this.deptService = deptService;
        this.userService = userService;
    }

    @Override
    public PageResult<PurchaseOrderVO> pageOrders(PurchaseQueryDTO query) {
        QueryWrapper<PurchaseOrder> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("order_no", query.getKeyword().trim());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getSupplierId() != null) {
            wrapper.eq("supplier_id", query.getSupplierId());
        }
        if (query.getRequisitionId() != null) {
            wrapper.eq("requisition_id", query.getRequisitionId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("order_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("order_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<PurchaseOrder> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);

        List<PurchaseOrder> records = result.getRecords();
        Map<Long, List<PoItem>> items = loadItems(records.stream()
                .map(PurchaseOrder::getId).collect(Collectors.toSet()));
        Map<Long, Item> itemMap = loadItemMap(items.values().stream()
                .flatMap(Collection::stream).map(PoItem::getItemId).collect(Collectors.toSet()));
        Map<Long, Supplier> suppliers = loadSupplierMap(records);
        Map<Long, Employee> employees = loadEmployeeMap(records);
        Map<Long, SysDept> depts = loadDeptMap(records);
        Map<Long, SysUser> users = loadUserMap(records);
        Map<Long, PurchaseRequisition> requisitions = loadRequisitionMap(records);

        List<PurchaseOrderVO> list = records.stream()
                .map(row -> toVO(row, items.getOrDefault(row.getId(), List.of()), itemMap,
                        suppliers, employees, depts, users, requisitions, null))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PurchaseOrderVO getOrder(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        List<PoItem> items = poItemMapper.selectList(new QueryWrapper<PoItem>()
                .eq("order_id", id).orderByAsc("id"));
        List<PurchaseOrderChange> changes = changeMapper.selectList(new QueryWrapper<PurchaseOrderChange>()
                .eq("order_id", id).orderByDesc("id"));
        Map<Long, Item> itemMap = loadItemMap(items.stream()
                .map(PoItem::getItemId).collect(Collectors.toSet()));
        Map<Long, SysUser> users = loadUserMap(List.of(order));
        PurchaseOrderVO vo = toVO(order, items, itemMap, loadSupplierMap(List.of(order)),
                loadEmployeeMap(List.of(order)), loadDeptMap(List.of(order)),
                users, loadRequisitionMap(List.of(order)), changes);
        return vo;
    }

    @Override
    @Transactional
    public PurchaseOrderVO createOrder(OrderDTO dto) {
        Supplier supplier = supplierService.getById(dto.getSupplierId());
        if (supplier == null) {
            throw new ServiceException("供应商不存在");
        }
        PurchaseOrder order = new PurchaseOrder();
        String no = dto.getOrderNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("purchase_orders");
        }
        if (count(new QueryWrapper<PurchaseOrder>().eq("order_no", no)) > 0) {
            throw new ServiceException("采购订单号已存在");
        }
        order.setRecordId(RecordIdGenerator.generate("purchase_orders", no));
        order.setOrderNo(no);
        order.setSupplierId(dto.getSupplierId());
        order.setOrderDate(dto.getOrderDate() == null ? LocalDate.now() : dto.getOrderDate());
        order.setExpectedDate(dto.getExpectedDate());
        order.setRemark(dto.getRemark());
        LoginUser user = LoginUserContext.getOrThrow();
        order.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        order.setOperatorId(dto.getOperatorId() == null ? user.getEmployeeId() : dto.getOperatorId());
        order.setStatus(0);

        if (dto.getRequisitionId() != null) {
            PurchaseRequisition requisition = requisitionMapper.selectById(dto.getRequisitionId());
            if (requisition == null) {
                throw new ServiceException("采购申请不存在");
            }
            if (requisition.getStatus() != 2) {
                throw new ServiceException("只有已审批的采购申请可以转采购订单");
            }
            long exists = count(new QueryWrapper<PurchaseOrder>().eq("requisition_id", dto.getRequisitionId()));
            if (exists > 0) {
                throw new ServiceException("该采购申请已生成采购订单");
            }
            order.setRequisitionId(dto.getRequisitionId());
            requisition.setStatus(4);
            requisitionMapper.updateById(requisition);
        }

        save(order);
        BigDecimal total = saveItems(order.getId(), dto.getItems());
        order.setTotalAmount(total);
        updateById(order);
        return getOrder(order.getId());
    }

    @Override
    @Transactional
    public PurchaseOrderVO updateOrder(Long id, OrderDTO dto) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new ServiceException("只有待确认的采购订单可以修改");
        }
        Supplier supplier = supplierService.getById(dto.getSupplierId());
        if (supplier == null) {
            throw new ServiceException("供应商不存在");
        }
        if (dto.getOrderNo() != null && !dto.getOrderNo().equals(order.getOrderNo())
                && count(new QueryWrapper<PurchaseOrder>().eq("order_no", dto.getOrderNo())) > 0) {
            throw new ServiceException("采购订单号已存在");
        }
        if (StringUtils.hasText(dto.getOrderNo())) {
            order.setOrderNo(dto.getOrderNo());
        }
        order.setSupplierId(dto.getSupplierId());
        order.setOrderDate(dto.getOrderDate() == null ? order.getOrderDate() : dto.getOrderDate());
        order.setExpectedDate(dto.getExpectedDate());
        order.setDeptId(dto.getDeptId());
        order.setOperatorId(dto.getOperatorId());
        order.setRemark(dto.getRemark());
        updateById(order);
        poItemMapper.delete(new QueryWrapper<PoItem>().eq("order_id", id));
        BigDecimal total = saveItems(id, dto.getItems());
        order.setTotalAmount(total);
        updateById(order);
        return getOrder(id);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new ServiceException("只有待确认的采购订单可以删除");
        }
        poItemMapper.delete(new QueryWrapper<PoItem>().eq("order_id", id));
        changeMapper.delete(new QueryWrapper<PurchaseOrderChange>().eq("order_id", id));
        supplierPriceMapper.delete(new QueryWrapper<SupplierPrice>().eq("order_id", id));
        removeById(id);
        revertRequisition(order.getRequisitionId());
    }

    @Override
    @Transactional
    public PurchaseOrderVO confirmOrder(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new ServiceException("只有待确认的采购订单可以确认");
        }
        LoginUser user = LoginUserContext.getOrThrow();
        order.setStatus(1);
        order.setAuditedBy(user.getUserId());
        order.setAuditedAt(LocalDateTime.now());
        order.setAuditRemark("采购订单已确认");
        updateById(order);

        List<PoItem> items = poItemMapper.selectList(new QueryWrapper<PoItem>().eq("order_id", id));
        for (PoItem item : items) {
            SupplierPrice price = new SupplierPrice();
            price.setRecordId(RecordIdGenerator.generate("supplier_prices",
                    order.getOrderNo() + "|" + item.getItemId()));
            price.setSupplierId(order.getSupplierId());
            price.setItemId(item.getItemId());
            price.setPrice(item.getUnitPrice());
            price.setCurrency("CNY");
            price.setEffectiveDate(order.getOrderDate());
            price.setSourceType(1);
            price.setOrderId(order.getId());
            price.setStatus(1);
            price.setRemark("采购订单确认时记录");
            supplierPriceMapper.insert(price);
        }
        return getOrder(id);
    }

    @Override
    @Transactional
    public PurchaseOrderVO cancelOrder(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new ServiceException("只有待确认或已确认的采购订单可以取消");
        }
        List<GoodsReceipt> receipts = receiptMapper.selectList(new QueryWrapper<GoodsReceipt>()
                .eq("order_id", id).ne("status", 3));
        if (!receipts.isEmpty()) {
            throw new ServiceException("该采购订单已有到货验收单，不能取消");
        }
        List<PoItem> items = poItemMapper.selectList(new QueryWrapper<PoItem>().eq("order_id", id));
        for (PoItem item : items) {
            if (item.getReceivedQuantity() != null && item.getReceivedQuantity().compareTo(BigDecimal.ZERO) > 0) {
                throw new ServiceException("该采购订单已有到货数量，不能取消");
            }
        }
        order.setStatus(4);
        updateById(order);
        revertRequisition(order.getRequisitionId());
        return getOrder(id);
    }

    @Override
    public PageResult<OrderChangeVO> pageChanges(PurchaseQueryDTO query) {
        QueryWrapper<PurchaseOrderChange> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("change_no", query.getKeyword().trim());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getOrderId() != null) {
            wrapper.eq("order_id", query.getOrderId());
        }
        wrapper.orderByDesc("id");
        Page<PurchaseOrderChange> result = changeMapper.selectPage(
                new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<PurchaseOrderChange> records = result.getRecords();
        Map<Long, PurchaseOrder> orders = loadOrderMap(records);
        Map<Long, SysUser> users = loadUserMapForChanges(records);
        List<OrderChangeVO> list = records.stream()
                .map(row -> toChangeVO(row, orders.get(row.getOrderId()), users))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public OrderChangeVO createChange(OrderChangeDTO dto) {
        PurchaseOrder order = getById(dto.getOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new ServiceException("只有待确认或已确认的采购订单可以发起变更");
        }
        if (dto.getChangeType() < 1 || dto.getChangeType() > 5) {
            throw new ServiceException("变更类型不合法");
        }
        PurchaseOrderChange change = new PurchaseOrderChange();
        String no = codingRuleService.generateCode("purchase_order_changes");
        change.setRecordId(RecordIdGenerator.generate("purchase_order_changes", no));
        change.setOrderId(order.getId());
        change.setChangeNo(no);
        change.setChangeType(dto.getChangeType());
        change.setBeforeData(dto.getBeforeData());
        change.setAfterData(dto.getAfterData());
        change.setChangeReason(dto.getChangeReason());
        change.setStatus(0);
        changeMapper.insert(change);
        return toChangeVO(change, order, Collections.emptyMap());
    }

    @Override
    @Transactional
    public OrderChangeVO auditChange(Long changeId, AuditDTO dto) {
        PurchaseOrderChange change = changeMapper.selectById(changeId);
        if (change == null) {
            throw new ServiceException("变更单不存在");
        }
        if (change.getStatus() != 0) {
            throw new ServiceException("只有待审批的变更单可以审批");
        }
        PurchaseOrder order = getById(change.getOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        LoginUser user = LoginUserContext.getOrThrow();
        change.setAuditedBy(user.getUserId());
        change.setAuditedAt(LocalDateTime.now());
        change.setAuditRemark(dto.getRemark());
        if (Boolean.TRUE.equals(dto.getApproved())) {
            applyChange(order, change);
            change.setStatus(1);
        } else {
            change.setStatus(2);
        }
        changeMapper.updateById(change);
        return toChangeVO(change, getById(change.getOrderId()), Collections.emptyMap());
    }

    private void applyChange(PurchaseOrder order, PurchaseOrderChange change) {
        java.util.Map<String, Object> after = parseJson(change.getAfterData());
        switch (change.getChangeType()) {
            case 1 -> {
                PoItem item = requireChangeItem(order, requireItemId(after));
                BigDecimal quantity = requireDecimal(after.get("quantity"), "quantity");
                if (item.getReceivedQuantity() != null
                        && item.getReceivedQuantity().compareTo(quantity) > 0) {
                    throw new ServiceException("变更后的数量小于已到货数量");
                }
                item.setQuantity(quantity);
                item.setAmount(item.getUnitPrice().multiply(quantity).setScale(2, RoundingMode.HALF_UP));
                poItemMapper.updateById(item);
                refreshTotal(order);
            }
            case 2 -> {
                PoItem item = requireChangeItem(order, requireItemId(after));
                BigDecimal price = requireDecimal(after.get("unitPrice"), "unitPrice");
                item.setUnitPrice(price);
                item.setAmount(price.multiply(item.getQuantity()).setScale(2, RoundingMode.HALF_UP));
                poItemMapper.updateById(item);
                refreshTotal(order);
            }
            case 3 -> {
                Object date = after.get("expectedDate");
                if (date == null || !StringUtils.hasText(date.toString())) {
                    throw new ServiceException("变更数据缺少 expectedDate");
                }
                order.setExpectedDate(LocalDate.parse(date.toString()));
                updateById(order);
            }
            case 4 -> {
                long supplierId = toLong(after.get("supplierId"));
                if (supplierId <= 0 || supplierService.getById(supplierId) == null) {
                    throw new ServiceException("变更数据供应商不存在");
                }
                order.setSupplierId(supplierId);
                updateById(order);
            }
            default -> {
                // 其他变更只保留记录
            }
        }
    }

    private PoItem requireChangeItem(PurchaseOrder order, long itemId) {
        PoItem item = poItemMapper.selectOne(new QueryWrapper<PoItem>()
                .eq("order_id", order.getId()).eq("item_id", itemId).last("LIMIT 1"));
        if (item == null) {
            throw new ServiceException("采购订单中不存在该物料明细");
        }
        return item;
    }

    private long requireItemId(java.util.Map<String, Object> data) {
        long itemId = toLong(data.get("itemId"));
        if (itemId <= 0) {
            throw new ServiceException("变更数据缺少 itemId");
        }
        return itemId;
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        try {
            return new BigDecimal(value.toString()).longValue();
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private BigDecimal requireDecimal(Object value, String field) {
        if (value == null) {
            throw new ServiceException("变更数据缺少数值字段 " + field);
        }
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            throw new ServiceException("变更数据字段 " + field + " 不是数字");
        }
    }

    private java.util.Map<String, Object> parseJson(String json) {
        if (!StringUtils.hasText(json)) {
            throw new ServiceException("变更数据不能为空");
        }
        try {
            return jsonParser.parseMap(json);
        } catch (Exception e) {
            throw new ServiceException("变更数据不是合法的 JSON");
        }
    }

    private void refreshTotal(PurchaseOrder order) {
        List<PoItem> items = poItemMapper.selectList(new QueryWrapper<PoItem>().eq("order_id", order.getId()));
        BigDecimal total = items.stream()
                .map(item -> item.getAmount() == null ? BigDecimal.ZERO : item.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);
        updateById(order);
    }

    private BigDecimal saveItems(Long orderId, List<OrderItemDTO> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemDTO dto : items) {
            Item item = itemService.getById(dto.getItemId());
            if (item == null) {
                throw new ServiceException("物料不存在: " + dto.getItemId());
            }
            PoItem row = new PoItem();
            row.setRecordId(RecordIdGenerator.generate("po_items", item.getItemCode() + "|" + orderId));
            row.setOrderId(orderId);
            row.setItemId(dto.getItemId());
            row.setQuantity(dto.getQuantity());
            row.setUnitPrice(dto.getUnitPrice());
            BigDecimal amount = dto.getUnitPrice().multiply(dto.getQuantity())
                    .setScale(2, RoundingMode.HALF_UP);
            row.setAmount(amount);
            row.setReceivedQuantity(BigDecimal.ZERO);
            row.setRemark(dto.getRemark());
            poItemMapper.insert(row);
            total = total.add(amount);
        }
        return total;
    }

    private void revertRequisition(Long requisitionId) {
        if (requisitionId == null) {
            return;
        }
        PurchaseRequisition requisition = requisitionMapper.selectById(requisitionId);
        if (requisition != null && requisition.getStatus() == 4) {
            requisition.setStatus(2);
            requisitionMapper.updateById(requisition);
        }
    }

    private Map<Long, List<PoItem>> loadItems(Set<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return poItemMapper.selectList(new QueryWrapper<PoItem>()
                        .in("order_id", orderIds).orderByAsc("id"))
                .stream().collect(Collectors.groupingBy(PoItem::getOrderId));
    }

    private Map<Long, Item> loadItemMap(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemService.listByIds(ids).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
    }

    private Map<Long, Supplier> loadSupplierMap(Collection<PurchaseOrder> rows) {
        Set<Long> ids = rows.stream().map(PurchaseOrder::getSupplierId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return supplierService.listByIds(ids).stream()
                .collect(Collectors.toMap(Supplier::getId, Function.identity()));
    }

    private Map<Long, Employee> loadEmployeeMap(Collection<PurchaseOrder> rows) {
        Set<Long> ids = rows.stream().map(PurchaseOrder::getOperatorId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return employeeService.listByIds(ids).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
    }

    private Map<Long, SysDept> loadDeptMap(Collection<PurchaseOrder> rows) {
        Set<Long> ids = rows.stream().map(PurchaseOrder::getDeptId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return deptService.listByIds(ids).stream()
                .collect(Collectors.toMap(SysDept::getId, Function.identity()));
    }

    private Map<Long, SysUser> loadUserMap(Collection<PurchaseOrder> rows) {
        Set<Long> ids = rows.stream().map(PurchaseOrder::getAuditedBy)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return userService.listByIds(ids).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
    }

    private Map<Long, SysUser> loadUserMapForChanges(Collection<PurchaseOrderChange> rows) {
        Set<Long> ids = rows.stream().map(PurchaseOrderChange::getAuditedBy)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return userService.listByIds(ids).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
    }

    private Map<Long, PurchaseRequisition> loadRequisitionMap(Collection<PurchaseOrder> rows) {
        Set<Long> ids = rows.stream().map(PurchaseOrder::getRequisitionId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return requisitionMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(PurchaseRequisition::getId, Function.identity()));
    }

    private Map<Long, PurchaseOrder> loadOrderMap(Collection<PurchaseOrderChange> rows) {
        Set<Long> ids = rows.stream().map(PurchaseOrderChange::getOrderId)
                .filter(id -> id != null).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return baseMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(PurchaseOrder::getId, Function.identity()));
    }

    private PurchaseOrderVO toVO(PurchaseOrder row,
                                 List<PoItem> items,
                                 Map<Long, Item> itemMap,
                                 Map<Long, Supplier> suppliers,
                                 Map<Long, Employee> employees,
                                 Map<Long, SysDept> depts,
                                 Map<Long, SysUser> users,
                                 Map<Long, PurchaseRequisition> requisitions,
                                 List<PurchaseOrderChange> changes) {
        PurchaseOrderVO vo = new PurchaseOrderVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setOrderNo(row.getOrderNo());
        vo.setSupplierId(row.getSupplierId());
        Supplier supplier = suppliers.get(row.getSupplierId());
        vo.setSupplierName(supplier == null ? null : supplier.getSupplierName());
        vo.setRequisitionId(row.getRequisitionId());
        PurchaseRequisition requisition = row.getRequisitionId() == null
                ? null : requisitions.get(row.getRequisitionId());
        vo.setRequisitionNo(requisition == null ? null : requisition.getRequisitionNo());
        vo.setOrderDate(row.getOrderDate());
        vo.setExpectedDate(row.getExpectedDate());
        vo.setTotalAmount(row.getTotalAmount());
        vo.setStatus(row.getStatus());
        vo.setStatusText(statusText(row.getStatus()));
        vo.setDeptId(row.getDeptId());
        SysDept dept = row.getDeptId() == null ? null : depts.get(row.getDeptId());
        vo.setDeptName(dept == null ? null : dept.getDeptName());
        vo.setOperatorId(row.getOperatorId());
        Employee operator = row.getOperatorId() == null ? null : employees.get(row.getOperatorId());
        vo.setOperatorName(operator == null ? null : operator.getName());
        vo.setAuditedBy(row.getAuditedBy());
        SysUser auditor = row.getAuditedBy() == null ? null : users.get(row.getAuditedBy());
        vo.setAuditedByName(auditor == null ? null : auditor.getRealName());
        vo.setAuditedAt(row.getAuditedAt());
        vo.setAuditRemark(row.getAuditRemark());
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        vo.setItemCount(items.size());

        List<PoItemVO> itemVOs = new ArrayList<>();
        for (PoItem item : items) {
            PoItemVO itemVO = new PoItemVO();
            itemVO.setId(item.getId());
            itemVO.setRecordId(item.getRecordId());
            itemVO.setItemId(item.getItemId());
            Item master = itemMap.get(item.getItemId());
            if (master != null) {
                itemVO.setItemCode(master.getItemCode());
                itemVO.setItemName(master.getItemName());
                itemVO.setUnit(master.getUnit());
            }
            itemVO.setQuantity(item.getQuantity());
            itemVO.setUnitPrice(item.getUnitPrice());
            itemVO.setAmount(item.getAmount());
            itemVO.setReceivedQuantity(item.getReceivedQuantity());
            itemVO.setRemark(item.getRemark());
            itemVOs.add(itemVO);
        }
        vo.setItems(itemVOs);
        if (changes != null) {
            Map<Long, SysUser> changeUsers = loadUserMapForChanges(changes);
            vo.setChanges(changes.stream()
                    .map(change -> toChangeVO(change, row, changeUsers))
                    .toList());
        }
        return vo;
    }

    private OrderChangeVO toChangeVO(PurchaseOrderChange change, PurchaseOrder order,
                                     Map<Long, SysUser> users) {
        OrderChangeVO vo = new OrderChangeVO();
        vo.setId(change.getId());
        vo.setRecordId(change.getRecordId());
        vo.setOrderId(change.getOrderId());
        vo.setOrderNo(order == null ? null : order.getOrderNo());
        vo.setChangeNo(change.getChangeNo());
        vo.setChangeType(change.getChangeType());
        vo.setChangeTypeText(changeTypeText(change.getChangeType()));
        vo.setBeforeData(change.getBeforeData());
        vo.setAfterData(change.getAfterData());
        vo.setChangeReason(change.getChangeReason());
        vo.setStatus(change.getStatus());
        vo.setStatusText(changeStatusText(change.getStatus()));
        vo.setAuditedBy(change.getAuditedBy());
        SysUser auditor = change.getAuditedBy() == null ? null : users.get(change.getAuditedBy());
        vo.setAuditedByName(auditor == null ? null : auditor.getRealName());
        vo.setAuditedAt(change.getAuditedAt());
        vo.setAuditRemark(change.getAuditRemark());
        vo.setCreatedAt(change.getCreatedAt());
        return vo;
    }

    private String statusText(Integer status) {
        if (status == null || status < 0 || status >= STATUS_TEXT.length) {
            return "-";
        }
        return STATUS_TEXT[status];
    }

    private String changeStatusText(Integer status) {
        if (status == null || status < 0 || status >= CHANGE_STATUS_TEXT.length) {
            return "-";
        }
        return CHANGE_STATUS_TEXT[status];
    }

    private String changeTypeText(Integer type) {
        if (type == null || type < 0 || type >= CHANGE_TYPE_TEXT.length) {
            return "-";
        }
        return CHANGE_TYPE_TEXT[type];
    }
}
