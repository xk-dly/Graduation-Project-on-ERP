package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Customers;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 客户表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface ICustomersService extends IService<Customers> {

    List<Customers> findAll();

    boolean addCustomer(Customers customers);

    boolean updateCustomer(Customers customers);

    boolean deleteCustomer(Integer id);
}
