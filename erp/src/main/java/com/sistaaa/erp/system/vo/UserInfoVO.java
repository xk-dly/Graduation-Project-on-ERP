package com.sistaaa.erp.system.vo;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class UserInfoVO {
    private UserVO user;
    private List<RoleVO> roles;
    private Set<String> permissions;
}
