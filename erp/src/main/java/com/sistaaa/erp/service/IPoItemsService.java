package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.PoItems;
import com.sistaaa.erp.entity.PoItems;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 采购订单明细表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IPoItemsService extends IService<PoItems> {

    List<PoItems> findAll();

    boolean addPoItems(PoItems PoItems);

    boolean updatePoItems(PoItems PoItems);

    boolean deletePoItems(Integer id);
}
