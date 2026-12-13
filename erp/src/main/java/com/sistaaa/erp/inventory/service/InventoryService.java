package com.sistaaa.erp.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.entity.Inventory;
import com.sistaaa.erp.inventory.vo.InventoryVO;

import java.util.List;

public interface InventoryService extends IService<Inventory> {

    PageResult<InventoryVO> pageInventory(InventoryQueryDTO query);

    List<InventoryVO> listStock(Long warehouseId, Long itemId);
}
