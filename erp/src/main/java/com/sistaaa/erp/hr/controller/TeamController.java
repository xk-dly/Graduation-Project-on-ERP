package com.sistaaa.erp.hr.controller;

import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.TeamDTO;
import com.sistaaa.erp.hr.dto.TeamMemberDTO;
import com.sistaaa.erp.hr.service.TeamService;
import com.sistaaa.erp.hr.vo.TeamMemberVO;
import com.sistaaa.erp.hr.vo.TeamVO;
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

import java.util.List;

@RestController("hrTeamController")
@RequestMapping("/api/hr/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping
    @RequiresPermission("hr:team:list")
    public Result<PageResult<TeamVO>> page(HrQueryDTO query) {
        return Result.success(teamService.pageTeams(query));
    }

    @PostMapping
    @RequiresPermission("hr:team:add")
    @OperationLog(module = "员工与排班", action = "新增班组")
    public Result<TeamVO> create(@Valid @RequestBody TeamDTO dto) {
        return Result.success(teamService.createTeam(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission("hr:team:edit")
    @OperationLog(module = "员工与排班", action = "编辑班组")
    public Result<TeamVO> update(@PathVariable Long id, @Valid @RequestBody TeamDTO dto) {
        return Result.success(teamService.updateTeam(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("hr:team:delete")
    @OperationLog(module = "员工与排班", action = "删除班组")
    public Result<Void> delete(@PathVariable Long id) {
        teamService.deleteTeam(id);
        return Result.success();
    }

    @GetMapping("/{id}/members")
    @RequiresPermission("hr:team:list")
    public Result<List<TeamMemberVO>> members(@PathVariable Long id) {
        return Result.success(teamService.members(id));
    }

    @PostMapping("/{id}/members")
    @RequiresPermission("hr:team:edit")
    @OperationLog(module = "员工与排班", action = "添加班组成员")
    public Result<Void> addMember(@PathVariable Long id, @Valid @RequestBody TeamMemberDTO dto) {
        teamService.addMember(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}/members/{employeeId}")
    @RequiresPermission("hr:team:edit")
    @OperationLog(module = "员工与排班", action = "移除班组成员")
    public Result<Void> removeMember(@PathVariable Long id, @PathVariable Long employeeId) {
        teamService.removeMember(id, employeeId);
        return Result.success();
    }
}
