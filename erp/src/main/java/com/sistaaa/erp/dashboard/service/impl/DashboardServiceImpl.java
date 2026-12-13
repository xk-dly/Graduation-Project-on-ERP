package com.sistaaa.erp.dashboard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sistaaa.erp.dashboard.service.DashboardService;
import com.sistaaa.erp.dashboard.vo.DashboardKpiVO;
import com.sistaaa.erp.dashboard.vo.DashboardVO;
import com.sistaaa.erp.dashboard.vo.InventoryAlertVO;
import com.sistaaa.erp.dashboard.vo.TodoItemVO;
import com.sistaaa.erp.finance.entity.FinancialTransaction;
import com.sistaaa.erp.finance.entity.Payable;
import com.sistaaa.erp.finance.entity.Receivable;
import com.sistaaa.erp.finance.mapper.FinancialTransactionMapper;
import com.sistaaa.erp.finance.mapper.PayableMapper;
import com.sistaaa.erp.finance.mapper.ReceivableMapper;
import com.sistaaa.erp.finance.vo.FinanceMonthlyVO;
import com.sistaaa.erp.inventory.entity.Inventory;
import com.sistaaa.erp.inventory.mapper.StockInventoryMapper;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.entity.Warehouse;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.masterdata.service.WarehouseService;
import com.sistaaa.erp.production.entity.WorkOrder;
import com.sistaaa.erp.production.entity.WorkOrderCompletion;
import com.sistaaa.erp.production.mapper.WorkOrderCompletionMapper;
import com.sistaaa.erp.production.mapper.WorkOrderMapper;
import com.sistaaa.erp.production.vo.WorkOrderProgressVO;
import com.sistaaa.erp.purchase.entity.GoodsReceipt;
import com.sistaaa.erp.purchase.entity.PurchaseOrder;
import com.sistaaa.erp.purchase.entity.PurchaseRequisition;
import com.sistaaa.erp.purchase.mapper.GoodsReceiptMapper;
import com.sistaaa.erp.purchase.mapper.PurchaseOrderMapper;
import com.sistaaa.erp.purchase.mapper.PurchaseRequisitionMapper;
import com.sistaaa.erp.sales.entity.SalesOrder;
import com.sistaaa.erp.sales.mapper.SalesOrderMapper;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.service.SysDeptService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final PurchaseRequisitionMapper requisitionMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final GoodsReceiptMapper receiptMapper;
    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderCompletionMapper completionMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final ReceivableMapper receivableMapper;
    private final PayableMapper payableMapper;
    private final FinancialTransactionMapper transactionMapper;
    private final StockInventoryMapper inventoryMapper;
    private final ItemService itemService;
    private final WarehouseService warehouseService;
    private final SysDeptService deptService;

    public DashboardServiceImpl(PurchaseRequisitionMapper requisitionMapper,
                                PurchaseOrderMapper purchaseOrderMapper,
                                GoodsReceiptMapper receiptMapper,
                                WorkOrderMapper workOrderMapper,
                                WorkOrderCompletionMapper completionMapper,
                                SalesOrderMapper salesOrderMapper,
                                ReceivableMapper receivableMapper,
                                PayableMapper payableMapper,
                                FinancialTransactionMapper transactionMapper,
                                StockInventoryMapper inventoryMapper,
                                ItemService itemService,
                                WarehouseService warehouseService,
                                SysDeptService deptService) {
        this.requisitionMapper = requisitionMapper;
        this.purchaseOrderMapper = purchaseOrderMapper;
        this.receiptMapper = receiptMapper;
        this.workOrderMapper = workOrderMapper;
        this.completionMapper = completionMapper;
        this.salesOrderMapper = salesOrderMapper;
        this.receivableMapper = receivableMapper;
        this.payableMapper = payableMapper;
        this.transactionMapper = transactionMapper;
        this.inventoryMapper = inventoryMapper;
        this.itemService = itemService;
        this.warehouseService = warehouseService;
        this.deptService = deptService;
    }

    @Override
    public DashboardVO summary() {
        Scope scope = resolveScope();
        DashboardVO vo = new DashboardVO();

        long pendingRequisitions = count(requisitionMapper, scope, "dept_id", "applicant_id",
                new QueryWrapper<PurchaseRequisition>().eq("status", 1));
        long pendingPurchaseOrders = count(purchaseOrderMapper, scope, "dept_id", "operator_id",
                new QueryWrapper<PurchaseOrder>().eq("status", 0));
        long pendingReceipts = count(receiptMapper, scope, "dept_id", "receiver_id",
                new QueryWrapper<GoodsReceipt>().in("status", 0, 1));
        long pendingWorkOrders = count(workOrderMapper, scope, "dept_id", "operator_id",
                new QueryWrapper<WorkOrder>().in("status", 0, 1));
        long pendingSalesOrders = count(salesOrderMapper, scope, "dept_id", "operator_id",
                new QueryWrapper<SalesOrder>().eq("status", 0));
        long overdueReceivables = count(receivableMapper, scope, "dept_id", "created_by",
                new QueryWrapper<Receivable>().ne("status", 2).lt("due_date", LocalDate.now()));

        List<InventoryAlertVO> alerts = inventoryAlerts();
        long inventoryAlertCount = alerts.size();

        DashboardKpiVO kpi = new DashboardKpiVO();
        YearMonth month = YearMonth.now();
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.atEndOfMonth();
        List<FinancialTransaction> monthTransactions = transactionMapper.selectList(scoped(
                new QueryWrapper<FinancialTransaction>()
                        .ge("transaction_date", monthStart)
                        .le("transaction_date", monthEnd),
                scope, "dept_id", "operator_id"));
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        for (FinancialTransaction tx : monthTransactions) {
            if (tx.getTransactionType() != null && tx.getTransactionType() == 1) {
                income = income.add(nvl(tx.getAmount()));
            } else {
                expense = expense.add(nvl(tx.getAmount()));
            }
        }
        kpi.setIncome(income);
        kpi.setExpense(expense);
        kpi.setNet(income.subtract(expense));
        kpi.setReceivableBalance(receivableBalance(scope));
        kpi.setPayableBalance(payableBalance(scope));
        kpi.setInventoryAlertCount(inventoryAlertCount);
        kpi.setWorkOrderInProgress(count(workOrderMapper, scope, "dept_id", "operator_id",
                new QueryWrapper<WorkOrder>().eq("status", 2)));
        kpi.setPendingTotal(pendingRequisitions + pendingPurchaseOrders + pendingReceipts
                + pendingWorkOrders + pendingSalesOrders + overdueReceivables);
        vo.setKpi(kpi);

        List<TodoItemVO> todos = new ArrayList<>();
        todos.add(todo("requisition", "采购申请待审批", pendingRequisitions,
                "/purchase/requisitions", "status=1", "purchase:requisition:list"));
        todos.add(todo("purchaseOrder", "采购订单待确认", pendingPurchaseOrders,
                "/purchase/orders", "status=0", "purchase:order:list"));
        todos.add(todo("receipt", "到货验收待完成", pendingReceipts,
                "/purchase/receipts", "status=0", "purchase:receipt:list"));
        todos.add(todo("workOrder", "工单待下达/已下达", pendingWorkOrders,
                "/production/workOrders", "status=0", "production:workOrder:list"));
        todos.add(todo("salesOrder", "销售订单待确认", pendingSalesOrders,
                "/sales/orders", "status=0", "sales:order:list"));
        todos.add(todo("overdueReceivable", "应收逾期", overdueReceivables,
                "/finance/receivables", "", "finance:receivable:list"));
        todos.add(todo("inventoryAlert", "库存安全预警", inventoryAlertCount,
                "/inventory/stock", "alertOnly=true", "inventory:stock:list"));
        vo.setTodos(todos);

        vo.setMonthly(monthly(scope));
        vo.setInventoryAlerts(alerts);
        vo.setWorkOrderProgress(workOrderProgress(scope));
        return vo;
    }

    private TodoItemVO todo(String code, String label, long count,
                            String path, String query, String permission) {
        TodoItemVO item = new TodoItemVO();
        item.setCode(code);
        item.setLabel(label);
        item.setCount(count);
        item.setPath(path);
        item.setQuery(query);
        item.setPermission(permission);
        return item;
    }

    private List<FinanceMonthlyVO> monthly(Scope scope) {
        YearMonth current = YearMonth.now();
        YearMonth start = current.minusMonths(5);
        List<FinancialTransaction> rows = transactionMapper.selectList(scoped(
                new QueryWrapper<FinancialTransaction>()
                        .ge("transaction_date", start.atDay(1))
                        .le("transaction_date", current.atEndOfMonth()),
                scope, "dept_id", "operator_id"));
        Map<String, BigDecimal[]> map = new HashMap<>();
        for (FinancialTransaction tx : rows) {
            String period = YearMonth.from(tx.getTransactionDate()).toString();
            BigDecimal[] values = map.computeIfAbsent(period,
                    key -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (tx.getTransactionType() != null && tx.getTransactionType() == 1) {
                values[0] = values[0].add(nvl(tx.getAmount()));
            } else {
                values[1] = values[1].add(nvl(tx.getAmount()));
            }
        }
        List<FinanceMonthlyVO> list = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            String period = start.plusMonths(i).toString();
            BigDecimal[] values = map.getOrDefault(period,
                    new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            FinanceMonthlyVO vo = new FinanceMonthlyVO();
            vo.setPeriod(period);
            vo.setIncome(values[0]);
            vo.setExpense(values[1]);
            vo.setNet(values[0].subtract(values[1]));
            list.add(vo);
        }
        return list;
    }

    private List<InventoryAlertVO> inventoryAlerts() {
        List<Inventory> stocks = inventoryMapper.selectList(new QueryWrapper<>());
        if (stocks.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, Item> items = itemService.listByIds(stocks.stream()
                        .map(Inventory::getItemId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Item::getId, item -> item));
        Set<Long> warehouseIds = stocks.stream().map(Inventory::getWarehouseId)
                .collect(Collectors.toSet());
        Map<Long, Warehouse> warehouses = warehouseIds.isEmpty() ? Collections.emptyMap()
                : warehouseService.listByIds(warehouseIds).stream()
                .collect(Collectors.toMap(Warehouse::getId, warehouse -> warehouse));
        List<InventoryAlertVO> alerts = new ArrayList<>();
        for (Inventory stock : stocks) {
            Item item = items.get(stock.getItemId());
            if (item == null || item.getSafetyStock() == null
                    || item.getSafetyStock().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal available = nvl(stock.getQuantity()).subtract(nvl(stock.getReservedQuantity()));
            if (available.compareTo(item.getSafetyStock()) >= 0) {
                continue;
            }
            InventoryAlertVO vo = new InventoryAlertVO();
            vo.setItemId(item.getId());
            vo.setItemCode(item.getItemCode());
            vo.setItemName(item.getItemName());
            Warehouse warehouse = warehouses.get(stock.getWarehouseId());
            vo.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());
            vo.setAvailableQuantity(available);
            vo.setSafetyStock(item.getSafetyStock());
            alerts.add(vo);
        }
        alerts.sort((a, b) -> a.getAvailableQuantity().compareTo(b.getAvailableQuantity()));
        return alerts;
    }

    private List<WorkOrderProgressVO> workOrderProgress(Scope scope) {
        List<WorkOrder> orders = workOrderMapper.selectList(scoped(
                new QueryWrapper<WorkOrder>().in("status", 1, 2, 3),
                scope, "dept_id", "operator_id").orderByDesc("id"));
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        List<WorkOrder> top = orders.stream()
                .sorted((a, b) -> {
                    int sa = a.getStatus() == null ? 9 : a.getStatus();
                    int sb = b.getStatus() == null ? 9 : b.getStatus();
                    if (sa == 2 && sb != 2) return -1;
                    if (sb == 2 && sa != 2) return 1;
                    return b.getId().compareTo(a.getId());
                })
                .limit(5)
                .toList();
        Set<Long> ids = top.stream().map(WorkOrder::getId).collect(Collectors.toSet());
        Map<Long, BigDecimal> completed = completionMapper.selectList(new QueryWrapper<WorkOrderCompletion>()
                        .in("work_order_id", ids))
                .stream().collect(Collectors.groupingBy(WorkOrderCompletion::getWorkOrderId,
                        Collectors.reducing(BigDecimal.ZERO,
                                row -> nvl(row.getQuantity()), BigDecimal::add)));
        Map<Long, Item> items = itemService.listByIds(top.stream()
                        .map(WorkOrder::getProductId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Item::getId, item -> item));
        List<WorkOrderProgressVO> result = new ArrayList<>();
        for (WorkOrder order : top) {
            BigDecimal done = completed.getOrDefault(order.getId(), BigDecimal.ZERO);
            WorkOrderProgressVO vo = new WorkOrderProgressVO();
            vo.setWorkOrderId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setProductId(order.getProductId());
            Item item = items.get(order.getProductId());
            vo.setProductName(item == null ? null : item.getItemName());
            vo.setPlannedQuantity(order.getQuantity());
            vo.setCompletedQuantity(done);
            vo.setProgressPct(order.getQuantity() == null
                    || order.getQuantity().compareTo(BigDecimal.ZERO) <= 0
                    ? BigDecimal.ZERO
                    : done.multiply(BigDecimal.valueOf(100))
                    .divide(order.getQuantity(), 2, RoundingMode.HALF_UP));
            vo.setGoodQuantity(BigDecimal.ZERO);
            vo.setBadQuantity(BigDecimal.ZERO);
            vo.setWorkHours(BigDecimal.ZERO);
            vo.setStatus(order.getStatus());
            result.add(vo);
        }
        return result;
    }

    private BigDecimal receivableBalance(Scope scope) {
        BigDecimal total = BigDecimal.ZERO;
        for (Receivable row : receivableMapper.selectList(scoped(new QueryWrapper<Receivable>(),
                scope, "dept_id", "created_by"))) {
            total = total.add(nvl(row.getAmount()).subtract(nvl(row.getReceivedAmount())));
        }
        return total;
    }

    private BigDecimal payableBalance(Scope scope) {
        BigDecimal total = BigDecimal.ZERO;
        for (Payable row : payableMapper.selectList(scoped(new QueryWrapper<Payable>(),
                scope, "dept_id", "created_by"))) {
            total = total.add(nvl(row.getAmount()).subtract(nvl(row.getPaidAmount())));
        }
        return total;
    }

    private <T> long count(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper,
                           Scope scope, String deptColumn, String selfColumn,
                           QueryWrapper<T> wrapper) {
        return mapper.selectCount(scoped(wrapper, scope, deptColumn, selfColumn));
    }

    private <T> QueryWrapper<T> scoped(QueryWrapper<T> wrapper, Scope scope,
                                       String deptColumn, String selfColumn) {
        if (scope.deptIds != null && !scope.deptIds.isEmpty()) {
            wrapper.in(deptColumn, scope.deptIds);
        }
        if (scope.self && scope.selfValue != null) {
            wrapper.eq(selfColumn, scope.selfValue);
        }
        return wrapper;
    }

    private Scope resolveScope() {
        LoginUser user = LoginUserContext.getOrThrow();
        int dataScope = user.getDataScope() == null ? 1 : user.getDataScope();
        Scope scope = new Scope();
        scope.selfValue = user.getUserId();
        if (user.getDataScope() != null && user.getDataScope() == 4) {
            scope.self = true;
            scope.selfValue = user.getEmployeeId() != null ? user.getEmployeeId() : user.getUserId();
        } else if (dataScope == 2 && user.getDeptId() != null) {
            scope.deptIds = Set.of(user.getDeptId());
        } else if (dataScope == 3 && user.getDeptId() != null) {
            scope.deptIds = descendantDepts(user.getDeptId());
        } else if (dataScope == 5) {
            scope.deptIds = user.getCustomDeptIds() == null
                    ? Collections.emptySet() : user.getCustomDeptIds();
        }
        return scope;
    }

    private Set<Long> descendantDepts(Long rootId) {
        List<SysDept> all = deptService.list();
        Map<Long, List<SysDept>> children = all.stream()
                .filter(dept -> dept.getParentId() != null)
                .collect(Collectors.groupingBy(SysDept::getParentId));
        Set<Long> result = new HashSet<>();
        java.util.Deque<Long> queue = new java.util.ArrayDeque<>();
        queue.add(rootId);
        while (!queue.isEmpty()) {
            Long current = queue.poll();
            if (!result.add(current)) {
                continue;
            }
            for (SysDept child : children.getOrDefault(current, Collections.emptyList())) {
                queue.add(child.getId());
            }
        }
        return result;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static class Scope {
        private Set<Long> deptIds;
        private boolean self;
        private Long selfValue;
    }
}
