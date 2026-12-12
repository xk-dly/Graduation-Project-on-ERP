package com.sistaaa.erp.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sistaaa.erp.exception.UnauthorizedException;
import com.sistaaa.erp.system.entity.SysOperationLog;
import com.sistaaa.erp.system.entity.SysUser;
import com.sistaaa.erp.system.entity.SysUserToken;
import com.sistaaa.erp.system.mapper.SysOperationLogMapper;
import com.sistaaa.erp.system.mapper.SysUserMapper;
import com.sistaaa.erp.system.mapper.SysUserTokenMapper;
import com.sistaaa.erp.system.service.SysUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Set;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final SysUserTokenMapper tokenMapper;
    private final SysUserMapper userMapper;
    private final SysUserService userService;
    private final SysOperationLogMapper operationLogMapper;

    public AuthInterceptor(JwtUtil jwtUtil,
                           SysUserTokenMapper tokenMapper,
                           SysUserMapper userMapper,
                           SysUserService userService,
                           SysOperationLogMapper operationLogMapper) {
        this.jwtUtil = jwtUtil;
        this.tokenMapper = tokenMapper;
        this.userMapper = userMapper;
        this.userService = userService;
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String authorization = request.getHeader("Authorization");
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            writeJson(response, 401, 401, "未登录或登录已过期");
            return false;
        }
        String token = authorization.substring("Bearer ".length()).trim();
        JwtPayload payload;
        try {
            payload = jwtUtil.parse(token);
        } catch (UnauthorizedException e) {
            writeJson(response, 401, 401, e.getMessage());
            return false;
        }

        SysUserToken tokenRecord = tokenMapper.selectOne(new LambdaQueryWrapper<SysUserToken>()
                .eq(SysUserToken::getTokenId, payload.getJti())
                .eq(SysUserToken::getTokenType, 1)
                .isNull(SysUserToken::getRevokedAt)
                .last("LIMIT 1"));
        if (tokenRecord == null || tokenRecord.getExpiresAt().isBefore(LocalDateTime.now())) {
            writeJson(response, 401, 401, "登录状态已失效，请重新登录");
            return false;
        }

        SysUser user = userMapper.selectById(payload.getUserId());
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            writeJson(response, 401, 401, "账号不存在或已被停用");
            return false;
        }

        LoginUser loginUser = userService.buildLoginUser(user);
        LoginUserContext.set(loginUser);

        if (handler instanceof HandlerMethod handlerMethod) {
            RequiresPermission required = handlerMethod.getMethodAnnotation(RequiresPermission.class);
            if (required == null) {
                required = handlerMethod.getBeanType().getAnnotation(RequiresPermission.class);
            }
            if (required != null) {
                Set<String> owned = loginUser.getPermissions();
                boolean allowed = required.requireAll()
                        ? owned.containsAll(Arrays.asList(required.value()))
                        : Arrays.stream(required.value()).anyMatch(owned::contains);
                if (!allowed) {
                    logForbidden(request, loginUser);
                    writeJson(response, 403, 403, "没有访问权限");
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,
                                @NonNull HttpServletResponse response,
                                @NonNull Object handler, Exception ex) {
        LoginUserContext.clear();
    }

    private void logForbidden(HttpServletRequest request, LoginUser user) {
        try {
            SysOperationLog log = new SysOperationLog();
            log.setLogType(5);
            log.setUserId(user.getUserId());
            log.setUsername(user.getUsername());
            log.setModule("鉴权");
            log.setAction("非法访问");
            log.setRequestMethod(request.getMethod());
            log.setRequestUri(request.getRequestURI());
            log.setStatus(0);
            log.setErrorMsg("没有访问权限");
            log.setIp(request.getRemoteAddr());
            log.setUserAgent(request.getHeader("User-Agent"));
            operationLogMapper.insert(log);
        } catch (Exception ignored) {
            // 日志失败不影响主流程
        }
    }

    private void writeJson(HttpServletResponse response, int httpStatus, int code, String message)
            throws IOException {
        response.setStatus(httpStatus);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"msg\":\"" + escape(message) + "\",\"data\":null}");
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
