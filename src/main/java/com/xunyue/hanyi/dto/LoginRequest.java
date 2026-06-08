package com.xunyue.hanyi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录请求参数。
 * <p>
 * 对应 POST /api/auth/login 的请求体。
 * username、password 由 {@code @NotBlank} 校验，为空时返回 400 及提示信息。
 * </p>
 */
@Data
public class LoginRequest {
    /** 登录账号，不能为空 */
    @NotBlank(message = "用户名不能为空")
    private String username;
    /** 登录密码（明文，服务端用 BCrypt 与库中密文比对），不能为空 */
    @NotBlank(message = "密码不能为空")
    private String password;
}
