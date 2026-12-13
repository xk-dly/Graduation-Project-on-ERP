package com.sistaaa.erp.masterdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.ProcessRouteDTO;
import com.sistaaa.erp.masterdata.entity.ProcessRoute;
import com.sistaaa.erp.masterdata.vo.ProcessRouteVO;

public interface ProcessRouteService extends IService<ProcessRoute> {

    PageResult<ProcessRouteVO> pageRoutes(PageQueryDTO query);

    ProcessRouteVO createRoute(ProcessRouteDTO dto);

    ProcessRouteVO updateRoute(Long id, ProcessRouteDTO dto);

    void deleteRoute(Long id);
}
