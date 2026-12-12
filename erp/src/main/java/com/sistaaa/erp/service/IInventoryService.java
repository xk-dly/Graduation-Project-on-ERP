package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Inventory;
import com.sistaaa.erp.entity.Inventory;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 实时库存表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IInventoryService extends IService<Inventory> {

    List<Inventory> findAll();

    boolean addInventory(Inventory Inventory);

    boolean updateInventory(Inventory Inventory);

    boolean deleteInventory(Integer id);
}
