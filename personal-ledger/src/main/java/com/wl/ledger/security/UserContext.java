package com.wl.ledger.security;

public final class UserContext {

    private static final ThreadLocal<LoginUser> CURRENT = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        CURRENT.set(user);
    }

    public static LoginUser get() {
        return CURRENT.get();
    }

    public static Long userId() {
        LoginUser user = CURRENT.get();
        if (user == null) {
            throw new IllegalStateException("未登录");
        }
        return user.id();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
