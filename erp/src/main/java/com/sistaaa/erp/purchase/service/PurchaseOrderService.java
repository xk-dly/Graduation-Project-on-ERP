package com.sistaaa.erp.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.purchase.dto.AuditDTO;
import com.sistaaa.erp.purchase.dto.OrderChangeDTO;
import com.sistaaa.erp.purchase.dto.OrderDTO;
import com.sistaaa.erp.purchase.dto.PurchaseQueryDTO;
import com.sistaaa.erp.purchase.entity.PurchaseOrder;
import com.sistaaa.erp.purchase.vo.OrderChangeVO;
import com.sistaaa.erp.purchase.vo.PurchaseOrderVO;

public interface PurchaseOrderService extends IService<PurchaseOrder> {

    PageResult<PurchaseOrderVO> pageOrders(PurchaseQueryDTO query);

    PurchaseOrderVO getOrder(Long id);

    PurchaseOrderVO createOrder(OrderDTO dto);

    PurchaseOrderVO updateOrder(Long id, OrderDTO dto);

    void deleteOrder(Long id);

    PurchaseOrderVO confirmOrder(Long id);

    PurchaseOrderVO cancelOrder(Long id);

    PageResult<OrderChangeVO> pageChanges(PurchaseQueryDTO query);

    OrderChangeVO createChange(OrderChangeDTO dto);

    OrderChangeVO auditChange(Long changeId, AuditDTO dto);
}
