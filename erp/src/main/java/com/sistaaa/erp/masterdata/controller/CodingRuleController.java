package com.sistaaa.erp.masterdata.controller;

import com.sistaaa.erp.masterdata.dto.CodingRuleDTO;
import com.sistaaa.erp.masterdata.service.CodingRuleService;
import com.sistaaa.erp.masterdata.vo.CodingRuleVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("masterdataCodingRuleController")
@RequestMapping("/api/masterdata/coding-rules")
public class CodingRuleController {

    private final CodingRuleService codingRuleService;

    public CodingRuleController(CodingRuleService codingRuleService) {
        this.codingRuleService = codingRuleService;
    }

    @GetMapping
    @RequiresPermission("masterdata:codingRule:list")
    public Result<List<CodingRuleVO>> list() {
        return Result.success(codingRuleService.listRules());
    }

    @GetMapping("/generate")
    @RequiresPermission("masterdata:codingRule:list")
    public Result<String> generate(@RequestParam String targetType) {
        return Result.success(codingRuleService.generateCode(targetType));
    }

    @PostMapping
    @RequiresPermission("masterdata:codingRule:add")
    @OperationLog(module = "基础数据", action = "新增编码规则")
    public Result<CodingRuleVO> create(@Valid @RequestBody CodingRuleDTO dto) {
        return Result.success(codingRuleService.createRule(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("masterdata:codingRule:edit")
    @OperationLog(module = "基础数据", action = "编辑编码规则")
    public Result<CodingRuleVO> update(@PathVariable Long id, @Valid @RequestBody CodingRuleDTO dto) {
        return Result.success(codingRuleService.updateRule(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("masterdata:codingRule:delete")
    @OperationLog(module = "基础数据", action = "删除编码规则")
    public Result<Void> delete(@PathVariable Long id) {
        codingRuleService.deleteRule(id);
        return Result.success();
    }
}
