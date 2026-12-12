package com.sistaaa.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sistaaa.erp.entity.Users;
import com.sistaaa.erp.mapper.UsersMapper;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.service.IUsersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 用户表（登录） 服务实现类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users> implements IUsersService {


    @Override
    public List<Users> findAll() {
        return list();
    }

    @Override
    public boolean addUsers(Users users) {
        return save(users);
    }

    @Override
    public boolean updateUsers(Users users) {
        if (users.getUserId() == null) {
            throw new ServiceException("用户ID不能为空");
        }
        return updateById(users);
    }

    @Override
    public boolean deleteUsers(Integer id) {
        return removeById(id);
    }
}
