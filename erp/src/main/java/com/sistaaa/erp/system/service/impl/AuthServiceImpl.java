package com.sistaaa.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sistaaa.erp.common.TokenHashUtil;
import com.sistaaa.erp.exception.ServiceException;
import com.sistaaa.erp.exception.UnauthorizedException;
import com.sistaaa.erp.security.JwtUtil;
import com.sistaaa.erp.security.LoginUser;
import com.sistaaa.erp.security.LoginUserContext;
import com.sistaaa.erp.system.dto.ChangePasswordDTO;
import com.sistaaa.erp.system.dto.LoginDTO;
import com.sistaaa.erp.system.dto.RefreshTokenDTO;
import com.sistaaa.erp.system.dto.RegisterDTO;
import com.sistaaa.erp.system.entity.SysOperationLog;
import com.sistaaa.erp.system.entity.SysPermission;
import com.sistaaa.erp.system.entity.SysUser;
import com.sistaaa.erp.system.entity.SysUserToken;
import com.sistaaa.erp.system.mapper.SysOperationLogMapper;
import com.sistaaa.erp.system.mapper.SysUserMapper;
import com.sistaaa.erp.system.mapper.SysUserTokenMapper;
import com.sistaaa.erp.system.service.AuthService;
import com.sistaaa.erp.system.service.SysUserService;
import com.sistaaa.erp.system.vo.LoginVO;
import com.sistaaa.erp.system.vo.MenuVO;
import com.sistaaa.erp.system.vo.UserInfoVO;
import com.sistaaa.erp.system.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysUserTokenMapper tokenMapper;
    private final SysUserService userService;
    private final SysOperationLogMapper logMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(SysUserMapper userMapper,
                           SysUserTokenMapper tokenMapper,
                           SysUserService userService,
                           SysOperationLogMapper logMapper,
                           JwtUtil jwtUtil,
                           PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.tokenMapper = tokenMapper;
        this.userService = userService;
        this.logMapper = logMapper;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public LoginVO login(LoginDTO dto, HttpServletRequest request) {
        SysUser user = userMapper.selectByUsername(dto.getUsername());
        if (user == null) {
            logLogin(dto.getUsername(), null, false, "用户不存在", request);
            throw new ServiceException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            String message = switch (user.getStatus() == null ? -1 : user.getStatus()) {
                case 0 -> "账号待审核";
                case 2 -> "账号已停用";
                case 3 -> "账号审核未通过";
                default -> "账号状态异常";
            };
            logLogin(dto.getUsername(), user.getId(), false, message, request);
            throw new ServiceException(message);
        }
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            logLogin(dto.getUsername(), user.getId(), false, "账号已锁定", request);
            throw new ServiceException("账号已锁定，请稍后再试");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            int fails = (user.getLoginFailCount() == null ? 0 : user.getLoginFailCount()) + 1;
            user.setLoginFailCount(fails);
            if (fails >= 5) {
                user.setLockedUntil(LocalDateTime.now().plusMinutes(15));
            }
            userMapper.updateById(user);
            logLogin(dto.getUsername(), user.getId(), false, "密码错误", request);
            throw new ServiceException("用户名或密码错误");
        }

        user.setLoginFailCount(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);

        LoginVO loginVO = issueTokens(user, request);
        logLogin(user.getUsername(), user.getId(), true, "登录成功", request);
        return loginVO;
    }

    @Override
    @Transactional
    public LoginVO refresh(RefreshTokenDTO dto, HttpServletRequest request) {
        String hash = TokenHashUtil.sha256(dto.getRefreshToken());
        SysUserToken token = tokenMapper.selectOne(new LambdaQueryWrapper<SysUserToken>()
                .eq(SysUserToken::getTokenHash, hash)
                .eq(SysUserToken::getTokenType, 2)
                .isNull(SysUserToken::getRevokedAt)
                .last("LIMIT 1"));
        if (token == null || token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("refresh token 已失效，请重新登录");
        }
        SysUser user = userMapper.selectById(token.getUserId());
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new UnauthorizedException("账号不存在或已停用");
        }
        token.setRevokedAt(LocalDateTime.now());
        tokenMapper.updateById(token);
        return issueTokens(user, request);
    }

    @Override
    @Transactional
    public void logout() {
        LoginUser current = LoginUserContext.getOrThrow();
        userService.revokeTokens(current.getUserId());
        logLogin(current.getUsername(), current.getUserId(), true, "退出登录", currentRequest());
    }

    @Override
    public UserInfoVO me() {
        LoginUser current = LoginUserContext.getOrThrow();
        return userService.getUserInfo(current.getUserId());
    }

    @Override
    public List<MenuVO> menus() {
        LoginUser current = LoginUserContext.getOrThrow();
        List<SysPermission> permissions = userMapper.selectMenusByUserId(current.getUserId());
        Map<Long, MenuVO> map = new LinkedHashMap<>();
        for (SysPermission permission : permissions) {
            map.put(permission.getId(), toMenuVO(permission));
        }
        List<MenuVO> roots = new ArrayList<>();
        for (MenuVO vo : map.values()) {
            Long parentId = vo.getParentId();
            if (parentId == null || parentId == 0 || !map.containsKey(parentId)) {
                roots.add(vo);
            } else {
                MenuVO parent = map.get(parentId);
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(vo);
            }
        }
        return roots;
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordDTO dto) {
        LoginUser current = LoginUserContext.getOrThrow();
        SysUser user = userMapper.selectById(current.getUserId());
        if (user == null) {
            throw new UnauthorizedException("用户不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPasswordHash())) {
            throw new ServiceException("原密码不正确");
        }
        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        user.setMustChangePassword(0);
        user.setPasswordUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        userService.revokeTokens(user.getId());
        logLogin(user.getUsername(), user.getId(), true, "修改密码", currentRequest());
    }

    @Override
    @Transactional
    public UserVO register(RegisterDTO dto) {
        return userService.register(dto);
    }

    private LoginVO issueTokens(SysUser user, HttpServletRequest request) {
        LocalDateTime now = LocalDateTime.now();
        String accessJti = UUID.randomUUID().toString();
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), accessJti);
        String refreshToken = TokenHashUtil.randomToken();
        String refreshJti = UUID.randomUUID().toString();
        String ip = request == null ? null : request.getRemoteAddr();
        String userAgent = request == null ? null : request.getHeader("User-Agent");

        saveToken(user.getId(), accessJti, 1, accessToken,
                now, now.plusSeconds(jwtUtil.getAccessTokenSeconds()), ip, userAgent);
        saveToken(user.getId(), refreshJti, 2, refreshToken,
                now, now.plusSeconds(jwtUtil.getRefreshTokenSeconds()), ip, userAgent);

        LoginVO vo = new LoginVO();
        vo.setAccessToken(accessToken);
        vo.setRefreshToken(refreshToken);
        vo.setExpiresIn(jwtUtil.getAccessTokenSeconds());
        vo.setUser(userService.getUser(user.getId()));
        return vo;
    }

    private void saveToken(Long userId, String tokenId, int type, String rawToken,
                           LocalDateTime issuedAt, LocalDateTime expiresAt,
                           String ip, String userAgent) {
        SysUserToken token = new SysUserToken();
        token.setTokenId(tokenId);
        token.setUserId(userId);
        token.setTokenType(type);
        token.setTokenHash(TokenHashUtil.sha256(rawToken));
        token.setIssuedAt(issuedAt);
        token.setExpiresAt(expiresAt);
        token.setIp(ip);
        token.setUserAgent(userAgent);
        tokenMapper.insert(token);
    }

    private MenuVO toMenuVO(SysPermission permission) {
        MenuVO vo = new MenuVO();
        vo.setId(permission.getId());
        vo.setRecordId(permission.getRecordId());
        vo.setParentId(permission.getParentId());
        vo.setPermissionCode(permission.getPermissionCode());
        vo.setPermissionName(permission.getPermissionName());
        vo.setPermissionType(permission.getPermissionType());
        vo.setPath(permission.getPath());
        vo.setComponent(permission.getComponent());
        vo.setIcon(permission.getIcon());
        vo.setVisible(permission.getVisible());
        vo.setSortOrder(permission.getSortOrder());
        return vo;
    }

    private void logLogin(String username, Long userId, boolean success, String message,
                          HttpServletRequest request) {
        try {
            SysOperationLog log = new SysOperationLog();
            log.setLogType("退出登录".equals(message) ? 2 : 1);
            log.setUserId(userId);
            log.setUsername(username);
            log.setModule("系统管理");
            log.setAction(message);
            log.setStatus(success ? 1 : 0);
            log.setErrorMsg(success ? null : message);
            if (request != null) {
                log.setIp(request.getRemoteAddr());
                log.setUserAgent(request.getHeader("User-Agent"));
            }
            logMapper.insert(log);
        } catch (Exception ignored) {
            // 日志失败不影响登录
        }
    }

    private HttpServletRequest currentRequest() {
        if (org.springframework.web.context.request.RequestContextHolder
                .getRequestAttributes() instanceof org.springframework.web.context.request.ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }
}
