package com.sistaaa.erp.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class GrantRoleDTO {
    @NotNull(message = "roleIds 不能为空")
    private List<Long> roleIds;
}
