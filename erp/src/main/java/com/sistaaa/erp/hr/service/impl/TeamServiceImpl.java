package com.sistaaa.erp.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.TeamDTO;
import com.sistaaa.erp.hr.dto.TeamMemberDTO;
import com.sistaaa.erp.hr.entity.Employee;
import com.sistaaa.erp.hr.entity.Team;
import com.sistaaa.erp.hr.entity.TeamMember;
import com.sistaaa.erp.hr.mapper.EmployeeMapper;
import com.sistaaa.erp.hr.mapper.TeamMapper;
import com.sistaaa.erp.hr.mapper.TeamMemberMapper;
import com.sistaaa.erp.hr.service.TeamService;
import com.sistaaa.erp.hr.vo.TeamMemberVO;
import com.sistaaa.erp.hr.vo.TeamVO;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.mapper.SysDeptMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class TeamServiceImpl extends ServiceImpl<TeamMapper, Team> implements TeamService {

    private final TeamMemberMapper teamMemberMapper;
    private final EmployeeMapper employeeMapper;
    private final SysDeptMapper deptMapper;

    public TeamServiceImpl(TeamMemberMapper teamMemberMapper,
                           EmployeeMapper employeeMapper,
                           SysDeptMapper deptMapper) {
        this.teamMemberMapper = teamMemberMapper;
        this.employeeMapper = employeeMapper;
        this.deptMapper = deptMapper;
    }

    @Override
    public PageResult<TeamVO> pageTeams(HrQueryDTO query) {
        QueryWrapper<Team> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("team_code", keyword).or().like("team_name", keyword));
        }
        if (query.getDeptId() != null) {
            wrapper.eq("dept_id", query.getDeptId());
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        wrapper.orderByAsc("id");
        Page<Team> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        Map<Long, String> deptNames = new HashMap<>();
        Map<Long, String> leaderNames = new HashMap<>();
        List<Long> deptIds = result.getRecords().stream()
                .map(Team::getDeptId).filter(Objects::nonNull).distinct().toList();
        if (!deptIds.isEmpty()) {
            deptMapper.selectBatchIds(deptIds)
                    .forEach(dept -> deptNames.put(dept.getId(), dept.getDeptName()));
        }
        List<Long> leaderIds = result.getRecords().stream()
                .map(Team::getLeaderId).filter(Objects::nonNull).distinct().toList();
        if (!leaderIds.isEmpty()) {
            employeeMapper.selectBatchIds(leaderIds)
                    .forEach(employee -> leaderNames.put(employee.getId(), employee.getName()));
        }
        List<TeamVO> list = result.getRecords().stream()
                .map(team -> toVO(team, deptNames.get(team.getDeptId()), leaderNames.get(team.getLeaderId())))
                .toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public TeamVO createTeam(TeamDTO dto) {
        if (count(new QueryWrapper<Team>().eq("team_code", dto.getTeamCode())) > 0) {
            throw new ServiceException("班组编码已存在");
        }
        checkReferences(dto);
        Team team = new Team();
        team.setRecordId(RecordIdGenerator.generate("teams", dto.getTeamCode()));
        apply(team, dto);
        save(team);
        return toVO(team, deptName(team.getDeptId()), employeeName(team.getLeaderId()));
    }

    @Override
    @Transactional
    public TeamVO updateTeam(Long id, TeamDTO dto) {
        Team team = getById(id);
        if (team == null) {
            throw new ServiceException("班组不存在");
        }
        if (!team.getTeamCode().equals(dto.getTeamCode())
                && count(new QueryWrapper<Team>().eq("team_code", dto.getTeamCode())) > 0) {
            throw new ServiceException("班组编码已存在");
        }
        checkReferences(dto);
        apply(team, dto);
        updateById(team);
        return toVO(team, deptName(team.getDeptId()), employeeName(team.getLeaderId()));
    }

    @Override
    @Transactional
    public void deleteTeam(Long id) {
        if (getById(id) == null) {
            throw new ServiceException("班组不存在");
        }
        teamMemberMapper.delete(new QueryWrapper<TeamMember>().eq("team_id", id));
        removeById(id);
    }

    @Override
    public List<TeamMemberVO> members(Long teamId) {
        if (getById(teamId) == null) {
            throw new ServiceException("班组不存在");
        }
        List<TeamMember> members = teamMemberMapper.selectList(new QueryWrapper<TeamMember>()
                .eq("team_id", teamId).orderByAsc("employee_id"));
        List<Long> employeeIds = members.stream().map(TeamMember::getEmployeeId).toList();
        Map<Long, Employee> employeeMap = new HashMap<>();
        if (!employeeIds.isEmpty()) {
            employeeMapper.selectBatchIds(employeeIds)
                    .forEach(employee -> employeeMap.put(employee.getId(), employee));
        }
        return members.stream().map(member -> {
            TeamMemberVO vo = new TeamMemberVO();
            vo.setEmployeeId(member.getEmployeeId());
            Employee employee = employeeMap.get(member.getEmployeeId());
            if (employee != null) {
                vo.setEmployeeNo(employee.getEmployeeNo());
                vo.setName(employee.getName());
            }
            vo.setRoleInTeam(member.getRoleInTeam());
            vo.setJoinDate(member.getJoinDate());
            vo.setLeaveDate(member.getLeaveDate());
            return vo;
        }).toList();
    }

    @Override
    @Transactional
    public void addMember(Long teamId, TeamMemberDTO dto) {
        if (getById(teamId) == null) {
            throw new ServiceException("班组不存在");
        }
        if (employeeMapper.selectById(dto.getEmployeeId()) == null) {
            throw new ServiceException("员工不存在");
        }
        if (teamMemberMapper.selectCount(new QueryWrapper<TeamMember>()
                .eq("team_id", teamId).eq("employee_id", dto.getEmployeeId())) > 0) {
            throw new ServiceException("该员工已在班组中");
        }
        TeamMember member = new TeamMember();
        member.setTeamId(teamId);
        member.setEmployeeId(dto.getEmployeeId());
        member.setRoleInTeam(dto.getRoleInTeam());
        member.setJoinDate(dto.getJoinDate() == null ? LocalDate.now() : dto.getJoinDate());
        member.setCreatedAt(LocalDateTime.now());
        teamMemberMapper.insert(member);
    }

    @Override
    @Transactional
    public void removeMember(Long teamId, Long employeeId) {
        teamMemberMapper.delete(new QueryWrapper<TeamMember>()
                .eq("team_id", teamId).eq("employee_id", employeeId));
    }

    private void checkReferences(TeamDTO dto) {
        if (dto.getDeptId() != null && deptMapper.selectById(dto.getDeptId()) == null) {
            throw new ServiceException("部门不存在");
        }
        if (dto.getLeaderId() != null && employeeMapper.selectById(dto.getLeaderId()) == null) {
            throw new ServiceException("组长不存在");
        }
    }

    private String deptName(Long deptId) {
        if (deptId == null) {
            return null;
        }
        SysDept dept = deptMapper.selectById(deptId);
        return dept == null ? null : dept.getDeptName();
    }

    private String employeeName(Long employeeId) {
        if (employeeId == null) {
            return null;
        }
        Employee employee = employeeMapper.selectById(employeeId);
        return employee == null ? null : employee.getName();
    }

    private void apply(Team team, TeamDTO dto) {
        team.setTeamCode(dto.getTeamCode());
        team.setTeamName(dto.getTeamName());
        team.setDeptId(dto.getDeptId());
        team.setLeaderId(dto.getLeaderId());
        team.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        team.setRemark(dto.getRemark());
    }

    private TeamVO toVO(Team team, String deptName, String leaderName) {
        TeamVO vo = new TeamVO();
        vo.setId(team.getId());
        vo.setRecordId(team.getRecordId());
        vo.setTeamCode(team.getTeamCode());
        vo.setTeamName(team.getTeamName());
        vo.setDeptId(team.getDeptId());
        vo.setDeptName(deptName);
        vo.setLeaderId(team.getLeaderId());
        vo.setLeaderName(leaderName);
        vo.setStatus(team.getStatus());
        vo.setRemark(team.getRemark());
        vo.setMemberCount(teamMemberMapper.selectCount(new QueryWrapper<TeamMember>()
                .eq("team_id", team.getId())));
        return vo;
    }
}
