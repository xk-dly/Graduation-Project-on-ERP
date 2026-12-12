package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Customers;
import com.sistaaa.erp.mapper.CustomersMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.ICustomersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 客户表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class CustomersServiceImpl extends ServiceImpl<CustomersMapper, Customers> implements ICustomersService {

    @Override
    public List<Customers> findAll() {
        return list();
    }

    @Override
    public boolean addCustomer(Customers customers) {
        return save(customers);
    }

    @Override
    public boolean updateCustomer(Customers customers) {
        if (customers.getCustomerId() == null) {
            throw new ServiceException("客户ID不能为空");
        }
        return updateById(customers);
    }

    @Override
    public boolean deleteCustomer(Integer id) {
        return removeById(id);
    }

}
