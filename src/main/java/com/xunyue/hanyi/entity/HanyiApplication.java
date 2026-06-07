package com.xunyue.hanyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 寒衣补助申请实体，对应数据库表 hanyi_application。
 * <p>
 * 记录学生每次提交的申请内容（理由、物资类型、尺码等）及当前审批状态。
 * 一个学生在一个批次下通常只有一条有效申请（草稿或审批中）。
 * 状态流转见 {@link com.xunyue.hanyi.common.AuditStatus}。
 * </p>
 */
@Data
@TableName("hanyi_application")
public class HanyiApplication {
    /** 申请主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long appId;
    /** 学生档案 ID，关联 student_profile.profile_id */
    private Long studentId;
    /** 所属资助批次 ID，关联 subsidy_batch.batch_id */
    private Long batchId;
    /** 申请理由，说明家庭经济困难等情况 */
    private String reason;
    /** 物资类型，如：寒衣、棉被 */
    private String itemType;
    /** 款式：男款、女款 */
    private String clothStyle;
    /** 服装尺码，如 S、M、L、XL */
    private String clothSize;
    /** 颜色偏好 */
    private String clothColor;
    /** 审批状态码，见 AuditStatus 常量 */
    private String auditStatus;
    /** 当前节点中文描述，便于列表展示 */
    private String currentNode;
    /** 驳回或拒绝时的原因说明 */
    private String rejectReason;
    /** 是否草稿：1=是（未提交），0=否（已提交进入审批） */
    private Integer isDraft;
    /** 签收状态：1=学生已签收，0=未签收 */
    private Integer receiveStatus;
    /** 学生签收时填写的反馈意见 */
    private String feedback;
    /** 记录创建时间 */
    private LocalDateTime createTime;
    /** 记录最后更新时间 */
    private LocalDateTime updateTime;
}
