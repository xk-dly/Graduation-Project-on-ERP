package com.sistaaa.erp.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.entity.ManufacturingOverhead;
import com.sistaaa.erp.finance.entity.WorkOrderCost;
import com.sistaaa.erp.finance.mapper.ManufacturingOverheadMapper;
import com.sistaaa.erp.finance.mapper.WorkOrderCostMapper;
import com.sistaaa.erp.finance.service.FinanceSupport;
import com.sistaaa.erp.finance.service.WorkOrderCostService;
import com.sistaaa.erp.finance.vo.WorkOrderCostVO;
import com.sistaaa.erp.masterdata.entity.Item;
import com.sistaaa.erp.production.entity.ProductionReport;
import com.sistaaa.erp.production.entity.WorkOrder;
import com.sistaaa.erp.production.entity.WorkOrderCompletion;
import com.sistaaa.erp.production.entity.WorkOrderMaterial;
import com.sistaaa.erp.production.mapper.ProductionReportMapper;
import com.sistaaa.erp.production.mapper.WorkOrderCompletionMapper;
import com.sistaaa.erp.production.mapper.WorkOrderMapper;
import com.sistaaa.erp.production.mapper.WorkOrderMaterialMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WorkOrderCostServiceImpl extends ServiceImpl<WorkOrderCostMapper, WorkOrderCost>
        implements WorkOrderCostService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderMaterialMapper materialMapper;
    private final ProductionReportMapper reportMapper;
    private final WorkOrderCompletionMapper completionMapper;
    private final ManufacturingOverheadMapper overheadMapper;
    private final FinanceSupport support;

    public WorkOrderCostServiceImpl(WorkOrderMapper workOrderMapper,
                                    WorkOrderMaterialMapper materialMapper,
                                    ProductionReportMapper reportMapper,
                                    WorkOrderCompletionMapper completionMapper,
                                    ManufacturingOverheadMapper overheadMapper,
                                    FinanceSupport support) {
        this.workOrderMapper = workOrderMapper;
        this.materialMapper = materialMapper;
        this.reportMapper = reportMapper;
        this.completionMapper = completionMapper;
        this.overheadMapper = overheadMapper;
        this.support = support;
    }

    @Override
    public PageResult<WorkOrderCostVO> pageCosts(FinanceQueryDTO query) {
        QueryWrapper<WorkOrderCost> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            List<Long> ids = workOrderMapper.selectList(new QueryWrapper<WorkOrder>()
                            .like("order_no", query.getKeyword().trim()))
                    .stream().map(WorkOrder::getId).toList();
            if (ids.isEmpty()) {
                return new PageResult<>(List.of(), 0, query.getPage(), query.getPageSize());
            }
            wrapper.in("work_order_id", ids);
        }
        wrapper.orderByDesc("id");
        Page<WorkOrderCost> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<WorkOrderCost> rows = result.getRecords();
        Map<Long, WorkOrder> orders = loadOrders(rows.stream()
                .map(WorkOrderCost::getWorkOrderId).collect(Collectors.toSet()));
        Map<Long, Item> items = support.items(orders.values().stream()
                .map(WorkOrder::getProductId).toList());
        List<WorkOrderCostVO> list = rows.stream()
                .map(row -> toVO(row, orders, items))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public WorkOrderCostVO generate(Long workOrderId) {
        WorkOrder order = workOrderMapper.selectById(workOrderId);
        if (order == null) {
            throw new ServiceException("生产工单不存在");
        }
        WorkOrderCost cost = calculate(order);
        return toVO(cost, Map.of(order.getId(), order),
                support.items(List.of(order.getProductId())));
    }

    @Override
    @Transactional
    public int generateAll() {
        List<WorkOrder> orders = workOrderMapper.selectList(new QueryWrapper<WorkOrder>()
                .in("status", 1, 2, 3));
        Set<String> periods = orders.stream()
                .map(order -> YearMonth.from(calcDate(order)).toString())
                .collect(Collectors.toSet());
        int count = 0;
        for (WorkOrder order : orders) {
            calculate(order);
            count++;
        }
        if (!periods.isEmpty()) {
            overheadMapper.update(null, new UpdateWrapper<ManufacturingOverhead>()
                    .in("period", periods).set("allocation_status", 1));
        }
        return count;
    }

    private WorkOrderCost calculate(WorkOrder order) {
        LocalDate calcDate = calcDate(order);
        String period = YearMonth.from(calcDate).toString();

        BigDecimal materialCost = materialMapper.selectList(new QueryWrapper<WorkOrderMaterial>()
                        .eq("work_order_id", order.getId()))
                .stream()
                .map(row -> {
                    BigDecimal quantity = nvl(row.getConsumedQuantity()).compareTo(BigDecimal.ZERO) > 0
                            ? nvl(row.getConsumedQuantity()) : nvl(row.getIssuedQuantity());
                    return quantity.multiply(nvl(row.getUnitCost()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        List<ProductionReport> reports = reportMapper.selectList(new QueryWrapper<ProductionReport>()
                .eq("work_order_id", order.getId()));
        BigDecimal laborCost = reports.stream()
                .map(row -> nvl(row.getLaborCost()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal orderHours = reports.stream()
                .map(row -> nvl(row.getWorkHours()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pool = overheadMapper.selectList(new QueryWrapper<ManufacturingOverhead>()
                        .eq("period", period))
                .stream().map(row -> nvl(row.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalHours = reportMapper.selectList(new QueryWrapper<ProductionReport>()
                        .ge("report_date", YearMonth.from(calcDate).atDay(1))
                        .le("report_date", YearMonth.from(calcDate).atEndOfMonth()))
                .stream().map(row -> nvl(row.getWorkHours()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal overheadCost = BigDecimal.ZERO;
        if (totalHours.compareTo(BigDecimal.ZERO) > 0) {
            overheadCost = pool.multiply(orderHours)
                    .divide(totalHours, 2, RoundingMode.HALF_UP);
        }

        BigDecimal completed = completionMapper.selectList(new QueryWrapper<WorkOrderCompletion>()
                        .eq("work_order_id", order.getId()))
                .stream().map(row -> nvl(row.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal total = materialCost.add(laborCost).add(overheadCost);
        BigDecimal unitCost = completed.compareTo(BigDecimal.ZERO) > 0
                ? total.divide(completed, 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        WorkOrderCost cost = getOne(new QueryWrapper<WorkOrderCost>()
                .eq("work_order_id", order.getId()).last("LIMIT 1"));
        if (cost == null) {
            cost = new WorkOrderCost();
            cost.setRecordId(RecordIdGenerator.generate("work_order_costs",
                    order.getOrderNo()));
            cost.setWorkOrderId(order.getId());
        }
        cost.setMaterialCost(materialCost);
        cost.setLaborCost(laborCost);
        cost.setOverheadCost(overheadCost);
        cost.setTotalCost(total);
        cost.setUnitCost(unitCost);
        cost.setCompletedQuantity(completed);
        cost.setCalcDate(calcDate);
        cost.setRemark("自动核算");
        saveOrUpdate(cost);
        return cost;
    }

    private LocalDate calcDate(WorkOrder order) {
        if (order.getActualEndDate() != null) {
            return order.getActualEndDate();
        }
        if (order.getActualStartDate() != null) {
            return order.getActualStartDate();
        }
        return LocalDate.now();
    }

    private Map<Long, WorkOrder> loadOrders(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return workOrderMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(WorkOrder::getId, row -> row));
    }

    private WorkOrderCostVO toVO(WorkOrderCost row, Map<Long, WorkOrder> orders, Map<Long, Item> items) {
        WorkOrderCostVO vo = new WorkOrderCostVO();
        vo.setId(row.getId());
        vo.setWorkOrderId(row.getWorkOrderId());
        WorkOrder order = orders.get(row.getWorkOrderId());
        if (order != null) {
            vo.setOrderNo(order.getOrderNo());
            Item product = items.get(order.getProductId());
            vo.setProductName(product == null ? null : product.getItemName());
        }
        vo.setMaterialCost(row.getMaterialCost());
        vo.setLaborCost(row.getLaborCost());
        vo.setOverheadCost(row.getOverheadCost());
        vo.setTotalCost(row.getTotalCost());
        vo.setUnitCost(row.getUnitCost());
        vo.setCompletedQuantity(row.getCompletedQuantity());
        vo.setCalcDate(row.getCalcDate());
        vo.setRemark(row.getRemark());
        return vo;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
