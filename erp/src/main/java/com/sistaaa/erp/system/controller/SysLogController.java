package com.sistaaa.erp.system.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.system.dto.LogQueryDTO;
import com.sistaaa.erp.system.service.SysOperationLogService;
import com.sistaaa.erp.system.vo.LogVO;
import com.sistaaa.erp.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/logs")
public class SysLogController {

    private final SysOperationLogService logService;

    public SysLogController(SysOperationLogService logService) {
        this.logService = logService;
    }

    @GetMapping
    @RequiresPermission("system:log:list")
    public Result<PageResult<LogVO>> page(LogQueryDTO query) {
        return Result.success(logService.pageLogs(query));
    }
}
