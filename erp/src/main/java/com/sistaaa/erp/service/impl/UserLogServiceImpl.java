package com.sistaaa.erp.service.impl;

import com.sistaaa.erp.entity.UserLog;
import com.sistaaa.erp.mapper.UserLogMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IUserLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 用户日志表 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class UserLogServiceImpl extends ServiceImpl<UserLogMapper, UserLog> implements IUserLogService {

    @Override
    public List<UserLog> findAll() {
        return list();
    }

    @Override
    public boolean addUserLog(UserLog userLog) {
        return save(userLog);
    }

    @Override
    public boolean updateUserLog(UserLog userLog) {
        if (userLog.getLogId() == null) {
            throw new ServiceException("用户日志ID不能为空");
        }
        return updateById(userLog);
    }

    @Override
    public boolean deleteUserLog(Integer id) {
        return removeById(id);
    }
}
