package com.xunyue.hanyi.security;

/**
 * 当前登录用户的线程级存储（ThreadLocal）。
 * <p>
 * 每个 HTTP 请求在独立线程中处理，过滤器解析 JWT 后把用户信息存入此处，
 * Service 层可直接 {@link #get()} 获取，无需层层传递参数。
 * 请求结束必须在 finally 中 {@link #clear()}，避免线程池复用时串数据。
 * </p>
 */
public final class UserContextHolder {
    /** 当前线程绑定的用户上下文，无登录时为 null */
    private static final ThreadLocal<UserContext> CONTEXT = new ThreadLocal<>();

    /**
     * 将解析出的用户信息绑定到当前请求线程。
     *
     * @param ctx 用户上下文，由 JwtAuthFilter 填充
     */
    public static void set(UserContext ctx) {
        CONTEXT.set(ctx);
    }

    /**
     * 获取当前请求线程中的登录用户信息。
     *
     * @return 已登录用户的上下文；未携带有效 token 时为 null
     */
    public static UserContext get() {
        return CONTEXT.get();
    }

    /**
     * 清除当前线程的用户上下文，防止内存泄漏和数据串用。
     */
    public static void clear() {
        CONTEXT.remove();
    }

    /** 工具类禁止实例化 */
    private UserContextHolder() {}
}
