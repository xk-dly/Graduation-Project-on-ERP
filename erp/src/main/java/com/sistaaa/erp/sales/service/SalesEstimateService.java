package com.sistaaa.erp.sales.service;

import com.sistaaa.erp.sales.dto.SalesEstimateDTO;
import com.sistaaa.erp.sales.vo.SalesEstimateVO;

public interface SalesEstimateService {

    SalesEstimateVO estimate(SalesEstimateDTO dto);
}
