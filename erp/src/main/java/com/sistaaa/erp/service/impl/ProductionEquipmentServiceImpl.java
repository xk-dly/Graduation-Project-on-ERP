package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.ProductionEquipment;
import com.sistaaa.erp.mapper.ProductionEquipmentMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IProductionEquipmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 生产工具设备表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class ProductionEquipmentServiceImpl extends ServiceImpl<ProductionEquipmentMapper, ProductionEquipment> implements IProductionEquipmentService {

    @Autowired
    private ProductionEquipmentMapper peMapper;

    @Override
    public List<ProductionEquipment> findAll() {
        return list();
    }

    @Override
    public boolean addProductionEquipment(ProductionEquipment productionEquipment) {
        return save(productionEquipment);
    }

    @Override
    public boolean updateProductionEquipment(ProductionEquipment productionEquipment) {
        if (productionEquipment.getEquipmentId() == null) {
            throw new ServiceException("设备ID不能为空");
        }
        return updateById(productionEquipment);
    }

    @Override
    public boolean deleteProductionEquipment(Integer id) {
        return removeById(id);
    }
}
