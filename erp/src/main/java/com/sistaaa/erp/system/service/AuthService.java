package com.sistaaa.erp.system.service;

import com.sistaaa.erp.system.dto.ChangePasswordDTO;
import com.sistaaa.erp.system.dto.LoginDTO;
import com.sistaaa.erp.system.dto.RefreshTokenDTO;
import com.sistaaa.erp.system.dto.RegisterDTO;
import com.sistaaa.erp.system.vo.LoginVO;
import com.sistaaa.erp.system.vo.MenuVO;
import com.sistaaa.erp.system.vo.UserInfoVO;
import com.sistaaa.erp.system.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

public interface AuthService {

    LoginVO login(LoginDTO dto, HttpServletRequest request);

    LoginVO refresh(RefreshTokenDTO dto, HttpServletRequest request);

    void logout();

    UserInfoVO me();

    List<MenuVO> menus();

    void changePassword(ChangePasswordDTO dto);

    UserVO register(RegisterDTO dto);
}
