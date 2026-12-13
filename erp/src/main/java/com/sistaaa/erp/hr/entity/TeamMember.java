package com.sistaaa.erp.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("team_members")
public class TeamMember {
    private Long teamId;
    private Long employeeId;
    private String roleInTeam;
    private LocalDate joinDate;
    private LocalDate leaveDate;
    private LocalDateTime createdAt;
}
