package com.xunyue.hanyi.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建或编辑资助批次的请求参数。
 * <p>
 * 管理员在「批次管理」页面新建或修改批次时，前端 POST 此对象到 /api/admin/batches。
 * batchId 有值表示编辑已有批次，无值表示新建。
 * </p>
 */
@Data
public class BatchRequest {
    /** 批次 ID；编辑时必填，新建时为 null */
    private Long batchId;
    /** 批次名称 */
    private String batchName;
    /** 学生可申请的开始时间 */
    private LocalDateTime startTime;
    /** 学生申请的截止时间 */
    private LocalDateTime endTime;
    /** 辅导员审核截止时间 */
    private LocalDateTime counselorDeadline;
    /** 本批次总预算（元） */
    private BigDecimal totalBudget;
    /** 批次状态：DRAFT=草稿，OPEN=开放，CLOSED=关闭 */
    private String status;
}
