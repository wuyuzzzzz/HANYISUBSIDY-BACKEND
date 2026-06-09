package com.xunyue.hanyi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xunyue.hanyi.dto.LoginRequest;
import com.xunyue.hanyi.dto.LoginResponse;
import com.xunyue.hanyi.entity.SysRole;
import com.xunyue.hanyi.entity.SysUser;
import com.xunyue.hanyi.mapper.SysRoleMapper;
import com.xunyue.hanyi.mapper.SysUserMapper;
import com.xunyue.hanyi.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 登录认证业务服务。
 * <p>
 * 处理用户登录：校验账号是否存在、是否禁用、密码是否正确，
 * 通过后签发 JWT 并返回用户基本信息与角色，供前端跳转对应工作台。
 * </p>
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 用户名密码登录。
     *
     * @param req 登录请求，含 username、password
     * @return 含 token、userId、角色等信息的响应对象
     * @throws IllegalArgumentException 用户不存在、已禁用或密码错误时抛出，由全局异常处理返回 400
     */
    public LoginResponse login(LoginRequest req) {
        // 1. 按用户名查找用户，并检查账号是否处于正常状态（status=1）
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername()));
        if (user == null || user.getStatus() != 1) {
            // 不明确提示是用户名还是密码错误，防止账号枚举
            throw new IllegalArgumentException("用户名或密码错误");
        }
        // 2. 使用 BCrypt 比对明文密码与数据库存储的密文
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        // 3. 查询角色信息，生成 JWT 并组装返回体
        SysRole role = roleMapper.selectById(user.getRoleId());
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), role.getRoleCode());
        return LoginResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .roleCode(role.getRoleCode())
                .roleName(role.getRoleName())
                .build();
    }
}
