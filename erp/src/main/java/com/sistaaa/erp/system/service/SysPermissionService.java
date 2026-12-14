package com.sistaaa.erp.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sistaaa.erp.system.dto.PermissionDTO;
import com.sistaaa.erp.system.dto.PermissionOrderDTO;
import com.sistaaa.erp.system.entity.SysPermission;
import com.sistaaa.erp.system.vo.PermissionVO;

import java.util.List;

public interface SysPermissionService extends IService<SysPermission> {

    List<PermissionVO> tree();

    PermissionVO createPermission(PermissionDTO dto);

    PermissionVO updatePermission(Long id, PermissionDTO dto);

    void deletePermission(Long id);

    void reorder(java.util.List<PermissionOrderDTO> orders);

    void batchStatus(java.util.List<Long> ids, Integer status);
}
