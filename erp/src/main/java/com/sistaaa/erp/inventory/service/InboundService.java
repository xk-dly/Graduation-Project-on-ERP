package com.sistaaa.erp.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.InboundDTO;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.entity.InboundOrder;
import com.sistaaa.erp.inventory.vo.InboundOrderVO;

public interface InboundService extends IService<InboundOrder> {

    PageResult<InboundOrderVO> pageInbounds(InventoryQueryDTO query);

    InboundOrderVO getInbound(Long id);

    InboundOrderVO createInbound(InboundDTO dto);

    InboundOrderVO updateInbound(Long id, InboundDTO dto);

    void deleteInbound(Long id);

    InboundOrderVO completeInbound(Long id);

    InboundOrderVO cancelInbound(Long id);

    InboundOrderVO createFromReceipt(Long receiptId);
}
