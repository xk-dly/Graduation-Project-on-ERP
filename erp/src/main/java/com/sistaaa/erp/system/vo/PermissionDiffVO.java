package com.sistaaa.erp.system.vo;

import lombok.Data;

import java.util.List;

@Data
public class PermissionDiffVO {
    private List<Long> roleIds;
    private List<String> roleNames;
    private List<PermissionVO> newPermissions;
    private String message;
}
