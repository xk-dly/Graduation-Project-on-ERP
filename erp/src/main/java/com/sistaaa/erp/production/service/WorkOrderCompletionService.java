package com.sistaaa.erp.production.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.production.dto.CompletionDTO;
import com.sistaaa.erp.production.dto.ProductionQueryDTO;
import com.sistaaa.erp.production.entity.WorkOrderCompletion;
import com.sistaaa.erp.production.vo.CompletionVO;

public interface WorkOrderCompletionService extends IService<WorkOrderCompletion> {

    PageResult<CompletionVO> pageCompletions(ProductionQueryDTO query);

    CompletionVO getCompletion(Long id);

    CompletionVO createCompletion(CompletionDTO dto);
}
