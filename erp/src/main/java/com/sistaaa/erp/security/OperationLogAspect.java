package com.sistaaa.erp.security;

import com.sistaaa.erp.system.entity.SysOperationLog;
import com.sistaaa.erp.system.mapper.SysOperationLogMapper;
import com.sistaaa.erp.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Aspect
@Component
public class OperationLogAspect {

    private final SysOperationLogMapper operationLogMapper;

    public OperationLogAspect(SysOperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable e) {
            error = e;
            throw e;
        } finally {
            try {
                saveLog(joinPoint, opLog, result, error, System.currentTimeMillis() - start);
            } catch (Exception ignored) {
                // 日志失败不影响业务
            }
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, OperationLog opLog,
                         Object result, Throwable error, long duration) {
        LoginUser user = LoginUserContext.get();
        HttpServletRequest request = currentRequest();
        SysOperationLog log = new SysOperationLog();
        log.setLogType(opLog.logType());
        log.setUserId(user == null ? null : user.getUserId());
        log.setUsername(user == null ? null : user.getUsername());
        log.setModule(opLog.module());
        log.setAction(opLog.action());
        if (request != null) {
            log.setRequestMethod(request.getMethod());
            log.setRequestUri(request.getRequestURI());
            log.setIp(request.getRemoteAddr());
            log.setUserAgent(request.getHeader("User-Agent"));
        }
        if (opLog.saveParams()) {
            log.setRequestParams(truncate(sanitize(Arrays.deepToString(joinPoint.getArgs())), 2000));
        }
        if (result instanceof Result<?> r) {
            log.setResponseCode(r.getCode());
        }
        log.setStatus(error == null ? 1 : 0);
        if (error != null) {
            log.setErrorMsg(truncate(error.getMessage(), 1000));
        }
        log.setDurationMs(duration);
        operationLogMapper.insert(log);
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String sanitize(String value) {
        if (value == null) {
            return null;
        }
        return value.replaceAll(
                "(?i)(\"?(?:password|oldPassword|newPassword|passwordHash|password_hash)\"?\\s*[=:]\\s*)(\"[^\"]*\"|[^,)\\]}]+)",
                "$1\"***\"");
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
