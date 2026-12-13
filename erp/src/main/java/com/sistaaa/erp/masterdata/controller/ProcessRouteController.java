package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.masterdata.dto.PageQueryDTO;
import com.sistaaa.erp.masterdata.dto.ProcessRouteDTO;
import com.sistaaa.erp.masterdata.service.ProcessRouteService;
import com.sistaaa.erp.masterdata.vo.ProcessRouteVO;
import com.sistaaa.erp.security.OperationLog;
import com.sistaaa.erp.security.RequiresPermission;
import com.sistaaa.erp.utils.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("masterdataProcessRouteController")
@RequestMapping("/api/masterdata/process-routes")
public class ProcessRouteController {

    private final ProcessRouteService routeService;

    public ProcessRouteController(ProcessRouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping
    @RequiresPermission("masterdata:route:list")
    public Result<PageResult<ProcessRouteVO>> page(PageQueryDTO query) {
        return Result.success(routeService.pageRoutes(query));
    }

    @PostMapping
    @RequiresPermission("masterdata:route:add")
    @OperationLog(module = "基础数据", action = "新增工艺路线")
    public Result<ProcessRouteVO> create(@Valid @RequestBody ProcessRouteDTO dto) {
        return Result.success(routeService.createRoute(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:route:edit")
    @OperationLog(module = "基础数据", action = "编辑工艺路线")
    public Result<ProcessRouteVO> update(@PathVariable Long id, @Valid @RequestBody ProcessRouteDTO dto) {
        return Result.success(routeService.updateRoute(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:route:delete")
    @OperationLog(module = "基础数据", action = "删除工艺路线")
    public Result<Void> delete(@PathVariable Long id) {
        routeService.deleteRoute(id);
        return Result.success();
    }
}
