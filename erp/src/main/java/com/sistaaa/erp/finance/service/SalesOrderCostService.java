package com.sistaaa.erp.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.finance.dto.FinanceQueryDTO;
import com.sistaaa.erp.finance.dto.SalesOrderCostDTO;
import com.sistaaa.erp.finance.entity.SalesOrderCost;
import com.sistaaa.erp.finance.vo.SalesOrderCostVO;

public interface SalesOrderCostService extends IService<SalesOrderCost> {

    PageResult<SalesOrderCostVO> pageCosts(FinanceQueryDTO query);

    SalesOrderCostVO createCost(SalesOrderCostDTO dto);

    SalesOrderCostVO updateCost(Long id, SalesOrderCostDTO dto);

    void deleteCost(Long id);
}
