package com.sistaaa.erp.hr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.ScheduleApplyDTO;
import com.sistaaa.erp.hr.dto.ScheduleGenerateDTO;
import com.sistaaa.erp.hr.dto.SchedulePlanDTO;
import com.sistaaa.erp.hr.entity.SchedulePlan;
import com.sistaaa.erp.hr.vo.SchedulePlanVO;
import com.sistaaa.erp.hr.vo.ScheduleSuggestionVO;

import java.util.List;

public interface ScheduleService extends IService<SchedulePlan> {

    PageResult<SchedulePlanVO> pagePlans(HrQueryDTO query);

    SchedulePlanVO getPlan(Long id);

    SchedulePlanVO createPlan(SchedulePlanDTO dto);

    SchedulePlanVO updatePlan(Long id, SchedulePlanDTO dto);

    void deletePlan(Long id);

    List<ScheduleSuggestionVO> generateSuggestions(ScheduleGenerateDTO dto);

    SchedulePlanVO applySuggestions(ScheduleApplyDTO dto);
}
