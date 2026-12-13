package com.sistaaa.erp.production.mapper;

import com.sistaaa.erp.production.vo.EmployeeOutputVO;
import com.sistaaa.erp.production.vo.EquipmentOutputVO;
import com.sistaaa.erp.production.vo.ProductionDailyVO;
import com.sistaaa.erp.production.vo.WorkOrderProgressVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface ProductionStatisticsMapper {

    @Select("SELECT COUNT(*) AS totalOrders, COALESCE(SUM(quantity),0) AS totalPlanned FROM work_orders")
    Map<String, Object> totals();

    @Select("SELECT status AS status, COUNT(*) AS cnt, COALESCE(SUM(quantity),0) AS qty "
            + "FROM work_orders GROUP BY status")
    List<Map<String, Object>> statusSummary();

    @Select("SELECT COALESCE(SUM(quantity),0) AS totalCompleted FROM work_order_completions")
    BigDecimal completedTotal();

    @Select("SELECT work_order_id, order_no, product_id, product_name, planned_quantity, "
            + "completed_quantity, progress_pct, good_quantity, bad_quantity, work_hours, status "
            + "FROM v_work_order_progress ORDER BY work_order_id")
    List<WorkOrderProgressVO> progress();

    @Select("SELECT report_date, good_quantity, bad_quantity, work_hours, labor_cost "
            + "FROM v_production_daily WHERE report_date BETWEEN #{start} AND #{end} "
            + "ORDER BY report_date")
    List<ProductionDailyVO> daily(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Select("SELECT e.equipment_name AS name, COALESCE(SUM(r.good_quantity), 0) AS quantity, "
            + "COALESCE(SUM(r.work_hours), 0) AS hours "
            + "FROM production_reports r LEFT JOIN production_equipment e ON r.equipment_id = e.id "
            + "WHERE r.report_date BETWEEN #{start} AND #{end} "
            + "GROUP BY e.equipment_name ORDER BY quantity DESC LIMIT 5")
    List<EquipmentOutputVO> equipmentOutput(@Param("start") LocalDate start,
                                            @Param("end") LocalDate end);

    @Select("SELECT emp.name AS name, COALESCE(SUM(r.work_hours), 0) AS hours, "
            + "COALESCE(SUM(r.good_quantity), 0) AS quantity "
            + "FROM production_reports r LEFT JOIN employees emp ON r.employee_id = emp.id "
            + "WHERE r.report_date BETWEEN #{start} AND #{end} "
            + "GROUP BY emp.name ORDER BY hours DESC LIMIT 5")
    List<EmployeeOutputVO> employeeOutput(@Param("start") LocalDate start,
                                          @Param("end") LocalDate end);
}
