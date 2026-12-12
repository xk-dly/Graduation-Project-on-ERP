package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.OrderCosts;
import com.sistaaa.erp.entity.OrderCosts;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 订单成本核算表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IOrderCostsService extends IService<OrderCosts> {

    List<OrderCosts> findAll();

    boolean addOrderCosts(OrderCosts OrderCosts);

    boolean updateOrderCosts(OrderCosts OrderCosts);

    boolean deleteOrderCosts(Integer id);
}
