package com.sistaaa.erp.system.dto;

import lombok.Data;

@Data
public class UserQueryDTO {
    private long page = 1;
    private long pageSize = 10;
    private String keyword;
    private Integer status;
    private Long deptId;
}
