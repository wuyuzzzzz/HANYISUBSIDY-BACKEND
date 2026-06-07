package com.xunyue.hanyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批日志实体，对应数据库表 audit_log。
 * <p>
 * 记录申请在每次状态变更时的操作人、操作类型、意见及前后状态。
 * 学生进度页的时间轴数据主要来源于本表按时间排序的日志列表。
 * </p>
 */
@Data
@TableName("audit_log")
public class AuditLog {
    /** 日志主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long logId;
    /** 关联的申请 ID，对应 hanyi_application.app_id */
    private Long appId;
    /** 操作人用户 ID（学生提交时为 student 的 userId，审批时为辅导员/管理员 userId） */
    private Long auditorId;
    /** 操作类型，如：提交、通过、驳回、拒绝、复审通过、终审通过、发放、签收 */
    private String action;
    /** 审批或操作意见，驳回时通常必填 */
    private String opinion;
    /** 变更前的审批状态码 */
    private String fromStatus;
    /** 变更后的审批状态码 */
    private String toStatus;
    /** 操作发生时间 */
    private LocalDateTime createTime;
}
