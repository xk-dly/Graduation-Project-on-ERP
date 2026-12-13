package com.sistaaa.erp.hr.vo;

import lombok.Data;

@Data
public class TeamVO {
    private Long id;
    private String recordId;
    private String teamCode;
    private String teamName;
    private Long deptId;
    private String deptName;
    private Long leaderId;
    private String leaderName;
    private Integer status;
    private String remark;
    private Long memberCount;
}
