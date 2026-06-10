package com.xunyue.hanyi.controller;

import com.xunyue.hanyi.common.Result;
import com.xunyue.hanyi.dto.AuditRequest;
import com.xunyue.hanyi.dto.BatchRequest;
import com.xunyue.hanyi.entity.SubsidyBatch;
import com.xunyue.hanyi.entity.SysAnnouncement;
import com.xunyue.hanyi.service.ApplicationService;
import com.xunyue.hanyi.service.BatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理员端 REST 接口。
 * <p>
 * 路径前缀：{@code /api/admin}。需登录且角色为 ADMIN。
 * 功能包括：资助批次、申请复审/终审/发放、统计报表、公示名单、公告管理。
 * </p>
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final BatchService batchService;
    private final ApplicationService applicationService;

    /**
     * 查询所有资助批次列表。
     *
     * @return 批次列表，按创建时间倒序
     */
    @GetMapping("/batches")
    public Result<List<SubsidyBatch>> batches() {
        return Result.ok(batchService.listBatches());
    }

    /**
     * 新建或编辑资助批次。
     *
     * @param req 批次表单（batchId 为空为新建）
     * @return 保存后的批次
     */
    @PostMapping("/batches")
    public Result<SubsidyBatch> saveBatch(@RequestBody BatchRequest req) {
        return Result.ok(batchService.saveBatch(req));
    }

    /**
     * 分页/筛选查询申请列表（管理员视角，含各状态）。
     *
     * @param status  可选，按审批状态筛选
     * @param batchId 可选，按批次筛选
     * @return 申请明细 Map 列表（含学生、状态等聚合字段）
     */
    @GetMapping("/applications")
    public Result<List<Map<String, Object>>> applications(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long batchId) {
        return Result.ok(applicationService.listForAdmin(status, batchId));
    }

    /**
     * 管理员审批：复审通过、终审通过、发放、驳回、拒绝等。
     *
     * @param req 含 appId、action、opinion
     * @return 成功无业务数据
     */
    @PostMapping("/audit")
    public Result<Void> audit(@Valid @RequestBody AuditRequest req) {
        applicationService.adminAudit(req);
        return Result.ok();
    }

    /**
     * 按款式、尺码统计通过人数，供采购订货使用。
     *
     * @param batchId 批次 ID
     * @return 尺码统计矩阵数据
     */
    @GetMapping("/size-matrix/{batchId}")
    public Result<List<Map<String, Object>>> sizeMatrix(@PathVariable Long batchId) {
        return Result.ok(applicationService.sizeMatrix(batchId));
    }

    /**
     * 批次维度统计：申请数、通过数、各学院分布等。
     *
     * @param batchId 批次 ID
     * @return 统计指标 Map
     */
    @GetMapping("/statistics/{batchId}")
    public Result<Map<String, Object>> statistics(@PathVariable Long batchId) {
        return Result.ok(applicationService.statistics(batchId));
    }

    /**
     * 公示名单：某批次进入公示或已通过的学生申请摘要。
     *
     * @param batchId 批次 ID
     * @return 公示列表
     */
    @GetMapping("/publicity/{batchId}")
    public Result<List<Map<String, Object>>> publicity(@PathVariable Long batchId) {
        return Result.ok(applicationService.publicityList(batchId));
    }

    /**
     * 查询已发布公告（与管理端公告管理页共用数据源）。
     *
     * @return 公告列表
     */
    @GetMapping("/announcements")
    public Result<List<SysAnnouncement>> announcements() {
        return Result.ok(batchService.listAnnouncements());
    }

    /**
     * 发布新公告。
     *
     * @param body 含 title、content、可选 annType
     * @return 新公告实体
     */
    @PostMapping("/announcements")
    public Result<SysAnnouncement> publishAnnouncement(@RequestBody Map<String, String> body) {
        return Result.ok(batchService.publishAnnouncement(body));
    }
}
