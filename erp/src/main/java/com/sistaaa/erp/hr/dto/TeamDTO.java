package com.sistaaa.erp.hr.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeamDTO {
    @NotBlank(message = "班组编码不能为空")
    private String teamCode;

    @NotBlank(message = "班组名称不能为空")
    private String teamName;

    private Long deptId;
    private Long leaderId;
    private Integer status = 1;
    private String remark;
}
