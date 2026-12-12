package com.sistaaa.erp.system.controller;

import com.sistaaa.erp.system.dto.ChangePasswordDTO;
import com.sistaaa.erp.system.dto.LoginDTO;
import com.sistaaa.erp.system.dto.RefreshTokenDTO;
import com.sistaaa.erp.system.dto.RegisterDTO;
import com.sistaaa.erp.system.service.AuthService;
import com.sistaaa.erp.system.vo.LoginVO;
import com.sistaaa.erp.system.vo.MenuVO;
import com.sistaaa.erp.system.vo.UserInfoVO;
import com.sistaaa.erp.system.vo.UserVO;
import com.sistaaa.erp.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        return Result.success(authService.login(dto, request));
    }

    @PostMapping("/refresh")
    public Result<LoginVO> refresh(@Valid @RequestBody RefreshTokenDTO dto, HttpServletRequest request) {
        return Result.success(authService.refresh(dto, request));
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success(authService.register(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @GetMapping("/me")
    public Result<UserInfoVO> me() {
        return Result.success(authService.me());
    }

    @GetMapping("/menus")
    public Result<List<MenuVO>> menus() {
        return Result.success(authService.menus());
    }

    @PostMapping("/change-password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        authService.changePassword(dto);
        return Result.success();
    }
}
