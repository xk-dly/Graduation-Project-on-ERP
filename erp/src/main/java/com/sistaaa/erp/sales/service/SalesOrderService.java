package com.sistaaa.erp.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.sales.dto.SalesOrderDTO;
import com.sistaaa.erp.sales.dto.SalesQueryDTO;
import com.sistaaa.erp.sales.dto.ShipDTO;
import com.sistaaa.erp.sales.entity.SalesOrder;
import com.sistaaa.erp.sales.vo.SalesOrderVO;
import com.sistaaa.erp.sales.vo.SalesProfitTrendVO;

import java.util.List;

public interface SalesOrderService extends IService<SalesOrder> {

    PageResult<SalesOrderVO> pageOrders(SalesQueryDTO query);

    SalesOrderVO getOrder(Long id);

    SalesOrderVO createOrder(SalesOrderDTO dto);

    SalesOrderVO updateOrder(Long id, SalesOrderDTO dto);

    void deleteOrder(Long id);

    SalesOrderVO confirmOrder(Long id, Boolean generateReceivable);

    SalesOrderVO cancelOrder(Long id);

    SalesOrderVO shipOrder(Long id, ShipDTO dto);

    List<SalesProfitTrendVO> profitTrend(Integer months);
}
