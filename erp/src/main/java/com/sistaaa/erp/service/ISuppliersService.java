package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Suppliers;
import com.sistaaa.erp.entity.Suppliers;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 供应商表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface ISuppliersService extends IService<Suppliers> {

    List<Suppliers> findAll();

    boolean addSuppliers(Suppliers suppliers);

    boolean updateSuppliers(Suppliers suppliers);

    boolean deleteSuppliers(Integer id);
}
