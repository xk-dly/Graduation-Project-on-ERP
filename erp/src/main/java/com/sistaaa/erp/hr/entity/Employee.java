package com.sistaaa.erp.hr.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sistaaa.erp.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("employees")
public class Employee extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String employeeNo;
    private String name;
    private Integer gender;
    private String idCard;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private Long deptId;
    private Long positionId;
    private LocalDate hireDate;
    private LocalDate leaveDate;
    private Integer status;
    private String workScope;
    private String remark;
}
