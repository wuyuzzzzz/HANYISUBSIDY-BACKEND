package com.xunyue.hanyi.dto;

import lombok.Data;

/**
 * 学生提交或暂存寒衣补助申请的请求参数。
 * <p>
 * 对应学生端「填写申请」表单。draft=true 时保存为草稿（可继续编辑），
 * draft=false 时正式提交并进入辅导员初审流程。
 * </p>
 */
@Data
public class ApplicationRequest {
    /** 要申请的资助批次 ID */
    private Long batchId;
    /** 申请理由，说明困难情况 */
    private String reason;
    /** 物资类型：寒衣、棉被等 */
    private String itemType;
    /** 款式：男款、女款 */
    private String clothStyle;
    /** 尺码 */
    private String clothSize;
    /** 颜色偏好 */
    private String clothColor;
    /** true=暂存草稿，false=正式提交进入审批 */
    private Boolean draft;
}
