package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.Permission;
import com.sistaaa.erp.mapper.PermissionMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IPermissionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 权限表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements IPermissionService {

    @Override
    public List<Permission> findAll() {
        return list();
    }

    @Override
    public boolean addPermission(Permission permission) {
        return save(permission);
    }

    @Override
    public boolean updatePermission(Permission permission) {
        if (permission.getPermissionId() == null) {
            throw new ServiceException("权限ID不能为空");
        }
        return updateById(permission);
    }

    @Override
    public boolean deletePermission(Integer id) {
        return removeById(id);
    }
}
