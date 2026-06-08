package com.xunyue.hanyi.config;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.xunyue.hanyi.entity.SysUser;
import com.xunyue.hanyi.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 应用启动时的数据初始化组件。
 * <p>
 * 实现 {@link ApplicationRunner}，在 Spring Boot 启动完成后自动执行一次。
 * 当前逻辑：将所有用户的密码统一更新为 BCrypt 加密后的 "123456"，
 * 便于开发/演示环境使用测试账号登录（无论数据库初始脚本是明文还是旧密文）。
 * </p>
 * <p>
 * 注意：生产环境应移除此逻辑或改为仅在首次部署时执行，避免覆盖用户真实密码。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 启动完成后执行：批量更新所有用户密码为 BCrypt("123456")。
     *
     * @param args 应用启动参数（本类未使用）
     */
    @Override
    public void run(ApplicationArguments args) {
        String encoded = passwordEncoder.encode("123456");
        // 不指定 WHERE 条件，更新 sys_user 表中全部记录的 password 字段
        userMapper.update(null, new LambdaUpdateWrapper<SysUser>().set(SysUser::getPassword, encoded));
    }
}
