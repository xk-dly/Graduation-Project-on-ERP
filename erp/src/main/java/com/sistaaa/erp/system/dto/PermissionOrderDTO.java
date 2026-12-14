package com.sistaaa.erp.system.dto;

import lombok.Data;

@Data
public class PermissionOrderDTO {
    private Long id;
    private Long parentId;
    private Integer sortOrder;
}
