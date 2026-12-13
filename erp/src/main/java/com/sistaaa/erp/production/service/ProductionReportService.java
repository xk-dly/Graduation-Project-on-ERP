package com.sistaaa.erp.production.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.dto.ReportDTO;
import com.sistaaa.erp.production.entity.ProductionReport;
import com.sistaaa.erp.production.vo.ProductionReportVO;

public interface ProductionReportService extends IService<ProductionReport> {

    PageResult<ProductionReportVO> pageReports(ProductionQueryDTO query);

    ProductionReportVO getReport(Long id);

    ProductionReportVO createReport(ReportDTO dto);

    ProductionReportVO updateReport(Long id, ReportDTO dto);

    void deleteReport(Long id);
}
