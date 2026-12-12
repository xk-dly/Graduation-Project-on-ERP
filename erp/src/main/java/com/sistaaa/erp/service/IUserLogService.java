package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.UserLog;
import com.sistaaa.erp.entity.UserLog;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 用户日志表 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IUserLogService extends IService<UserLog> {

    List<UserLog> findAll();

    boolean addUserLog(UserLog userLog);

    boolean updateUserLog(UserLog userLog);

    boolean deleteUserLog(Integer id);
}
