package com.sistaaa.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sistaaa.erp.common.RecordIdGenerator;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.system.dto.PermissionDTO;
import com.sistaaa.erp.system.dto.PermissionOrderDTO;
import com.sistaaa.erp.system.entity.SysPermission;
import com.sistaaa.erp.system.entity.SysRolePermission;
import com.sistaaa.erp.system.mapper.SysPermissionMapper;
import com.sistaaa.erp.system.mapper.SysRolePermissionMapper;
import com.sistaaa.erp.system.service.SysPermissionService;
import com.sistaaa.erp.system.vo.PermissionVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission>
        implements SysPermissionService {

    private final SysRolePermissionMapper rolePermissionMapper;

    public SysPermissionServiceImpl(SysRolePermissionMapper rolePermissionMapper) {
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @Override
    public List<PermissionVO> tree() {
        List<SysPermission> all = list(new QueryWrapper<SysPermission>()
                .orderByAsc("sort_order", "id"));
        Map<Long, PermissionVO> map = new LinkedHashMap<>();
        for (SysPermission permission : all) {
            map.put(permission.getId(), toVO(permission));
        }
        List<PermissionVO> roots = new ArrayList<>();
        for (PermissionVO vo : map.values()) {
            Long parentId = vo.getParentId();
            if (parentId == null || parentId == 0 || !map.containsKey(parentId)) {
                roots.add(vo);
            } else {
                PermissionVO parent = map.get(parentId);
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(vo);
            }
        }
        return roots;
    }

    @Override
    @Transactional
    public PermissionVO createPermission(PermissionDTO dto) {
        if (count(new QueryWrapper<SysPermission>().eq("permission_code", dto.getPermissionCode())) > 0) {
            throw new ServiceException("权限编码已存在");
        }
        checkParent(dto.getParentId());
        SysPermission permission = new SysPermission();
        permission.setRecordId(RecordIdGenerator.generate("sys_permission", dto.getPermissionCode()));
        apply(permission, dto);
        save(permission);
        return toVO(permission);
    }

    @Override
    @Transactional
    public PermissionVO updatePermission(Long id, PermissionDTO dto) {
        SysPermission permission = getById(id);
        if (permission == null) {
            throw new ServiceException("权限不存在");
        }
        if (!permission.getPermissionCode().equals(dto.getPermissionCode())
                && count(new QueryWrapper<SysPermission>().eq("permission_code", dto.getPermissionCode())) > 0) {
            throw new ServiceException("权限编码已存在");
        }
        if (dto.getParentId() != null && dto.getParentId().equals(id)) {
            throw new ServiceException("上级权限不能是自己");
        }
        checkParent(dto.getParentId());
        apply(permission, dto);
        updateById(permission);
        return toVO(permission);
    }

    @Override
    @Transactional
    public void deletePermission(Long id) {
        SysPermission permission = getById(id);
        if (permission == null) {
            throw new ServiceException("权限不存在");
        }
        if (count(new QueryWrapper<SysPermission>().eq("parent_id", id)) > 0) {
            throw new ServiceException("存在下级权限，不能删除");
        }
        if (rolePermissionMapper.selectCount(new QueryWrapper<SysRolePermission>()
                .eq("permission_id", id)) > 0) {
            throw new ServiceException("该权限已被角色引用，不能删除");
        }
        removeById(id);
    }

    private void checkParent(Long parentId) {
        if (parentId != null && parentId != 0 && getById(parentId) == null) {
            throw new ServiceException("上级权限不存在");
        }
    }

    @Override
    @Transactional
    public void reorder(List<PermissionOrderDTO> orders) {
        if (orders == null || orders.isEmpty()) {
            throw new ServiceException("排序数据不能为空");
        }
        for (PermissionOrderDTO dto : orders) {
            SysPermission permission = getById(dto.getId());
            if (permission == null) {
                continue;
            }
            permission.setParentId(dto.getParentId());
            permission.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
            updateById(permission);
        }
    }

    @Override
    @Transactional
    public void batchStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择权限项");
        }
        int value = status != null && status == 0 ? 0 : 1;
        for (Long id : ids) {
            SysPermission permission = getById(id);
            if (permission == null) {
                continue;
            }
            permission.setStatus(value);
            updateById(permission);
        }
    }

    private void apply(SysPermission permission, PermissionDTO dto) {
        permission.setParentId(dto.getParentId());
        permission.setPermissionCode(dto.getPermissionCode());
        permission.setPermissionName(dto.getPermissionName());
        permission.setPermissionType(dto.getPermissionType());
        permission.setModule(dto.getModule());
        permission.setPath(dto.getPath());
        permission.setComponent(dto.getComponent());
        permission.setIcon(dto.getIcon());
        permission.setApiMethod(dto.getApiMethod());
        permission.setApiPath(dto.getApiPath());
        permission.setVisible(dto.getVisible() == null ? 1 : dto.getVisible());
        permission.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        permission.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
    }

    private PermissionVO toVO(SysPermission permission) {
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
}
