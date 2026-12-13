package com.sistaaa.erp.hr.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeeDTO {
    @NotBlank(message = "员工编号不能为空")
    private String employeeNo;

    @NotBlank(message = "员工姓名不能为空")
    private String name;

    private Integer gender = 1;
    private String idCard;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private Long deptId;
    private Long positionId;
    private LocalDate hireDate;
    private LocalDate leaveDate;
    private Integer status = 1;
    private String workScope;
    private String remark;
}
