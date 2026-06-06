package com.xunyue.hanyi.common;

import java.util.List;
import java.util.Map;

/**
 * 寒衣补助申请的审批状态常量定义。
 * <p>
 * 一条申请从「草稿」开始，经辅导员初审、学院复审、公示、终审、发放，
 * 最后由学生签收后流程结束。状态码以英文字符串存储在数据库中，
 * 页面展示时通过 {@link #label(String)} 转为中文。
 * </p>
 * <p>
 * 使用场景：ApplicationService 中状态流转校验、进度页时间轴渲染、列表筛选等。
 * </p>
 */
public final class AuditStatus {
    /** 草稿，学生可继续编辑，尚未进入审批流程 */
    public static final String DRAFT = "DRAFT";
    /** 已提交（预留状态，当前流程中较少直接使用） */
    public static final String SUBMITTED = "SUBMITTED";
    /** 等待辅导员初审 */
    public static final String COUNSELOR_REVIEW = "COUNSELOR_REVIEW";
    /** 等待管理员进行学院复审 */
    public static final String COLLEGE_REVIEW = "COLLEGE_REVIEW";
    /** 公示中，名单对外公开 */
    public static final String PUBLICITY = "PUBLICITY";
    /** 终审通过，等待发放物资 */
    public static final String FINAL_APPROVED = "FINAL_APPROVED";
    /** 物资发放中，等待学生签收 */
    public static final String DISTRIBUTING = "DISTRIBUTING";
    /** 学生已签收，流程结束 */
    public static final String RECEIVED = "RECEIVED";
    /** 驳回修改，学生可修改后重新提交 */
    public static final String REJECTED_MODIFY = "REJECTED_MODIFY";
    /** 拒绝申请，流程终止，不可再提交 */
    public static final String REJECTED = "REJECTED";

    /** 状态码与中文名称的映射表，用于页面展示 */
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry(DRAFT, "草稿"),
            Map.entry(SUBMITTED, "已提交"),
            Map.entry(COUNSELOR_REVIEW, "辅导员初审中"),
            Map.entry(COLLEGE_REVIEW, "学院复审中"),
            Map.entry(PUBLICITY, "公示中"),
            Map.entry(FINAL_APPROVED, "终审通过"),
            Map.entry(DISTRIBUTING, "物资发放中"),
            Map.entry(RECEIVED, "已签收"),
            Map.entry(REJECTED_MODIFY, "驳回修改"),
            Map.entry(REJECTED, "拒绝申请")
    );

    /**
     * 正常审批流程的时间轴节点顺序。
     * 学生进度页按此顺序展示各阶段完成情况（不含草稿、驳回、拒绝等异常状态）。
     */
    public static final List<String> TIMELINE = List.of(
            SUBMITTED, COUNSELOR_REVIEW, COLLEGE_REVIEW, PUBLICITY,
            FINAL_APPROVED, DISTRIBUTING, RECEIVED
    );

    /**
     * 将英文状态码转为中文标签，供前端直接展示。
     * 若传入未知状态码，则原样返回，避免页面空白。
     *
     * @param status 数据库中的状态码，如 COUNSELOR_REVIEW
     * @return 对应的中文名称，如「辅导员初审中」
     */
    public static String label(String status) {
        return LABELS.getOrDefault(status, status);
    }

    /** 工具类禁止实例化 */
    private AuditStatus() {}
}
