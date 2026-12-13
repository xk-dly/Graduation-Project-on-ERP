package com.sistaaa.erp.inventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.inventory.dto.CountDTO;
import com.sistaaa.erp.inventory.dto.InventoryQueryDTO;
import com.sistaaa.erp.inventory.entity.InventoryCount;
import com.sistaaa.erp.inventory.vo.InventoryCountVO;

public interface InventoryCountService extends IService<InventoryCount> {

    PageResult<InventoryCountVO> pageCounts(InventoryQueryDTO query);

    InventoryCountVO getCount(Long id);

    InventoryCountVO createCount(CountDTO dto);

    InventoryCountVO updateCount(Long id, CountDTO dto);

    void deleteCount(Long id);

    InventoryCountVO startCount(Long id);

    InventoryCountVO completeCount(Long id);

    InventoryCountVO cancelCount(Long id);
}
