package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Permission;
import com.sistaaa.erp.entity.Permission;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 权限表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IPermissionService extends IService<Permission> {

    List<Permission> findAll();

    boolean addPermission(Permission Permission);

    boolean updatePermission(Permission Permission);

    boolean deletePermission(Integer id);
}
