package com.xunyue.hanyi.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 学生档案展示对象（View Object）。
 * <p>
 * 合并 student_profile 与 sys_user 中需要展示给前端的字段，
 * 避免直接返回实体类暴露过多数据库字段或关联结构。
 * 学生查看本人资料、辅导员查看所辖学生时使用。
 * </p>
 */
@Data
public class ProfileVO {
    /** 档案主键 */
    private Long profileId;
    /** 用户主键 */
    private Long userId;
    /** 学号 */
    private String studentNo;
    /** 真实姓名 */
    private String realName;
    /** 联系电话（他人查看时可能已脱敏） */
    private String phone;
    /** 学院 */
    private String college;
    /** 专业 */
    private String major;
    /** 班级 */
    private String className;
    /** 银行卡号（他人查看时可能已脱敏） */
    private String bankCard;
    /** 贫困等级 */
    private String povertyLevel;
    /** 是否建档立卡：1=是 */
    private Integer isRegistered;
    /** 绩点 */
    private BigDecimal gpa;
}
