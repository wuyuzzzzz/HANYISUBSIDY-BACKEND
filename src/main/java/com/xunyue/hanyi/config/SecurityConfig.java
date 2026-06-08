package com.xunyue.hanyi.config;

import com.xunyue.hanyi.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security 安全配置。
 * <p>
 * 本系统采用 JWT 无状态认证：不创建 HttpSession，每次请求靠 Header 中的 token 识别用户。
 * 登录接口、公共接口、H2 控制台无需 token；其余 /api/** 接口需携带有效 JWT。
 * </p>
 * <p>
 * 同时配置 CORS 跨域，允许 Vue 前端开发服务器（如 localhost:5173）调用后端 API。
 * </p>
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthFilter jwtAuthFilter;

    /**
     * 配置 HTTP 安全策略：关闭 CSRF、启用 CORS、注册 JWT 过滤器、定义路径权限。
     *
     * @param http HttpSecurity 构建器
     * @return 组装好的安全过滤器链
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .cors(c -> c.configurationSource(corsConfigurationSource()))
                // 不使用 Session，完全依赖 JWT，适合前后端分离
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 登录、公共接口、H2 数据库控制台无需登录
                        .requestMatchers("/api/auth/**", "/api/common/**", "/h2-console/**").permitAll()
                        // 浏览器预检 OPTIONS 请求直接放行
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().authenticated()
                )
                // H2 控制台需 iframe 同源，否则页面无法加载
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                // JWT 过滤器放在 UsernamePasswordAuthenticationFilter 之前执行
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * 密码加密器 Bean，AuthService 登录校验、DataInitializer 初始化密码时使用。
     * BCrypt 每次加密结果不同，但 matches 可正确比对明文与密文。
     *
     * @return BCrypt 密码编码器实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 跨域（CORS）配置，允许前端从不同端口访问后端 API。
     *
     * @return 注册到 /** 路径的 CORS 配置源
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
