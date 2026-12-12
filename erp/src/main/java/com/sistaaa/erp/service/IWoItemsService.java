package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.WoItems;
import com.sistaaa.erp.entity.WoItems;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 生产工单明细表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IWoItemsService extends IService<WoItems> {

    List<WoItems> findAll();

    boolean addWoItems(WoItems woItems);

    boolean updateWoItems(WoItems woItems);

    boolean deleteWoItems(Integer id);
}
