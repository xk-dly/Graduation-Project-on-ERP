package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.ProductionEquipment;
import com.sistaaa.erp.entity.ProductionEquipment;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 生产工具设备表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IProductionEquipmentService extends IService<ProductionEquipment> {

    List<ProductionEquipment> findAll();

    boolean addProductionEquipment(ProductionEquipment ProductionEquipment);

    boolean updateProductionEquipment(ProductionEquipment ProductionEquipment);

    boolean deleteProductionEquipment(Integer id);
}
