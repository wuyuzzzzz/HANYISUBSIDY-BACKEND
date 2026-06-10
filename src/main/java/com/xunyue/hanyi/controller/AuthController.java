package com.xunyue.hanyi.controller;

import com.xunyue.hanyi.common.Result;
import com.xunyue.hanyi.dto.LoginRequest;
import com.xunyue.hanyi.dto.LoginResponse;
import com.xunyue.hanyi.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证相关 REST 接口。
 * <p>
 * 路径前缀：{@code /api/auth}。已在 SecurityConfig 中配置为无需 JWT 即可访问。
 * 当前仅提供登录；登出由前端清除 token 即可（无服务端 Session）。
 * </p>
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    /**
     * 用户名密码登录。
     *
     * @param req 登录表单，username、password 必填
     * @return 成功时含 JWT token 及用户、角色信息
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(authService.login(req));
    }
}
