package com.sistaaa.erp.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.entity.StockMovement;
import com.sistaaa.erp.inventory.vo.StockMovementVO;

public interface StockMovementService extends IService<StockMovement> {

    PageResult<StockMovementVO> pageMovements(InventoryQueryDTO query);
}
