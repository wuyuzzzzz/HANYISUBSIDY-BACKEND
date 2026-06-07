package com.xunyue.hanyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户实体，对应数据库表 sys_user。
 * <p>
 * 学生、辅导员、管理员账号均存储在本表，通过 roleId 区分角色。
 * 登录时使用 username + password（BCrypt 密文）校验。
 * </p>
 */
@Data
@TableName("sys_user")
public class SysUser {
    /** 用户主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long userId;
    /** 登录账号，唯一 */
    private String username;
    /** 登录密码，BCrypt 加密存储，不可逆 */
    private String password;
    /** 角色 ID，关联 sys_role.role_id */
    private Integer roleId;
    /** 真实姓名，用于页面展示 */
    private String realName;
    /** 所属学院/部门 ID，辅导员和管理员用于数据范围划分 */
    private Integer deptId;
    /** 联系电话 */
    private String phone;
    /** 电子邮箱 */
    private String email;
    /** 账号状态：1=正常可用，0=禁用 */
    private Integer status;
    /** 账号创建时间 */
    private LocalDateTime createTime;
}
