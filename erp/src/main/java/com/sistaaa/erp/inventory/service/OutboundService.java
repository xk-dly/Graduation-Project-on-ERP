package com.sistaaa.erp.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.dto.OutboundCompleteDTO;
import com.sistaaa.erp.inventory.dto.OutboundDTO;
import com.sistaaa.erp.inventory.entity.OutboundOrder;
import com.sistaaa.erp.inventory.vo.OutboundOrderVO;

public interface OutboundService extends IService<OutboundOrder> {

    PageResult<OutboundOrderVO> pageOutbounds(InventoryQueryDTO query);

    OutboundOrderVO getOutbound(Long id);

    OutboundOrderVO createOutbound(OutboundDTO dto);

    OutboundOrderVO updateOutbound(Long id, OutboundDTO dto);

    void deleteOutbound(Long id);

    OutboundOrderVO completeOutbound(Long id, OutboundCompleteDTO dto);

    OutboundOrderVO cancelOutbound(Long id);

    java.util.List<com.sistaaa.erp.inventory.vo.OutboundShortageVO> shortageForecast(Long warehouseId);
}
