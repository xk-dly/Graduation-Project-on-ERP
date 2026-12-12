package com.sistaaa.erp.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.system.dto.LogQueryDTO;
import com.sistaaa.erp.system.entity.SysOperationLog;
import com.sistaaa.erp.system.vo.LogVO;

public interface SysOperationLogService extends IService<SysOperationLog> {

    PageResult<LogVO> pageLogs(LogQueryDTO query);
}
