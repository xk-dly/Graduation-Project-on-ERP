package com.sistaaa.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.PageResult;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ForbiddenException;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.security.DataScopeHelper;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.system.dto.AuditUserDTO;
import com.sistaaa.erp.system.dto.RegisterDTO;
import com.sistaaa.erp.system.dto.UserCreateDTO;
import com.sistaaa.erp.system.dto.UserPermissionDTO;
import com.sistaaa.erp.system.dto.UserQueryDTO;
import com.sistaaa.erp.system.dto.UserUpdateDTO;
import com.sistaaa.erp.system.entity.SysDept;
import com.sistaaa.erp.system.entity.SysOperationLog;
import com.sistaaa.erp.system.entity.SysPermission;
import com.sistaaa.erp.system.entity.SysRole;
import com.sistaaa.erp.system.entity.SysRoleDept;
import com.sistaaa.erp.system.entity.SysUser;
import com.sistaaa.erp.system.entity.SysUserDeptScope;
import com.sistaaa.erp.system.entity.SysUserPermission;
import com.sistaaa.erp.system.entity.SysUserRole;
import com.sistaaa.erp.system.entity.SysUserToken;
import com.sistaaa.erp.system.mapper.SysDeptMapper;
import com.sistaaa.erp.system.mapper.SysOperationLogMapper;
import com.sistaaa.erp.system.mapper.SysPermissionMapper;
import com.sistaaa.erp.system.mapper.SysRoleDeptMapper;
import com.sistaaa.erp.system.mapper.SysRoleMapper;
import com.sistaaa.erp.system.mapper.SysUserDeptScopeMapper;
import com.sistaaa.erp.system.mapper.SysUserMapper;
import com.sistaaa.erp.system.mapper.SysUserPermissionMapper;
import com.sistaaa.erp.system.mapper.SysUserRoleMapper;
import com.sistaaa.erp.system.mapper.SysUserTokenMapper;
import com.sistaaa.erp.system.service.SysUserService;
import com.sistaaa.erp.system.vo.PermissionDiffVO;
import com.sistaaa.erp.system.vo.PermissionVO;
import com.sistaaa.erp.system.vo.RoleVO;
import com.sistaaa.erp.system.vo.UserInfoVO;
import com.sistaaa.erp.system.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysDeptMapper deptMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysUserPermissionMapper userPermissionMapper;
    private final SysRoleDeptMapper roleDeptMapper;
    private final SysUserDeptScopeMapper userDeptScopeMapper;
    private final SysUserTokenMapper tokenMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysOperationLogMapper logMapper;
    private final PasswordEncoder passwordEncoder;
    private final DataScopeHelper dataScopeHelper;

    public SysUserServiceImpl(SysDeptMapper deptMapper,
                              SysRoleMapper roleMapper,
                              SysUserRoleMapper userRoleMapper,
                              SysUserPermissionMapper userPermissionMapper,
                              SysRoleDeptMapper roleDeptMapper,
                              SysUserDeptScopeMapper userDeptScopeMapper,
                              SysUserTokenMapper tokenMapper,
                              SysPermissionMapper permissionMapper,
                              SysOperationLogMapper logMapper,
                              PasswordEncoder passwordEncoder,
                              DataScopeHelper dataScopeHelper) {
        this.deptMapper = deptMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.userPermissionMapper = userPermissionMapper;
        this.roleDeptMapper = roleDeptMapper;
        this.userDeptScopeMapper = userDeptScopeMapper;
        this.tokenMapper = tokenMapper;
        this.permissionMapper = permissionMapper;
        this.logMapper = logMapper;
        this.passwordEncoder = passwordEncoder;
        this.dataScopeHelper = dataScopeHelper;
    }

    @Override
    public PageResult<UserVO> pageUsers(UserQueryDTO query, LoginUser current) {
        QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like("username", keyword)
                    .or().like("real_name", keyword)
                    .or().like("phone", keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        if (query.getDeptId() != null) {
            wrapper.eq("dept_id", query.getDeptId());
        }
        dataScopeHelper.applyUserScope(wrapper, current);
        wrapper.orderByDesc("id");
        Page<SysUser> result = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        List<UserVO> list = result.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(list, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public UserVO getUser(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        return toVO(user);
    }

    @Override
    @Transactional
    public UserVO createUser(UserCreateDTO dto, LoginUser current) {
        if (baseMapper.selectByUsername(dto.getUsername()) != null) {
            throw new ServiceException("用户名已存在");
        }
        checkDept(dto.getDeptId());
        SysUser user = new SysUser();
        user.setRecordId(RecordIdGenerator.generate("sys_user", dto.getUsername()));
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setEmployeeId(dto.getEmployeeId());
        user.setDeptId(dto.getDeptId());
        user.setDataScopeOverride(dto.getDataScopeOverride());
        user.setRemark(dto.getRemark());
        user.setStatus(1);
        user.setMustChangePassword(0);
        user.setLoginFailCount(0);
        save(user);
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            grantRoles(user.getId(), dto.getRoleIds(), current);
        }
        log(current, 4, "用户管理", "新增用户", 1, user.getId(), null,
                "{\"username\":\"" + user.getUsername() + "\"}", null);
        return getUser(user.getId());
    }

    @Override
    @Transactional
    public UserVO updateUser(Long id, UserUpdateDTO dto, LoginUser current) {
        SysUser user = requireUser(id);
        checkTargetLevel(id, current);
        checkDept(dto.getDeptId());
        if (dto.getRealName() != null) {
            user.setRealName(dto.getRealName());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getEmployeeId() != null) {
            user.setEmployeeId(dto.getEmployeeId());
        }
        if (dto.getDeptId() != null) {
            user.setDeptId(dto.getDeptId());
        }
        if (dto.getDataScopeOverride() != null) {
            user.setDataScopeOverride(dto.getDataScopeOverride());
        }
        if (dto.getRemark() != null) {
            user.setRemark(dto.getRemark());
        }
        updateById(user);
        log(current, 4, "用户管理", "编辑用户", 1, id, null, null, null);
        return toVO(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id, LoginUser current) {
        requireUser(id);
        checkTargetLevel(id, current);
        if (Objects.equals(id, current.getUserId())) {
            throw new ForbiddenException("不能删除自己");
        }
        if (hasSuperAdminRole(id)) {
            throw new ForbiddenException("不能删除超级管理员");
        }
        removeById(id);
        log(current, 4, "用户管理", "删除用户", 1, id, null, null, null);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status, LoginUser current) {
        SysUser user = requireUser(id);
        checkTargetLevel(id, current);
        if (status == null || status < 0 || status > 3) {
            throw new ServiceException("状态取值不正确");
        }
        if (Objects.equals(id, current.getUserId()) && status != 1) {
            throw new ForbiddenException("不能停用自己");
        }
        if (status != 1 && hasSuperAdminRole(id)) {
            throw new ForbiddenException("不能停用超级管理员");
        }
        user.setStatus(status);
        updateById(user);
        log(current, 4, "用户管理", status == 1 ? "启用用户" : "停用用户", 1, id, null, null, null);
    }

    @Override
    @Transactional
    public void auditUser(Long id, AuditUserDTO dto, LoginUser current) {
        SysUser user = requireUser(id);
        checkTargetLevel(id, current);
        if (user.getStatus() == null || user.getStatus() != 0) {
            throw new ServiceException("只有待审核用户才能审核");
        }
        boolean approved = Boolean.TRUE.equals(dto.getApproved());
        user.setStatus(approved ? 1 : 3);
        user.setAuditUserId(current.getUserId());
        user.setAuditAt(LocalDateTime.now());
        user.setAuditRemark(dto.getRemark());
        updateById(user);
        log(current, 4, "用户管理", approved ? "审核通过" : "审核拒绝", 1, id, null, null, dto.getRemark());
    }

    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword, LoginUser current) {
        SysUser user = requireUser(id);
        checkTargetLevel(id, current);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(1);
        user.setPasswordUpdatedAt(LocalDateTime.now());
        updateById(user);
        revokeTokens(id);
        log(current, 3, "用户管理", "重置密码", 1, id, null, null, null);
    }

    @Override
    public PermissionDiffVO previewGrantRoles(Long id, List<Long> roleIds, LoginUser current) {
        SysUser target = requireUser(id);
        checkTargetLevel(id, current);
        if (Objects.equals(id, current.getUserId())) {
            throw new ForbiddenException("不能修改自己的角色");
        }
        List<Long> newRoleIds = roleIds == null ? List.of() : roleIds.stream().distinct().toList();
        List<SysRole> roles = new ArrayList<>();
        if (!newRoleIds.isEmpty()) {
            roles = roleMapper.selectBatchIds(newRoleIds);
            if (roles.size() != newRoleIds.size()) {
                throw new ServiceException("部分角色不存在");
            }
            int operatorLevel = maxRoleLevel(current.getUserId());
            Set<Long> operatorPermissions = effectivePermissionIds(current.getUserId());
            for (SysRole role : roles) {
                if (role.getRoleLevel() != null && role.getRoleLevel() > operatorLevel) {
                    throw new ForbiddenException("不能授予层级高于自己的角色");
                }
                for (Long permissionId : roleMapper.selectPermissionIdsByRoleId(role.getId())) {
                    if (!operatorPermissions.contains(permissionId)) {
                        throw new ForbiddenException("不能授予自己没有的权限");
                    }
                }
            }
        }

        Set<Long> currentPermissions = effectivePermissionIds(target.getId());
        Set<Long> newPermissions = new HashSet<>();
        for (SysRole role : roles) {
            newPermissions.addAll(roleMapper.selectPermissionIdsByRoleId(role.getId()));
        }
        newPermissions.removeAll(currentPermissions);
        List<PermissionVO> added = new ArrayList<>();
        if (!newPermissions.isEmpty()) {
            added = permissionMapper.selectBatchIds(newPermissions).stream()
                    .map(this::toPermissionVO).toList();
        }
        PermissionDiffVO diff = new PermissionDiffVO();
        diff.setRoleIds(newRoleIds);
        diff.setRoleNames(roles.stream().map(SysRole::getRoleName).toList());
        diff.setNewPermissions(added);
        diff.setMessage(added.isEmpty() ? "没有新增权限" : "将新增 " + added.size() + " 项权限");
        return diff;
    }

    @Override
    @Transactional
    public PermissionDiffVO grantRoles(Long id, List<Long> roleIds, LoginUser current) {
        PermissionDiffVO diff = previewGrantRoles(id, roleIds, current);
        List<Long> before = baseMapper.selectRoleIdsByUserId(id);
        userRoleMapper.delete(new QueryWrapper<SysUserRole>().eq("user_id", id));
        for (Long roleId : diff.getRoleIds()) {
            SysUserRole relation = new SysUserRole();
            relation.setUserId(id);
            relation.setRoleId(roleId);
            relation.setSourceType(1);
            relation.setGrantedBy(current.getUserId());
            relation.setCreatedAt(LocalDateTime.now());
            userRoleMapper.insert(relation);
        }
        log(current, 3, "权限管理", "分配角色", 1, id,
                idsJson("roleIds", before), idsJson("roleIds", diff.getRoleIds()), null);
        return diff;
    }

    @Override
    @Transactional
    public void saveUserPermissions(Long id, List<UserPermissionDTO> permissions, LoginUser current) {
        requireUser(id);
        checkTargetLevel(id, current);
        if (Objects.equals(id, current.getUserId())) {
            throw new ForbiddenException("不能修改自己的权限");
        }
        userPermissionMapper.delete(new QueryWrapper<SysUserPermission>().eq("user_id", id));
        for (UserPermissionDTO dto : permissions) {
            if (dto.getEffect() == null || (dto.getEffect() != 1 && dto.getEffect() != 2)) {
                throw new ServiceException("权限效果取值不正确");
            }
            SysUserPermission relation = new SysUserPermission();
            relation.setUserId(id);
            relation.setPermissionId(dto.getPermissionId());
            relation.setEffect(dto.getEffect());
            relation.setExpiresAt(dto.getExpiresAt());
            relation.setCreatedAt(LocalDateTime.now());
            relation.setCreatedBy(current.getUserId());
            userPermissionMapper.insert(relation);
        }
        log(current, 3, "权限管理", "用户权限微调", 1, id, null, null, null);
    }

    @Override
    public Set<String> getPermissionCodes(Long userId) {
        return new HashSet<>(baseMapper.selectPermissionCodes(userId));
    }

    @Override
    public LoginUser buildLoginUser(SysUser user) {
        List<SysRole> roles = roleMapper.selectRolesByUserId(user.getId());
        Integer dataScope = user.getDataScopeOverride();
        if (dataScope == null) {
            dataScope = roles.stream()
                    .map(SysRole::getDataScope)
                    .filter(Objects::nonNull)
                    .min(Comparator.naturalOrder())
                    .orElse(1);
        }
        Set<Long> customDeptIds = new HashSet<>();
        if (dataScope == 5) {
            userDeptScopeMapper.selectList(new QueryWrapper<SysUserDeptScope>()
                    .eq("user_id", user.getId()))
                    .forEach(item -> customDeptIds.add(item.getDeptId()));
            for (SysRole role : roles) {
                roleDeptMapper.selectList(new QueryWrapper<SysRoleDept>()
                                .eq("role_id", role.getId()))
                        .forEach(item -> customDeptIds.add(item.getDeptId()));
            }
        }
        return LoginUser.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .employeeId(user.getEmployeeId())
                .deptId(user.getDeptId())
                .dataScope(dataScope)
                .customDeptIds(customDeptIds)
                .permissions(getPermissionCodes(user.getId()))
                .build();
    }

    @Override
    public int maxRoleLevel(Long userId) {
        return roleMapper.selectRolesByUserId(userId).stream()
                .map(SysRole::getRoleLevel)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0);
    }

    @Override
    public UserInfoVO getUserInfo(Long id) {
        UserInfoVO info = new UserInfoVO();
        info.setUser(getUser(id));
        info.setRoles(getUserRoles(id));
        info.setPermissions(getPermissionCodes(id));
        return info;
    }

    @Override
    public List<RoleVO> getUserRoles(Long userId) {
        return roleMapper.selectRolesByUserId(userId).stream().map(role -> {
            RoleVO vo = new RoleVO();
            vo.setId(role.getId());
            vo.setRecordId(role.getRecordId());
            vo.setRoleCode(role.getRoleCode());
            vo.setRoleName(role.getRoleName());
            vo.setDescription(role.getDescription());
            vo.setRoleLevel(role.getRoleLevel());
            vo.setDataScope(role.getDataScope());
            vo.setStatus(role.getStatus());
            vo.setIsBuiltin(role.getIsBuiltin());
            vo.setSortOrder(role.getSortOrder());
            vo.setPermissionIds(roleMapper.selectPermissionIdsByRoleId(role.getId()));
            return vo;
        }).toList();
    }

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        return baseMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    @Transactional
    public UserVO register(RegisterDTO dto) {
        if (baseMapper.selectByUsername(dto.getUsername()) != null) {
            throw new ServiceException("用户名已存在");
        }
        checkDept(dto.getDeptId());
        SysUser user = new SysUser();
        user.setRecordId(RecordIdGenerator.generate("sys_user", dto.getUsername()));
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setDeptId(dto.getDeptId());
        user.setApplyReason(dto.getApplyReason());
        user.setStatus(0);
        user.setMustChangePassword(0);
        user.setLoginFailCount(0);
        save(user);
        log(null, 4, "用户管理", "注册申请", 1, user.getId(), null,
                "{\"username\":\"" + user.getUsername() + "\"}", null);
        return toVO(user);
    }

    @Override
    public void revokeTokens(Long userId) {
        tokenMapper.update(null, new LambdaUpdateWrapper<SysUserToken>()
                .eq(SysUserToken::getUserId, userId)
                .isNull(SysUserToken::getRevokedAt)
                .set(SysUserToken::getRevokedAt, LocalDateTime.now()));
    }

    private SysUser requireUser(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        return user;
    }

    private void checkDept(Long deptId) {
        if (deptId != null && deptMapper.selectById(deptId) == null) {
            throw new ServiceException("部门不存在");
        }
    }

    private void checkTargetLevel(Long targetUserId, LoginUser current) {
        int operatorLevel = maxRoleLevel(current.getUserId());
        int targetLevel = maxRoleLevel(targetUserId);
        if (targetLevel > operatorLevel) {
            throw new ForbiddenException("不能操作层级高于自己的用户");
        }
    }

    private boolean hasSuperAdminRole(Long userId) {
        return roleMapper.selectRolesByUserId(userId).stream()
                .anyMatch(role -> "SUPER_ADMIN".equals(role.getRoleCode())
                        || (role.getRoleLevel() != null && role.getRoleLevel() >= 99));
    }

    private Set<Long> effectivePermissionIds(Long userId) {
        Set<Long> ids = new HashSet<>();
        for (Long roleId : baseMapper.selectRoleIdsByUserId(userId)) {
            ids.addAll(roleMapper.selectPermissionIdsByRoleId(roleId));
        }
        ids.addAll(baseMapper.selectGrantedPermissionIds(userId));
        ids.removeAll(baseMapper.selectDeniedPermissionIds(userId));
        return ids;
    }

    private UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setRecordId(user.getRecordId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setEmployeeId(user.getEmployeeId());
        vo.setDeptId(user.getDeptId());
        if (user.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            vo.setDeptName(dept == null ? null : dept.getDeptName());
        }
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setStatus(user.getStatus());
        vo.setDataScopeOverride(user.getDataScopeOverride());
        vo.setMustChangePassword(user.getMustChangePassword());
        vo.setLastLoginAt(user.getLastLoginAt());
        vo.setCreatedAt(user.getCreatedAt());
        List<SysRole> roles = roleMapper.selectRolesByUserId(user.getId());
        vo.setRoleIds(roles.stream().map(SysRole::getId).toList());
        vo.setRoleNames(roles.stream().map(SysRole::getRoleName).toList());
        return vo;
    }

    private PermissionVO toPermissionVO(SysPermission permission) {
        PermissionVO vo = new PermissionVO();
        vo.setId(permission.getId());
        vo.setRecordId(permission.getRecordId());
        vo.setParentId(permission.getParentId());
        vo.setPermissionCode(permission.getPermissionCode());
        vo.setPermissionName(permission.getPermissionName());
        vo.setPermissionType(permission.getPermissionType());
        vo.setModule(permission.getModule());
        vo.setPath(permission.getPath());
        vo.setComponent(permission.getComponent());
        vo.setIcon(permission.getIcon());
        vo.setApiMethod(permission.getApiMethod());
        vo.setApiPath(permission.getApiPath());
        vo.setVisible(permission.getVisible());
        vo.setSortOrder(permission.getSortOrder());
        vo.setStatus(permission.getStatus());
        return vo;
    }

    private String idsJson(String key, List<Long> ids) {
        String values = ids == null ? "" : ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        return "{\"" + key + "\":[" + values + "]}";
    }

    private void log(LoginUser operator, int logType, String module, String action,
                     Integer targetType, Long targetId, String before, String after, String remark) {
        try {
            SysOperationLog log = new SysOperationLog();
            log.setLogType(logType);
            log.setUserId(operator == null ? null : operator.getUserId());
            log.setUsername(operator == null ? null : operator.getUsername());
            log.setModule(module);
            log.setAction(action);
            log.setTargetType(targetType);
            log.setTargetId(targetId);
            log.setBeforeData(before);
            log.setAfterData(after);
            log.setRequestParams(remark);
            log.setStatus(1);
            logMapper.insert(log);
        } catch (Exception ignored) {
            // 日志失败不影响业务
        }
    }
}
