package com.sistaaa.erp.controller;


import com.sistaaa.erp.service.IUsersService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 用户表（登录） 前端控制器
 * </p>
 *
 * @author admin
 * @since 2026-04-19
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UsersController {

    @Autowired
    IUsersService usersService;



}
