package com.sistaaa.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sistaaa.erp.entity.Users;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户表（登录） Mapper 接口
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Mapper
public interface UsersMapper extends BaseMapper<Users> {

}
