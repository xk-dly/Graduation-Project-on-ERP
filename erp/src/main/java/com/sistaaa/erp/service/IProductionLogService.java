package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.ProductionLog;
import com.sistaaa.erp.entity.ProductionLog;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 员工生产记录表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IProductionLogService extends IService<ProductionLog> {

    List<ProductionLog> findAll();

    boolean addProductionLog(ProductionLog ProductionLog);

    boolean updateProductionLog(ProductionLog ProductionLog);

    boolean deleteProductionLog(Integer id);
}
