package com.sistaaa.erp.hr.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeeVO {
    private Long id;
    private String recordId;
    private String employeeNo;
    private String name;
    private Integer gender;
    private String idCard;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private Long deptId;
    private String deptName;
    private Long positionId;
    private String positionName;
    private LocalDate hireDate;
    private LocalDate leaveDate;
    private Integer status;
    private String workScope;
    private String remark;
}
