package com.sistaaa.erp.service;

import com.sistaaa.erp.dto.SalesDTO;
import com.sistaaa.erp.entity.SalesOrders;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.vo.soiVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 销售订单表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface ISalesOrdersService extends IService<SalesOrders> {

    List<SalesOrders> findAll();

    List<soiVO> findAllSalesOrdersItems();

    long findInOrderNo(String orderNo);

    Integer findIdByOrderNo(String orderNo);

    BigDecimal getPriceByOrderId(Integer orderId);

    SalesOrders getSalesOrdersByOrderNo(String orderNo);

    boolean addSalesOrdersItem(SalesDTO salesDTO);

    boolean addSalesOrders(SalesOrders salesOrders);

    boolean updateSalesOrders(SalesOrders salesOrders);

    boolean updateSalesOrdersItem(List<SalesDTO> salesDTOList);

    boolean deleteSalesOrders(Integer id);
}
