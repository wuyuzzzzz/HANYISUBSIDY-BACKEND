package com.xunyue.hanyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 系统角色实体，对应数据库表 sys_role。
 * <p>
 * 定义三种角色：STUDENT（学生）、COUNSELOR（辅导员）、ADMIN（管理员）。
 * sys_user 通过 roleId 关联本表，登录后 roleCode 写入 JWT 用于权限控制。
 * </p>
 */
@Data
@TableName("sys_role")
public class SysRole {
    /** 角色主键，自增 */
    @TableId(type = IdType.AUTO)
    private Integer roleId;
    /** 角色编码，如 STUDENT、COUNSELOR、ADMIN，用于程序判断权限 */
    private String roleCode;
    /** 角色中文名称，如「学生」「辅导员」，用于登录后展示 */
    private String roleName;
}
