package com.sistaaa.erp.system.dto;

import lombok.Data;

import java.util.List;

@Data
public class PermissionBatchDTO {
    private List<Long> ids;
    private Integer status;
}
