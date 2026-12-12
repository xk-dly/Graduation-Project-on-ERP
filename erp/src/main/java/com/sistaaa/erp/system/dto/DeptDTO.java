package com.sistaaa.erp.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeptDTO {
    private Long parentId;

    @NotBlank(message = "部门编码不能为空")
    private String deptCode;

    @NotBlank(message = "部门名称不能为空")
    private String deptName;

    private Integer deptType = 1;
    private Long leaderId;
    private Integer sortOrder = 0;
    private Integer status = 1;
    private String remark;
}
