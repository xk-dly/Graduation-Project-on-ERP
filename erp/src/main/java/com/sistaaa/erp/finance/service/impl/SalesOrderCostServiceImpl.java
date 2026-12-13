package com.sistaaa.erp.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.SalesOrderCostDTO;
import com.sistaaa.erp.finance.entity.SalesOrderCost;
import com.sistaaa.erp.finance.mapper.SalesOrderCostMapper;
import com.sistaaa.erp.finance.mapper.SalesRefMapper;
import com.sistaaa.erp.finance.service.SalesOrderCostService;
import com.sistaaa.erp.finance.vo.SalesOrderCostVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SalesOrderCostServiceImpl extends ServiceImpl<SalesOrderCostMapper, SalesOrderCost>
        implements SalesOrderCostService {

    private final SalesRefMapper salesRefMapper;

    public SalesOrderCostServiceImpl(SalesRefMapper salesRefMapper) {
        this.salesRefMapper = salesRefMapper;
    }

    @Override
    public PageResult<SalesOrderCostVO> pageCosts(FinanceQueryDTO query) {
        QueryWrapper<SalesOrderCost> wrapper = new QueryWrapper<>();
        if (query.getSalesOrderId() != null) {
            wrapper.eq("sales_order_id", query.getSalesOrderId());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            List<Long> ids = salesRefMapper.salesOrders().stream()
                    .filter(row -> String.valueOf(row.get("orderNo")).contains(query.getKeyword().trim()))
                    .map(row -> ((Number) row.get("id")).longValue())
                    .toList();
            if (ids.isEmpty()) {
                return new PageResult<>(List.of(), 0, query.getPage(), query.getPageSize());
            }
            wrapper.in("sales_order_id", ids);
        }
        wrapper.orderByDesc("id");
        Page<SalesOrderCost> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<SalesOrderCostVO> list = toVOList(result.getRecords());
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public SalesOrderCostVO createCost(SalesOrderCostDTO dto) {
        Map<String, Object> order = salesRefMapper.salesOrder(dto.getSalesOrderId());
        if (order == null) {
            throw new ServiceException("销售订单不存在");
        }
        if (count(new QueryWrapper<SalesOrderCost>()
                .eq("sales_order_id", dto.getSalesOrderId())) > 0) {
            throw new ServiceException("该销售订单已核算成本");
        }
        SalesOrderCost cost = new SalesOrderCost();
        cost.setRecordId(RecordIdGenerator.generate("sales_order_costs",
                String.valueOf(order.get("orderNo"))));
        cost.setSalesOrderId(dto.getSalesOrderId());
        apply(cost, dto, order);
        save(cost);
        return toVOList(List.of(cost)).get(0);
    }

    @Override
    @Transactional
    public SalesOrderCostVO updateCost(Long id, SalesOrderCostDTO dto) {
        SalesOrderCost cost = getById(id);
        if (cost == null) {
            throw new ServiceException("订单成本不存在");
        }
        Map<String, Object> order = salesRefMapper.salesOrder(dto.getSalesOrderId());
        if (order == null) {
            throw new ServiceException("销售订单不存在");
        }
        if (!cost.getSalesOrderId().equals(dto.getSalesOrderId())
                && count(new QueryWrapper<SalesOrderCost>()
                .eq("sales_order_id", dto.getSalesOrderId())) > 0) {
            throw new ServiceException("该销售订单已核算成本");
        }
        cost.setSalesOrderId(dto.getSalesOrderId());
        apply(cost, dto, order);
        updateById(cost);
        return toVOList(List.of(cost)).get(0);
    }

    @Override
    @Transactional
    public void deleteCost(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("订单成本不存在");
        }
        removeById(id);
    }

    private void apply(SalesOrderCost cost, SalesOrderCostDTO dto, Map<String, Object> order) {
        BigDecimal revenue = dto.getRevenueAmount() != null ? dto.getRevenueAmount()
                : new BigDecimal(String.valueOf(order.get("totalAmount")));
        BigDecimal material = nvl(dto.getMaterialCost());
        BigDecimal labor = nvl(dto.getLaborCost());
        BigDecimal overhead = nvl(dto.getOverheadCost());
        BigDecimal total = material.add(labor).add(overhead);
        cost.setRevenueAmount(revenue);
        cost.setMaterialCost(material);
        cost.setLaborCost(labor);
        cost.setOverheadCost(overhead);
        cost.setTotalCost(total);
        BigDecimal margin = revenue.compareTo(BigDecimal.ZERO) > 0
                ? revenue.subtract(total).multiply(BigDecimal.valueOf(100))
                .divide(revenue, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        cost.setGrossMarginRate(margin);
        cost.setCalcDate(dto.getCalcDate() == null ? LocalDate.now() : dto.getCalcDate());
        cost.setRemark(dto.getRemark());
    }

    private List<SalesOrderCostVO> toVOList(List<SalesOrderCost> rows) {
        Map<Long, Map<String, Object>> orders = salesRefMapper.salesOrders().stream()
                .collect(Collectors.toMap(row -> ((Number) row.get("id")).longValue(), row -> row));
        Map<Long, String> customers = salesRefMapper.customers().stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row.get("id")).longValue(),
                        row -> String.valueOf(row.get("customerName"))));
        return rows.stream().map(row -> {
            SalesOrderCostVO vo = new SalesOrderCostVO();
            vo.setId(row.getId());
            vo.setSalesOrderId(row.getSalesOrderId());
            Map<String, Object> order = orders.get(row.getSalesOrderId());
            if (order != null) {
                vo.setSalesOrderNo(String.valueOf(order.get("orderNo")));
                long customerId = ((Number) order.get("customerId")).longValue();
                vo.setCustomerName(customers.get(customerId));
            }
            vo.setRevenueAmount(row.getRevenueAmount());
            vo.setMaterialCost(row.getMaterialCost());
            vo.setLaborCost(row.getLaborCost());
            vo.setOverheadCost(row.getOverheadCost());
            vo.setTotalCost(row.getTotalCost());
            vo.setGrossProfit(nvl(row.getRevenueAmount()).subtract(nvl(row.getTotalCost())));
            vo.setGrossMarginRate(row.getGrossMarginRate());
            vo.setCalcDate(row.getCalcDate());
            vo.setRemark(row.getRemark());
            return vo;
        }).toList();
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
