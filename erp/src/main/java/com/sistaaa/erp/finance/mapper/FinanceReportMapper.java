package com.sistaaa.erp.finance.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface FinanceReportMapper {

    @Select("SELECT DATE_FORMAT(transaction_date, '%Y-%m') AS period, "
            + "SUM(CASE WHEN transaction_type = 1 THEN amount ELSE 0 END) AS income, "
            + "SUM(CASE WHEN transaction_type = 2 THEN amount ELSE 0 END) AS expense "
            + "FROM financial_transactions WHERE transaction_date BETWEEN #{start} AND #{end} "
            + "GROUP BY DATE_FORMAT(transaction_date, '%Y-%m') ORDER BY period")
    List<Map<String, Object>> monthly(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Select("SELECT category, "
            + "SUM(CASE WHEN transaction_type = 1 THEN amount ELSE 0 END) AS income, "
            + "SUM(CASE WHEN transaction_type = 2 THEN amount ELSE 0 END) AS expense "
            + "FROM financial_transactions WHERE transaction_date BETWEEN #{start} AND #{end} "
            + "GROUP BY category ORDER BY category")
    List<Map<String, Object>> categories(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Select("SELECT COALESCE(SUM(amount), 0) AS total, COALESCE(SUM(received_amount), 0) AS received FROM receivables")
    Map<String, Object> receivableTotals();

    @Select("SELECT COALESCE(SUM(amount), 0) AS total, COALESCE(SUM(paid_amount), 0) AS paid FROM payables")
    Map<String, Object> payableTotals();

    @Select("SELECT "
            + "COALESCE(SUM(CASE WHEN transaction_type = 1 THEN amount ELSE 0 END), 0) AS income, "
            + "COALESCE(SUM(CASE WHEN transaction_type = 2 THEN amount ELSE 0 END), 0) AS expense "
            + "FROM financial_transactions WHERE transaction_date BETWEEN #{start} AND #{end}")
    Map<String, Object> totals(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
