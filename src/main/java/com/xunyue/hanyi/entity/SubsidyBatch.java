package com.xunyue.hanyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资助批次实体，对应数据库表 subsidy_batch。
 * <p>
 * 每学期或每学年由管理员创建一次「寒衣补助」申请窗口。
 * 只有 status=OPEN 且在 startTime～endTime 内的批次，学生才能提交申请。
 * </p>
 */
@Data
@TableName("subsidy_batch")
public class SubsidyBatch {
    /** 批次主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long batchId;
    /** 批次名称，如「2025-2026学年寒衣补助」 */
    private String batchName;
    /** 学生可申请的开始时间 */
    private LocalDateTime startTime;
    /** 学生申请的截止时间 */
    private LocalDateTime endTime;
    /** 辅导员审核截止时间，超期未审的申请可能自动流转或提醒 */
    private LocalDateTime counselorDeadline;
    /** 本批次总预算金额（元） */
    private BigDecimal totalBudget;
    /** 批次状态：DRAFT=草稿，OPEN=开放申请，CLOSED=已关闭 */
    private String status;
    /** 创建人用户 ID，关联 sys_user.user_id */
    private Long createBy;
    /** 批次创建时间 */
    private LocalDateTime createTime;
}
