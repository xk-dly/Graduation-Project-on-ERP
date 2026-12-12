package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.SoItems;
import com.sistaaa.erp.entity.SoItems;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 销售订单明细表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface ISoItemsService extends IService<SoItems> {

    List<SoItems> findAll();

    List<SoItems> findByOrderId(Integer OrderId);

    boolean addSoItems(SoItems soItems);

    boolean updateSoItems(SoItems soItems);

    List<Integer> getIdByOrderId(Integer id);

    boolean deleteSoItems(Integer id);
}
