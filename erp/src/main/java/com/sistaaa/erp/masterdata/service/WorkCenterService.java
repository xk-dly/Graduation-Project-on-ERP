package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.WorkCenterDTO;
import com.sistaaa.erp.masterdata.entity.WorkCenter;
import com.sistaaa.erp.masterdata.vo.WorkCenterVO;

public interface WorkCenterService extends IService<WorkCenter> {

    PageResult<WorkCenterVO> pageCenters(PageQueryDTO query);

    WorkCenterVO createCenter(WorkCenterDTO dto);

    WorkCenterVO updateCenter(Long id, WorkCenterDTO dto);

    void deleteCenter(Long id);
}
