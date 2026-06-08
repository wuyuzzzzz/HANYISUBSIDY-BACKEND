package com.xunyue.hanyi.security;

import lombok.Data;

/**
 * 当前登录用户的基本信息载体。
 * <p>
 * 由 {@link JwtAuthFilter} 从 JWT 中解析后填充，存入 {@link UserContextHolder}，
 * 业务层通过 {@code UserContextHolder.get()} 获取，用于判断角色、取当前用户 ID 等。
 * </p>
 */
@Data
public class UserContext {
    /** 用户主键，对应 sys_user.user_id */
    private Long userId;
    /** 登录账号 */
    private String username;
    /** 角色编码：STUDENT（学生）、COUNSELOR（辅导员）、ADMIN（管理员） */
    private String roleCode;
}
