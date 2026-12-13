package com.sistaaa.erp.production.service;

import com.sistaaa.erp.production.vo.EmployeeOutputVO;
import com.sistaaa.erp.production.vo.EquipmentOutputVO;
import com.sistaaa.erp.production.vo.ProductionDailyVO;
import com.sistaaa.erp.production.vo.ProductionOverviewVO;
import com.sistaaa.erp.production.vo.WorkOrderProgressVO;

import java.time.LocalDate;
import java.util.List;

public interface ProductionStatisticsService {

    ProductionOverviewVO overview();

    List<WorkOrderProgressVO> progress();

    List<ProductionDailyVO> daily(LocalDate startDate, LocalDate endDate);

    List<EquipmentOutputVO> equipmentOutput(LocalDate startDate, LocalDate endDate);

    List<EmployeeOutputVO> employeeOutput(LocalDate startDate, LocalDate endDate);
}
