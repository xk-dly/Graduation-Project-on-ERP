package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.ProductionReports;
import com.sistaaa.erp.entity.ProductionReports;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 每日生产报表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IProductionReportsService extends IService<ProductionReports> {

    List<ProductionReports> findAll();

    boolean addProductionReports(ProductionReports ProductionReports);

    boolean updateProductionReports(ProductionReports ProductionReports);

    boolean deleteProductionReports(Integer id);
}
