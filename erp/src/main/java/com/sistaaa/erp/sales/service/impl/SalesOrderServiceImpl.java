package com.sistaaa.erp.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.finance.dto.ReceivableDTO;
import com.sistaaa.erp.finance.entity.Receivable;
import com.sistaaa.erp.finance.service.ReceivableService;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.service.EmployeeService;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.masterdata.service.ItemService;
import com.sistaaa.erp.sales.dto.SalesOrderDTO;
import com.sistaaa.erp.sales.dto.SalesQueryDTO;
import com.sistaaa.erp.sales.dto.ShipDTO;
import com.sistaaa.erp.sales.dto.ShipItemDTO;
import com.sistaaa.erp.sales.dto.EstimateItemDTO;
import com.sistaaa.erp.sales.dto.SalesEstimateDTO;
import com.sistaaa.erp.sales.dto.SoItemDTO;
import com.sistaaa.erp.sales.entity.Customer;
import com.sistaaa.erp.sales.entity.SalesOrder;
import com.sistaaa.erp.sales.entity.SoItem;
import com.sistaaa.erp.sales.mapper.CustomerMapper;
import com.sistaaa.erp.sales.mapper.SalesOrderMapper;
import com.sistaaa.erp.sales.mapper.SoItemMapper;
import com.sistaaa.erp.sales.service.SalesEstimateService;
import com.sistaaa.erp.sales.service.SalesOrderService;
import com.sistaaa.erp.sales.vo.SalesEstimateVO;
import com.sistaaa.erp.sales.vo.SalesOrderVO;
import com.sistaaa.erp.sales.vo.SalesProfitTrendVO;
import com.sistaaa.erp.sales.vo.SoItemVO;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.service.SysDeptService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SalesOrderServiceImpl extends ServiceImpl<SalesOrderMapper, SalesOrder>
        implements SalesOrderService {

    private static final String[] STATUS_TEXT = {"待确认", "已确认", "部分发货", "已完成", "已取消"};

    private final SoItemMapper itemMapper;
    private final CustomerMapper customerMapper;
    private final ItemService itemService;
    private final EmployeeService employeeService;
    private final SysDeptService deptService;
    private final CodingRuleService codingRuleService;
    private final ReceivableService receivableService;
    private final SalesEstimateService estimateService;

    public SalesOrderServiceImpl(SoItemMapper itemMapper,
                                 CustomerMapper customerMapper,
                                 ItemService itemService,
                                 EmployeeService employeeService,
                                 SysDeptService deptService,
                                 CodingRuleService codingRuleService,
                                 ReceivableService receivableService,
                                 SalesEstimateService estimateService) {
        this.itemMapper = itemMapper;
        this.customerMapper = customerMapper;
        this.itemService = itemService;
        this.employeeService = employeeService;
        this.deptService = deptService;
        this.codingRuleService = codingRuleService;
        this.receivableService = receivableService;
        this.estimateService = estimateService;
    }

    @Override
    public PageResult<SalesOrderVO> pageOrders(SalesQueryDTO query) {
        QueryWrapper<SalesOrder> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like("order_no", query.getKeyword().trim());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getCustomerId() != null) {
            wrapper.eq("customer_id", query.getCustomerId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge("order_date", query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le("order_date", query.getEndDate());
        }
        wrapper.orderByDesc("id");
        Page<SalesOrder> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<SalesOrder> rows = result.getRecords();

        Map<Long, Customer> customers = loadCustomers(rows.stream()
                .map(SalesOrder::getCustomerId).collect(Collectors.toSet()));
        Map<Long, List<SoItem>> items = loadItems(rows.stream()
                .map(SalesOrder::getId).collect(Collectors.toSet()));
        Map<Long, Item> itemMap = loadItemsMaster(items.values().stream()
                .flatMap(Collection::stream).map(SoItem::getItemId).collect(Collectors.toSet()));
        Map<Long, Employee> employees = loadEmployees(rows.stream()
                .map(SalesOrder::getOperatorId).collect(Collectors.toSet()));
        Map<Long, SysDept> depts = loadDepts(rows.stream()
                .map(SalesOrder::getDeptId).collect(Collectors.toSet()));

        List<SalesOrderVO> list = rows.stream()
                .map(row -> toVO(row, items.getOrDefault(row.getId(), List.of()),
                        customers, itemMap, employees, depts))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public SalesOrderVO getOrder(Long id) {
        SalesOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("销售订单不存在");
        }
        List<SoItem> items = itemMapper.selectList(new QueryWrapper<SoItem>()
                .eq("order_id", id).orderByAsc("id"));
        Map<Long, Item> itemMap = loadItemsMaster(items.stream()
                .map(SoItem::getItemId).collect(Collectors.toSet()));
        return toVO(order, items,
                loadCustomers(Set.of(order.getCustomerId())), itemMap,
                loadEmployees(Set.of(order.getOperatorId() == null ? 0L : order.getOperatorId())),
                loadDepts(Set.of(order.getDeptId() == null ? 0L : order.getDeptId())));
    }

    @Override
    @Transactional
    public SalesOrderVO createOrder(SalesOrderDTO dto) {
        Customer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new ServiceException("客户不存在");
        }
        if (customer.getStatus() != null && customer.getStatus() != 1) {
            throw new ServiceException("客户已停用");
        }
        SalesOrder order = new SalesOrder();
        String no = dto.getOrderNo();
        if (!StringUtils.hasText(no)) {
            no = codingRuleService.generateCode("sales_orders");
        }
        if (count(new QueryWrapper<SalesOrder>().eq("order_no", no)) > 0) {
            throw new ServiceException("销售订单号已存在");
        }
        order.setRecordId(RecordIdGenerator.generate("sales_orders", no));
        order.setOrderNo(no);
        apply(order, dto);
        order.setStatus(0);
        save(order);
        BigDecimal total = saveItems(order.getId(), dto);
        order.setTotalAmount(total);
        updateById(order);
        return getOrder(order.getId());
    }

    @Override
    @Transactional
    public SalesOrderVO updateOrder(Long id, SalesOrderDTO dto) {
        SalesOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("销售订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new ServiceException("只有待确认的销售订单可以修改");
        }
        if (customerMapper.selectById(dto.getCustomerId()) == null) {
            throw new ServiceException("客户不存在");
        }
        if (StringUtils.hasText(dto.getOrderNo()) && !dto.getOrderNo().equals(order.getOrderNo())
                && count(new QueryWrapper<SalesOrder>().eq("order_no", dto.getOrderNo())) > 0) {
            throw new ServiceException("销售订单号已存在");
        }
        if (StringUtils.hasText(dto.getOrderNo())) {
            order.setOrderNo(dto.getOrderNo());
        }
        apply(order, dto);
        updateById(order);
        itemMapper.delete(new QueryWrapper<SoItem>().eq("order_id", id));
        BigDecimal total = saveItems(id, dto);
        order.setTotalAmount(total);
        updateById(order);
        return getOrder(id);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        SalesOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("销售订单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 4) {
            throw new ServiceException("只有待确认或已取消的销售订单可以删除");
        }
        itemMapper.delete(new QueryWrapper<SoItem>().eq("order_id", id));
        removeById(id);
    }

    @Override
    @Transactional
    public SalesOrderVO confirmOrder(Long id, Boolean generateReceivable) {
        SalesOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("销售订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new ServiceException("只有待确认的销售订单可以确认");
        }
        order.setStatus(1);
        updateById(order);
        if (Boolean.TRUE.equals(generateReceivable)
                && order.getTotalAmount() != null
                && order.getTotalAmount().compareTo(BigDecimal.ZERO) > 0
                && receivableService.count(new QueryWrapper<Receivable>()
                .eq("sales_order_id", id)) == 0) {
            ReceivableDTO receivable = new ReceivableDTO();
            receivable.setSalesOrderId(id);
            receivable.setCustomerId(order.getCustomerId());
            receivable.setAmount(order.getTotalAmount());
            LocalDate base = order.getOrderDate() == null ? LocalDate.now() : order.getOrderDate();
            receivable.setDueDate(base.plusDays(30));
            receivable.setDeptId(order.getDeptId());
            receivable.setRemark("由销售订单 " + order.getOrderNo() + " 确认时生成");
            receivableService.createReceivable(receivable);
        }
        return getOrder(id);
    }

    @Override
    @Transactional
    public SalesOrderVO cancelOrder(Long id) {
        SalesOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("销售订单不存在");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new ServiceException("只有待确认或已确认的销售订单可以取消");
        }
        order.setStatus(4);
        updateById(order);
        return getOrder(id);
    }

    @Override
    @Transactional
    public SalesOrderVO shipOrder(Long id, ShipDTO dto) {
        SalesOrder order = getById(id);
        if (order == null) {
            throw new ServiceException("销售订单不存在");
        }
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new ServiceException("只有已确认或部分发货的销售订单可以发货");
        }
        List<SoItem> items = itemMapper.selectList(new QueryWrapper<SoItem>()
                .eq("order_id", id).orderByAsc("id"));
        List<ShipItemDTO> shipItems = dto == null ? null : dto.getItems();
        if (shipItems == null || shipItems.isEmpty()) {
            shipItems = new ArrayList<>();
            for (SoItem item : items) {
                BigDecimal remaining = nvl(item.getQuantity()).subtract(nvl(item.getShippedQuantity()));
                if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                    ShipItemDTO ship = new ShipItemDTO();
                    ship.setItemId(item.getItemId());
                    ship.setQuantity(remaining);
                    shipItems.add(ship);
                }
            }
        }
        if (shipItems.isEmpty()) {
            throw new ServiceException("订单明细已全部发货");
        }
        for (ShipItemDTO ship : shipItems) {
            SoItem target = null;
            for (SoItem item : items) {
                if (item.getItemId().equals(ship.getItemId())) {
                    target = item;
                    break;
                }
            }
            if (target == null) {
                throw new ServiceException("发货物料不在订单中");
            }
            BigDecimal shipped = nvl(target.getShippedQuantity());
            BigDecimal remaining = nvl(target.getQuantity()).subtract(shipped);
            if (ship.getQuantity().compareTo(remaining) > 0) {
                throw new ServiceException("发货数量超过剩余数量："
                        + remaining.stripTrailingZeros().toPlainString());
            }
            target.setShippedQuantity(shipped.add(ship.getQuantity()));
            itemMapper.updateById(target);
        }
        List<SoItem> refreshed = itemMapper.selectList(new QueryWrapper<SoItem>().eq("order_id", id));
        boolean allShipped = refreshed.stream().allMatch(item ->
                nvl(item.getShippedQuantity()).compareTo(nvl(item.getQuantity())) >= 0);
        order.setStatus(allShipped ? 3 : 2);
        updateById(order);
        return getOrder(id);
    }

    @Override
    public List<SalesProfitTrendVO> profitTrend(Integer months) {
        int count = months == null || months <= 0 ? 6 : Math.min(months, 12);
        YearMonth current = YearMonth.now();
        YearMonth start = current.minusMonths(count - 1);
        List<SalesOrder> orders = list(new QueryWrapper<SalesOrder>()
                .ne("status", 4)
                .ge("order_date", start.atDay(1))
                .le("order_date", current.atEndOfMonth()));
        Map<Long, List<SoItem>> orderItems = orders.isEmpty() ? Collections.emptyMap()
                : itemMapper.selectList(new QueryWrapper<SoItem>()
                        .in("order_id", orders.stream().map(SalesOrder::getId).toList()))
                .stream().collect(Collectors.groupingBy(SoItem::getOrderId));
        Map<String, BigDecimal[]> totals = new HashMap<>();
        Map<String, Long> orderCounts = new HashMap<>();
        for (SalesOrder order : orders) {
            String period = YearMonth.from(order.getOrderDate()).toString();
            BigDecimal[] values = totals.computeIfAbsent(period,
                    key -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            orderCounts.merge(period, 1L, Long::sum);
            List<SoItem> lines = orderItems.getOrDefault(order.getId(), Collections.emptyList());
            if (lines.isEmpty()) {
                values[0] = values[0].add(nvl(order.getTotalAmount()));
                continue;
            }
            SalesEstimateDTO estimateDTO = new SalesEstimateDTO();
            List<EstimateItemDTO> estimateItems = new ArrayList<>();
            for (SoItem line : lines) {
                EstimateItemDTO estimateItem = new EstimateItemDTO();
                estimateItem.setItemId(line.getItemId());
                estimateItem.setQuantity(nvl(line.getQuantity()));
                estimateItem.setUnitPrice(nvl(line.getUnitPrice()));
                estimateItems.add(estimateItem);
            }
            estimateDTO.setItems(estimateItems);
            SalesEstimateVO estimate = estimateService.estimate(estimateDTO);
            values[0] = values[0].add(nvl(estimate.getRevenue()));
            values[1] = values[1].add(nvl(estimate.getEstimatedCost()));
        }
        List<SalesProfitTrendVO> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String period = start.plusMonths(i).toString();
            BigDecimal[] values = totals.getOrDefault(period,
                    new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            BigDecimal profit = values[0].subtract(values[1]);
            SalesProfitTrendVO vo = new SalesProfitTrendVO();
            vo.setPeriod(period);
            vo.setRevenue(values[0]);
            vo.setEstimatedCost(values[1]);
            vo.setGrossProfit(profit);
            vo.setGrossMarginRate(values[0].compareTo(BigDecimal.ZERO) > 0
                    ? profit.multiply(BigDecimal.valueOf(100))
                    .divide(values[0], 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO);
            vo.setOrderCount(orderCounts.getOrDefault(period, 0L));
            result.add(vo);
        }
        return result;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private void apply(SalesOrder order, SalesOrderDTO dto) {
        LoginUser user = LoginUserContext.getOrThrow();
        order.setCustomerId(dto.getCustomerId());
        order.setOrderDate(dto.getOrderDate() == null ? LocalDate.now() : dto.getOrderDate());
        order.setExpectedDate(dto.getExpectedDate());
        order.setDeptId(dto.getDeptId() == null ? user.getDeptId() : dto.getDeptId());
        order.setOperatorId(dto.getOperatorId() == null ? user.getEmployeeId() : dto.getOperatorId());
        order.setRemark(dto.getRemark());
    }

    private BigDecimal saveItems(Long orderId, SalesOrderDTO dto) {
        BigDecimal total = BigDecimal.ZERO;
        for (SoItemDTO dtoItem : dto.getItems()) {
            Item item = itemService.getById(dtoItem.getItemId());
            if (item == null) {
                throw new ServiceException("物料不存在: " + dtoItem.getItemId());
            }
            SoItem row = new SoItem();
            row.setRecordId(RecordIdGenerator.generate("so_items",
                    orderId + "|" + dtoItem.getItemId() + "|" + System.nanoTime()));
            row.setOrderId(orderId);
            row.setItemId(dtoItem.getItemId());
            row.setQuantity(dtoItem.getQuantity());
            row.setUnitPrice(dtoItem.getUnitPrice());
            BigDecimal amount = dtoItem.getUnitPrice().multiply(dtoItem.getQuantity())
                    .setScale(2, RoundingMode.HALF_UP);
            row.setAmount(amount);
            row.setShippedQuantity(BigDecimal.ZERO);
            row.setRemark(dtoItem.getRemark());
            itemMapper.insert(row);
            total = total.add(amount);
        }
        return total;
    }

    private Map<Long, Customer> loadCustomers(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return customerMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Customer::getId, Function.identity()));
    }

    private Map<Long, List<SoItem>> loadItems(Set<Long> orderIds) {
        if (orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemMapper.selectList(new QueryWrapper<SoItem>()
                        .in("order_id", orderIds).orderByAsc("id"))
                .stream().collect(Collectors.groupingBy(SoItem::getOrderId));
    }

    private Map<Long, Item> loadItemsMaster(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return itemService.listByIds(ids).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
    }

    private Map<Long, Employee> loadEmployees(Set<Long> ids) {
        Set<Long> set = ids.stream().filter(id -> id != null && id > 0).collect(Collectors.toSet());
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return employeeService.listByIds(set).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
    }

    private Map<Long, SysDept> loadDepts(Set<Long> ids) {
        Set<Long> set = ids.stream().filter(id -> id != null && id > 0).collect(Collectors.toSet());
        if (set.isEmpty()) {
            return Collections.emptyMap();
        }
        return deptService.listByIds(set).stream()
                .collect(Collectors.toMap(SysDept::getId, Function.identity()));
    }

    private SalesOrderVO toVO(SalesOrder row,
                              List<SoItem> items,
                              Map<Long, Customer> customers,
                              Map<Long, Item> itemMap,
                              Map<Long, Employee> employees,
                              Map<Long, SysDept> depts) {
        SalesOrderVO vo = new SalesOrderVO();
        vo.setId(row.getId());
        vo.setRecordId(row.getRecordId());
        vo.setOrderNo(row.getOrderNo());
        vo.setCustomerId(row.getCustomerId());
        Customer customer = customers.get(row.getCustomerId());
        vo.setCustomerName(customer == null ? null : customer.getCustomerName());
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
        vo.setRemark(row.getRemark());
        vo.setCreatedAt(row.getCreatedAt());
        vo.setItemCount(items.size());

        List<SoItemVO> itemVOs = new ArrayList<>();
        for (SoItem item : items) {
            SoItemVO itemVO = new SoItemVO();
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
            itemVO.setShippedQuantity(item.getShippedQuantity());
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
