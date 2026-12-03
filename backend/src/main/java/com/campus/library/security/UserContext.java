package com.campus.library.security;

import com.campus.library.common.BizException;

/**
 * 登录用户上下文，基于 ThreadLocal 保存请求级用户信息。
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(401, "登录已失效，请重新登录");
        }
        return user;
    }

    public static Long currentUserId() {
        return require().getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
