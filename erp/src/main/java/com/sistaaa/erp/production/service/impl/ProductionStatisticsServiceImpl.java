package com.sistaaa.erp.production.service.impl;

import com.sistaaa.erp.production.mapper.ProductionStatisticsMapper;
import com.sistaaa.erp.production.service.ProductionStatisticsService;
import com.sistaaa.erp.production.vo.EmployeeOutputVO;
import com.sistaaa.erp.production.vo.EquipmentOutputVO;
import com.sistaaa.erp.production.vo.ProductionDailyVO;
import com.sistaaa.erp.production.vo.ProductionOverviewVO;
import com.sistaaa.erp.production.vo.WorkOrderProgressVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ProductionStatisticsServiceImpl implements ProductionStatisticsService {

    private final ProductionStatisticsMapper statisticsMapper;

    public ProductionStatisticsServiceImpl(ProductionStatisticsMapper statisticsMapper) {
        this.statisticsMapper = statisticsMapper;
    }

    @Override
    public ProductionOverviewVO overview() {
        Map<String, Object> totals = statisticsMapper.totals();
        ProductionOverviewVO vo = new ProductionOverviewVO();
        vo.setTotalOrders(toLong(totals.get("totalOrders")));
        vo.setTotalPlanned(toDecimal(totals.get("totalPlanned")));
        BigDecimal completed = statisticsMapper.completedTotal();
        vo.setTotalCompleted(completed == null ? BigDecimal.ZERO : completed);
        for (Map<String, Object> row : statisticsMapper.statusSummary()) {
            int status = (int) toLong(row.get("status"));
            long count = toLong(row.get("cnt"));
            switch (status) {
                case 0 -> vo.setDraft(count);
                case 1 -> vo.setReleased(count);
                case 2 -> vo.setProducing(count);
                case 3 -> vo.setCompleted(count);
                case 4 -> vo.setCancelled(count);
                default -> {
                }
            }
        }
        return vo;
    }

    @Override
    public List<WorkOrderProgressVO> progress() {
        return statisticsMapper.progress();
    }

    @Override
    public List<EquipmentOutputVO> equipmentOutput(LocalDate startDate, LocalDate endDate) {
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        LocalDate start = startDate == null ? end.minusDays(29) : startDate;
        return statisticsMapper.equipmentOutput(start, end);
    }

    @Override
    public List<EmployeeOutputVO> employeeOutput(LocalDate startDate, LocalDate endDate) {
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        LocalDate start = startDate == null ? end.minusDays(29) : startDate;
        return statisticsMapper.employeeOutput(start, end);
    }

    @Override
    public List<ProductionDailyVO> daily(LocalDate startDate, LocalDate endDate) {
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        LocalDate start = startDate == null ? end.minusDays(29) : startDate;
        return statisticsMapper.daily(start, end);
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        return new BigDecimal(value.toString()).longValue();
    }

    private BigDecimal toDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(value.toString());
    }
}
