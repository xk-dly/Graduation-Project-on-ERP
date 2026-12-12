package com.sistaaa.erp.security;

import com.sistaaa.erp.exception.UnauthorizedException;

public final class LoginUserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private LoginUserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser getOrThrow() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new UnauthorizedException("未登录");
        }
        return user;
    }

    public static Long getUserIdOrNull() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getUserId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
