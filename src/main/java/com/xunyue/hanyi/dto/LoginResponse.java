package com.xunyue.hanyi.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 登录成功后的响应数据。
 * <p>
 * 前端收到后应保存 token（通常 localStorage），
 * 并在后续请求的 Header 中设置 {@code Authorization: Bearer <token>}。
 * roleCode 用于前端路由跳转（学生端/辅导员端/管理端）。
 * </p>
 */
@Data
@Builder
public class LoginResponse {
    /** JWT 令牌，后续请求放在 Authorization 请求头 */
    private String token;
    /** 用户主键 */
    private Long userId;
    /** 登录账号 */
    private String username;
    /** 真实姓名 */
    private String realName;
    /** 角色编码：STUDENT、COUNSELOR、ADMIN */
    private String roleCode;
    /** 角色中文名，如「学生」 */
    private String roleName;
}
