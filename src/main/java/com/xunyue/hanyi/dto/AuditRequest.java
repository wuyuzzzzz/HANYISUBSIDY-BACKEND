package com.xunyue.hanyi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 辅导员或管理员审批操作的请求参数。
 * <p>
 * 辅导员：通过 /api/counselor/audit，action 通常为「通过」「驳回」「拒绝」。
 * 管理员：通过 /api/admin/audit，action 可为「复审通过」「终审通过」「发放」等。
 * 驳回或拒绝时 opinion 应填写具体原因。
 * </p>
 */
@Data
public class AuditRequest {
    /** 要审批的申请 ID，不能为空 */
    @NotNull(message = "申请ID不能为空")
    private Long appId;
    /** 操作类型，如：通过、驳回、拒绝、复审通过、终审通过、发放 */
    @NotBlank(message = "操作类型不能为空")
    private String action;
    /** 审批意见；驳回、拒绝时建议必填 */
    private String opinion;
}
