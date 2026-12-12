package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Items;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 物料表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IItemsService extends IService<Items> {

    List<Items> findAll();

    boolean addItems(Items items);

    boolean updateItems(Items items);

    boolean deleteItems(Integer id);

}
