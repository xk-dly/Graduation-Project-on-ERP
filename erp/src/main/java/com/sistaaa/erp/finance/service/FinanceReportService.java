package com.sistaaa.erp.finance.service;

import com.sistaaa.erp.finance.vo.FinanceCategoryVO;
import com.sistaaa.erp.finance.vo.FinanceMonthlyVO;
import com.sistaaa.erp.finance.vo.FinanceOverviewVO;

import java.time.LocalDate;
import java.util.List;

public interface FinanceReportService {

    FinanceOverviewVO overview(LocalDate startDate, LocalDate endDate);

    List<FinanceMonthlyVO> monthly(LocalDate startDate, LocalDate endDate);

    List<FinanceCategoryVO> categories(LocalDate startDate, LocalDate endDate);
}
