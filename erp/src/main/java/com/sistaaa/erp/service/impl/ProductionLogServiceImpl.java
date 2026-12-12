package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.ProductionLog;
import com.sistaaa.erp.mapper.ProductionLogMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IProductionLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 员工生产记录表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class ProductionLogServiceImpl extends ServiceImpl<ProductionLogMapper, ProductionLog> implements IProductionLogService {

    @Override
    public List<ProductionLog> findAll() {
        return list();
    }

    @Override
    public boolean addProductionLog(ProductionLog productionLog) {
        return save(productionLog);
    }

    @Override
    public boolean updateProductionLog(ProductionLog productionLog) {
        if (productionLog.getLogId() == null) {
            throw new ServiceException("生产记录ID不能为空");
        }
        return updateById(productionLog);
    }

    @Override
    public boolean deleteProductionLog(Integer id) {
        return removeById(id);
    }
}
