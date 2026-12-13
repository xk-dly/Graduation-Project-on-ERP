package com.sistaaa.erp.hr.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.PositionDTO;
import com.sistaaa.erp.hr.service.PositionService;
import com.sistaaa.erp.hr.vo.PositionVO;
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

@RestController("hrPositionController")
@RequestMapping("/api/hr/positions")
public class PositionController {

    private final PositionService positionService;

    public PositionController(PositionService positionService) {
        this.positionService = positionService;
    }

    @GetMapping
    @RequiresPermission("hr:position:list")
    public Result<PageResult<PositionVO>> page(HrQueryDTO query) {
        return Result.success(positionService.pagePositions(query));
    }

    @PostMapping
    @RequiresPermission("hr:position:add")
    @OperationLog(module = "员工与排班", action = "新增职位")
    public Result<PositionVO> create(@Valid @RequestBody PositionDTO dto) {
        return Result.success(positionService.createPosition(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("hr:position:edit")
    @OperationLog(module = "员工与排班", action = "编辑职位")
    public Result<PositionVO> update(@PathVariable Long id, @Valid @RequestBody PositionDTO dto) {
        return Result.success(positionService.updatePosition(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("hr:position:delete")
    @OperationLog(module = "员工与排班", action = "删除职位")
    public Result<Void> delete(@PathVariable Long id) {
        positionService.deletePosition(id);
        return Result.success();
    }
}
