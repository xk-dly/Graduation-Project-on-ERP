package com.sistaaa.erp.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.system.dto.RoleDTO;
import com.sistaaa.erp.system.entity.SysRole;
import com.sistaaa.erp.system.vo.RoleVO;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    List<RoleVO> listRoles();

    RoleVO getRole(Long id);

    RoleVO createRole(RoleDTO dto, LoginUser current);

    RoleVO updateRole(Long id, RoleDTO dto, LoginUser current);

    void deleteRole(Long id, LoginUser current);

    void assignPermissions(Long id, List<Long> permissionIds, LoginUser current);
}
