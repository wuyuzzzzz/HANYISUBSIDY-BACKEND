package com.xunyue.hanyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生档案实体，对应数据库表 student_profile。
 * <p>
 * 存储学号、学院、班级、贫困等级等资助相关业务字段，
 * 与 sys_user 一对一关联（通过 userId）。
 * 辅导员通过 counselorId 关联到负责的学生群体。
 * </p>
 */
@Data
@TableName("student_profile")
public class StudentProfile {
    /** 档案主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long profileId;
    /** 关联的系统用户 ID，对应 sys_user.user_id */
    private Long userId;
    /** 学号，业务唯一标识 */
    private String studentNo;
    /** 所属学院名称 */
    private String college;
    /** 专业名称 */
    private String major;
    /** 班级名称 */
    private String className;
    /** 银行卡号，用于补助发放（展示时可能脱敏） */
    private String bankCard;
    /** 贫困等级：特殊困难、比较困难、一般困难等 */
    private String povertyLevel;
    /** 是否建档立卡：1=是，0=否 */
    private Integer isRegistered;
    /** 绩点（GPA），部分筛选或统计可能用到 */
    private BigDecimal gpa;
    /** 负责辅导员的 user_id，关联 sys_user */
    private Long counselorId;
    /** 身份证号（展示给辅导员/管理员时脱敏） */
    private String idCard;
    /** 家庭住址（展示时脱敏） */
    private String homeAddress;
    /** 家庭年收入（元） */
    private BigDecimal familyIncome;
    /** 档案创建时间 */
    private LocalDateTime createTime;
    /** 档案最后更新时间 */
    private LocalDateTime updateTime;
}
