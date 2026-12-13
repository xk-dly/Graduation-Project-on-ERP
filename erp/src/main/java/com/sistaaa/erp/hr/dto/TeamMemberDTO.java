package com.sistaaa.erp.hr.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TeamMemberDTO {
    @NotNull(message = "员工不能为空")
    private Long employeeId;

    private String roleInTeam;
    private LocalDate joinDate;
}
