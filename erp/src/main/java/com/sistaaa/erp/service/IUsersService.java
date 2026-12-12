package com.sistaaa.erp.service;

import com.sistaaa.erp.entity.Users;
import com.sistaaa.erp.entity.Users;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 用户表（登录） 服务类
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
public interface IUsersService extends IService<Users> {

    List<Users> findAll();

    boolean addUsers(Users users);

    boolean updateUsers(Users users);

    boolean deleteUsers(Integer id);

}
