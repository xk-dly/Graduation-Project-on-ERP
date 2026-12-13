package com.sistaaa.erp.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.entity.WorkOrderCost;
import com.sistaaa.erp.finance.vo.WorkOrderCostVO;

public interface WorkOrderCostService extends IService<WorkOrderCost> {

    PageResult<WorkOrderCostVO> pageCosts(FinanceQueryDTO query);

    WorkOrderCostVO generate(Long workOrderId);

    int generateAll();
}
