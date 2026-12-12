package com.sistaaa.erp.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.system.dto.AuditUserDTO;
import com.sistaaa.erp.system.dto.RegisterDTO;
import com.sistaaa.erp.system.dto.UserCreateDTO;
import com.sistaaa.erp.system.dto.UserPermissionDTO;
import com.sistaaa.erp.system.dto.UserQueryDTO;
import com.sistaaa.erp.system.dto.UserUpdateDTO;
import com.sistaaa.erp.system.entity.SysUser;
import com.sistaaa.erp.system.vo.PermissionDiffVO;
import com.sistaaa.erp.system.vo.RoleVO;
import com.sistaaa.erp.system.vo.UserInfoVO;
import com.sistaaa.erp.system.vo.UserVO;

import java.util.List;
import java.util.Set;

public interface SysUserService extends IService<SysUser> {

    PageResult<UserVO> pageUsers(UserQueryDTO query, LoginUser current);

    UserVO getUser(Long id);

    UserVO createUser(UserCreateDTO dto, LoginUser current);

    UserVO updateUser(Long id, UserUpdateDTO dto, LoginUser current);

    void deleteUser(Long id, LoginUser current);

    void updateStatus(Long id, Integer status, LoginUser current);

    void auditUser(Long id, AuditUserDTO dto, LoginUser current);

    void resetPassword(Long id, String newPassword, LoginUser current);

    PermissionDiffVO previewGrantRoles(Long id, List<Long> roleIds, LoginUser current);

    PermissionDiffVO grantRoles(Long id, List<Long> roleIds, LoginUser current);

    void saveUserPermissions(Long id, List<UserPermissionDTO> permissions, LoginUser current);

    Set<String> getPermissionCodes(Long userId);

    LoginUser buildLoginUser(SysUser user);

    int maxRoleLevel(Long userId);

    UserInfoVO getUserInfo(Long id);

    List<RoleVO> getUserRoles(Long userId);

    List<Long> getUserRoleIds(Long userId);

    UserVO register(RegisterDTO dto);

    void revokeTokens(Long userId);
}
