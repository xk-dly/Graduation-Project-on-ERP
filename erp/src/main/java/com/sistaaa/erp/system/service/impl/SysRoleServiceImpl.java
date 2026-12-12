package com.sistaaa.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ForbiddenException;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.system.dto.RoleDTO;
import com.sistaaa.erp.system.entity.SysOperationLog;
import com.sistaaa.erp.system.entity.SysPermission;
import com.sistaaa.erp.system.entity.SysRole;
import com.sistaaa.erp.system.entity.SysRolePermission;
import com.sistaaa.erp.system.entity.SysUserRole;
import com.sistaaa.erp.system.mapper.SysOperationLogMapper;
import com.sistaaa.erp.system.mapper.SysPermissionMapper;
import com.sistaaa.erp.system.mapper.SysRoleMapper;
import com.sistaaa.erp.system.mapper.SysRolePermissionMapper;
import com.sistaaa.erp.system.mapper.SysUserMapper;
import com.sistaaa.erp.system.mapper.SysUserRoleMapper;
import com.sistaaa.erp.system.service.SysRoleService;
import com.sistaaa.erp.system.vo.RoleVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysUserMapper userMapper;
    private final SysOperationLogMapper logMapper;

    public SysRoleServiceImpl(SysRolePermissionMapper rolePermissionMapper,
                              SysUserRoleMapper userRoleMapper,
                              SysPermissionMapper permissionMapper,
                              SysUserMapper userMapper,
                              SysOperationLogMapper logMapper) {
        this.rolePermissionMapper = rolePermissionMapper;
        this.userRoleMapper = userRoleMapper;
        this.permissionMapper = permissionMapper;
        this.userMapper = userMapper;
        this.logMapper = logMapper;
    }

    @Override
    public List<RoleVO> listRoles() {
        return list(new QueryWrapper<SysRole>().orderByAsc("sort_order", "id"))
                .stream().map(this::toVO).toList();
    }

    @Override
    public RoleVO getRole(Long id) {
        SysRole role = getById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        return toVO(role);
    }

    @Override
    @Transactional
    public RoleVO createRole(RoleDTO dto, LoginUser current) {
        if (count(new QueryWrapper<SysRole>().eq("role_code", dto.getRoleCode())) > 0) {
            throw new ServiceException("角色编码已存在");
        }
        checkRoleLevel(dto.getRoleLevel(), current);
        SysRole role = new SysRole();
        role.setRecordId(RecordIdGenerator.generate("sys_role", dto.getRoleCode()));
        apply(role, dto);
        role.setIsBuiltin(0);
        save(role);
        if (dto.getPermissionIds() != null && !dto.getPermissionIds().isEmpty()) {
            assignPermissions(role.getId(), dto.getPermissionIds(), current);
        }
        log(current, "新增角色", role.getId(), null);
        return toVO(role);
    }

    @Override
    @Transactional
    public RoleVO updateRole(Long id, RoleDTO dto, LoginUser current) {
        SysRole role = getById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        checkRoleLevel(role.getRoleLevel(), current);
        checkRoleLevel(dto.getRoleLevel(), current);
        if (!role.getRoleCode().equals(dto.getRoleCode())
                && count(new QueryWrapper<SysRole>().eq("role_code", dto.getRoleCode())) > 0) {
            throw new ServiceException("角色编码已存在");
        }
        apply(role, dto);
        updateById(role);
        if (dto.getPermissionIds() != null) {
            assignPermissions(id, dto.getPermissionIds(), current);
        }
        log(current, "编辑角色", id, null);
        return toVO(role);
    }

    @Override
    @Transactional
    public void deleteRole(Long id, LoginUser current) {
        SysRole role = getById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        if (role.getIsBuiltin() != null && role.getIsBuiltin() == 1) {
            throw new ForbiddenException("内置角色不能删除");
        }
        checkRoleLevel(role.getRoleLevel(), current);
        if (userRoleMapper.selectCount(new QueryWrapper<SysUserRole>().eq("role_id", id)) > 0) {
            throw new ServiceException("该角色已分配给用户，不能删除");
        }
        rolePermissionMapper.delete(new QueryWrapper<SysRolePermission>().eq("role_id", id));
        removeById(id);
        log(current, "删除角色", id, null);
    }

    @Override
    @Transactional
    public void assignPermissions(Long id, List<Long> permissionIds, LoginUser current) {
        SysRole role = getById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        checkRoleLevel(role.getRoleLevel(), current);
        List<Long> ids = permissionIds == null ? List.of() : permissionIds.stream().distinct().toList();
        if (!ids.isEmpty()) {
            List<SysPermission> permissions = permissionMapper.selectBatchIds(ids);
            if (permissions.size() != ids.size()) {
                throw new ServiceException("部分权限不存在");
            }
            Set<String> owned = new HashSet<>(userMapper.selectPermissionCodes(current.getUserId()));
            for (SysPermission permission : permissions) {
                if (!owned.contains(permission.getPermissionCode())) {
                    throw new ForbiddenException("不能授予自己没有的权限");
                }
            }
        }
        rolePermissionMapper.delete(new QueryWrapper<SysRolePermission>().eq("role_id", id));
        for (Long permissionId : ids) {
            SysRolePermission relation = new SysRolePermission();
            relation.setRoleId(id);
            relation.setPermissionId(permissionId);
            relation.setCreatedAt(LocalDateTime.now());
            relation.setCreatedBy(current.getUserId());
            rolePermissionMapper.insert(relation);
        }
        log(current, "角色授权", id, null);
    }

    private void apply(SysRole role, RoleDTO dto) {
        role.setRoleCode(dto.getRoleCode());
        role.setRoleName(dto.getRoleName());
        role.setDescription(dto.getDescription());
        role.setRoleLevel(dto.getRoleLevel());
        role.setDataScope(dto.getDataScope());
        role.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        role.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
    }

    private void checkRoleLevel(Integer roleLevel, LoginUser current) {
        if (roleLevel == null) {
            return;
        }
        int operatorLevel = baseMapper.selectRolesByUserId(current.getUserId()).stream()
                .map(SysRole::getRoleLevel)
                .filter(java.util.Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0);
        if (roleLevel > operatorLevel) {
            throw new ForbiddenException("不能操作层级高于自己的角色");
        }
    }

    private RoleVO toVO(SysRole role) {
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
        vo.setPermissionIds(baseMapper.selectPermissionIdsByRoleId(role.getId()));
        return vo;
    }

    private void log(LoginUser operator, String action, Long targetId, String remark) {
        try {
            SysOperationLog log = new SysOperationLog();
            log.setLogType(3);
            log.setUserId(operator == null ? null : operator.getUserId());
            log.setUsername(operator == null ? null : operator.getUsername());
            log.setModule("权限管理");
            log.setAction(action);
            log.setTargetType(2);
            log.setTargetId(targetId);
            log.setRequestParams(remark);
            log.setStatus(1);
            logMapper.insert(log);
        } catch (Exception ignored) {
            // 日志失败不影响业务
        }
    }
}
