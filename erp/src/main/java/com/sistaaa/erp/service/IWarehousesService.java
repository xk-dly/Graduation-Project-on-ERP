package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Warehouses;
import com.sistaaa.erp.entity.Warehouses;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 仓库表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IWarehousesService extends IService<Warehouses> {

    List<Warehouses> findAll();

    boolean addWarehouses(Warehouses warehouses);

    boolean updateWarehouses(Warehouses warehouses);

    boolean deleteWarehouses(Integer id);
}
