package com.xunyue.hanyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xunyue.hanyi.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统角色表（sys_role）数据访问层。
 * <p>
 * 定义 STUDENT、COUNSELOR、ADMIN 等角色；登录成功后 AuthService 根据用户的 roleId
 * 查询 roleCode、roleName 写入 JWT 和 LoginResponse。
 * </p>
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
}
