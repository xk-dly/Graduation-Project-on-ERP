package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.PurchaseOrders;
import com.sistaaa.erp.entity.PurchaseOrders;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 采购订单表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IPurchaseOrdersService extends IService<PurchaseOrders> {

    List<PurchaseOrders> findAll();

    boolean addPurchaseOrders(PurchaseOrders PurchaseOrders);

    boolean updatePurchaseOrders(PurchaseOrders PurchaseOrders);

    boolean deletePurchaseOrders(Integer id);
}
