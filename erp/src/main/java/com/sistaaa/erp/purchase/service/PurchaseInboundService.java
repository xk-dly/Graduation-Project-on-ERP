package com.sistaaa.erp.purchase.service;

import com.sistaaa.erp.inventory.vo.InboundOrderVO;
import com.sistaaa.erp.purchase.dto.OrderInboundDTO;

public interface PurchaseInboundService {

    /**
     * 采购订单快捷入库：一次事务内完成到货验收并生成采购入库草稿。
     */
    InboundOrderVO inboundOrder(Long orderId, OrderInboundDTO dto);
}
