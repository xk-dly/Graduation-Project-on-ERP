package com.sistaaa.erp.hr.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TeamMemberVO {
    private Long employeeId;
    private String employeeNo;
    private String name;
    private String roleInTeam;
    private LocalDate joinDate;
    private LocalDate leaveDate;
}
