package com.xunyue.hanyi.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT 认证过滤器。
 * <p>
 * 继承 {@link OncePerRequestFilter}，保证每个请求只执行一次。
 * 在 Spring Security 过滤器链中，于用户名密码认证之前运行：
 * 从请求头读取 token → 解析用户 → 写入 UserContextHolder 和 SecurityContext。
 * </p>
 * <p>
 * 白名单路径（如 /api/auth/login）即使无 token 也可访问；
 * 其他路径若 token 无效，Security 会返回 401 未授权。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;

    /**
     * 每个请求进入时执行：尝试从 Authorization 头解析 JWT 并建立登录态。
     *
     * @param request     HTTP 请求
     * @param response    HTTP 响应
     * @param filterChain 过滤器链，解析完成后继续向下传递
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        // 前端约定格式：Authorization: Bearer <token>
        if (header != null && header.startsWith("Bearer ")) {
            try {
                // 去掉 "Bearer " 前缀（7 个字符）后得到纯 token
                Claims claims = jwtUtil.parseToken(header.substring(7));
                String username = claims.get("username", String.class);
                String roleCode = claims.get("role", String.class);
                // JWT 中数字可能被存为 Integer，统一转为 Long
                Long userId = ((Number) claims.get("userId")).longValue();

                // 存入 ThreadLocal，业务代码通过 UserContextHolder 获取当前用户
                UserContext ctx = new UserContext();
                ctx.setUserId(userId);
                ctx.setUsername(username);
                ctx.setRoleCode(roleCode);
                UserContextHolder.set(ctx);

                // 同时写入 Spring Security 上下文，供框架做 authenticated() 等判断
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + roleCode))
                        );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception ignored) {
                // token 无效、过期或格式错误：清空登录状态，后续需登录的接口会被拦截
                SecurityContextHolder.clearContext();
            }
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            // 请求结束后必须清理，避免 Tomcat 线程复用时读到上一个用户的数据
            UserContextHolder.clear();
            SecurityContextHolder.clearContext();
        }
    }
}
