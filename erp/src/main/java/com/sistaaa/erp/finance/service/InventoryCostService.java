package com.sistaaa.erp.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.entity.InventoryCost;
import com.sistaaa.erp.finance.vo.InventoryCostVO;

public interface InventoryCostService extends IService<InventoryCost> {

    PageResult<InventoryCostVO> pageCosts(FinanceQueryDTO query);

    int generate();
}
