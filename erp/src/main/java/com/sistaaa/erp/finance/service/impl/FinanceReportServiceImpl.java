package com.sistaaa.erp.finance.service.impl;

import com.sistaaa.erp.finance.mapper.FinanceReportMapper;
import com.sistaaa.erp.finance.service.FinanceReportService;
import com.sistaaa.erp.finance.vo.FinanceCategoryVO;
import com.sistaaa.erp.finance.vo.FinanceMonthlyVO;
import com.sistaaa.erp.finance.vo.FinanceOverviewVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class FinanceReportServiceImpl implements FinanceReportService {

    private final FinanceReportMapper reportMapper;

    public FinanceReportServiceImpl(FinanceReportMapper reportMapper) {
        this.reportMapper = reportMapper;
    }

    @Override
    public FinanceOverviewVO overview(LocalDate startDate, LocalDate endDate) {
        LocalDate[] range = normalize(startDate, endDate);
        FinanceOverviewVO vo = new FinanceOverviewVO();
        Map<String, Object> receivable = reportMapper.receivableTotals();
        Map<String, Object> payable = reportMapper.payableTotals();
        BigDecimal receivableTotal = decimal(receivable.get("total"));
        BigDecimal receivableReceived = decimal(receivable.get("received"));
        BigDecimal payableTotal = decimal(payable.get("total"));
        BigDecimal payablePaid = decimal(payable.get("paid"));
        vo.setReceivableTotal(receivableTotal);
        vo.setReceivableBalance(receivableTotal.subtract(receivableReceived));
        vo.setPayableTotal(payableTotal);
        vo.setPayableBalance(payableTotal.subtract(payablePaid));
        Map<String, Object> totals = reportMapper.totals(range[0], range[1]);
        vo.setIncome(decimal(totals.get("income")));
        vo.setExpense(decimal(totals.get("expense")));
        vo.setNet(vo.getIncome().subtract(vo.getExpense()));
        return vo;
    }

    @Override
    public List<FinanceMonthlyVO> monthly(LocalDate startDate, LocalDate endDate) {
        LocalDate[] range = normalize(startDate, endDate);
        return reportMapper.monthly(range[0], range[1]).stream().map(row -> {
            FinanceMonthlyVO vo = new FinanceMonthlyVO();
            vo.setPeriod(String.valueOf(row.get("period")));
            vo.setIncome(decimal(row.get("income")));
            vo.setExpense(decimal(row.get("expense")));
            vo.setNet(vo.getIncome().subtract(vo.getExpense()));
            return vo;
        }).toList();
    }

    @Override
    public List<FinanceCategoryVO> categories(LocalDate startDate, LocalDate endDate) {
        LocalDate[] range = normalize(startDate, endDate);
        return reportMapper.categories(range[0], range[1]).stream().map(row -> {
            FinanceCategoryVO vo = new FinanceCategoryVO();
            vo.setCategory(String.valueOf(row.get("category")));
            vo.setIncome(decimal(row.get("income")));
            vo.setExpense(decimal(row.get("expense")));
            vo.setNet(vo.getIncome().subtract(vo.getExpense()));
            return vo;
        }).toList();
    }

    private LocalDate[] normalize(LocalDate startDate, LocalDate endDate) {
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        LocalDate start = startDate == null
                ? LocalDate.of(end.getYear(), 1, 1) : startDate;
        return new LocalDate[]{start, end};
    }

    private BigDecimal decimal(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }
}
