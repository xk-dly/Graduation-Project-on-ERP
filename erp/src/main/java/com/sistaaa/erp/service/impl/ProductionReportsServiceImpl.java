package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.ProductionReports;
import com.sistaaa.erp.mapper.ProductionReportsMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IProductionReportsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 每日生产报表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class ProductionReportsServiceImpl extends ServiceImpl<ProductionReportsMapper, ProductionReports> implements IProductionReportsService {

    @Override
    public List<ProductionReports> findAll() {
        return list();
    }

    @Override
    public boolean addProductionReports(ProductionReports productionReports) {
        return save(productionReports);
    }

    @Override
    public boolean updateProductionReports(ProductionReports productionReports) {
        if (productionReports.getReportId() == null) {
            throw new ServiceException("报表ID不能为空");
        }
        return updateById(productionReports);
    }

    @Override
    public boolean deleteProductionReports(Integer id) {
        return removeById(id);
    }
}
