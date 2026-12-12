package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Suppliers;
import com.sistaaa.erp.mapper.SuppliersMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.ISuppliersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 供应商表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class SuppliersServiceImpl extends ServiceImpl<SuppliersMapper, Suppliers> implements ISuppliersService {

    @Override
    public List<Suppliers> findAll() {
        return list();
    }

    @Override
    public boolean addSuppliers(Suppliers suppliers) {
        return save(suppliers);
    }

    @Override
    public boolean updateSuppliers(Suppliers suppliers) {
        if (suppliers.getSupplierId() == null) {
            throw new ServiceException("供应商ID不能为空");
        }
        return updateById(suppliers);
    }

    @Override
    public boolean deleteSuppliers(Integer id) {
        return removeById(id);
    }
}
