package com.sistaaa.erp.system.vo;

import lombok.Data;

import java.util.List;

@Data
public class DeptVO {
    private Long id;
    private String recordId;
    private Long parentId;
    private String deptCode;
    private String deptName;
    private Integer deptType;
    private Long leaderId;
    private Integer sortOrder;
    private Integer status;
    private String remark;
    private List<DeptVO> children;
}
