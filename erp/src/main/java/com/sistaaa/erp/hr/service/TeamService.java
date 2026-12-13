package com.sistaaa.erp.hr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.hr.dto.HrQueryDTO;
import com.sistaaa.erp.hr.dto.TeamDTO;
import com.sistaaa.erp.hr.dto.TeamMemberDTO;
import com.sistaaa.erp.hr.entity.Team;
import com.sistaaa.erp.hr.vo.TeamMemberVO;
import com.sistaaa.erp.hr.vo.TeamVO;

import java.util.List;

public interface TeamService extends IService<Team> {

    PageResult<TeamVO> pageTeams(HrQueryDTO query);

    TeamVO createTeam(TeamDTO dto);

    TeamVO updateTeam(Long id, TeamDTO dto);

    void deleteTeam(Long id);

    List<TeamMemberVO> members(Long teamId);

    void addMember(Long teamId, TeamMemberDTO dto);

    void removeMember(Long teamId, Long employeeId);
}
