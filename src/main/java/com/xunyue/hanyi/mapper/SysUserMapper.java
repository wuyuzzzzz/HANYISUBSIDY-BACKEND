package com.xunyue.hanyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xunyue.hanyi.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统用户表（sys_user）数据访问层。
 * <p>
 * 所有登录账号的持久化访问：AuthService 按 username 查用户并校验密码，
 * DataInitializer 启动时批量更新密码字段。
 * </p>
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
