package com.xunyue.hanyi.controller;

import com.xunyue.hanyi.common.Result;
import com.xunyue.hanyi.dto.AuditRequest;
import com.xunyue.hanyi.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 辅导员端 REST 接口。
 * <p>
 * 路径前缀：{@code /api/counselor}。需登录且角色为 COUNSELOR。
 * 辅导员只能操作其负责学生（student_profile.counselor_id）的申请数据。
 * 功能：工作台统计、申请列表筛选、初审审批、数据导出。
 * </p>
 */
@RestController
@RequestMapping("/api/counselor")
@RequiredArgsConstructor
public class CounselorController {
    private final ApplicationService applicationService;

    /**
     * 工作台看板数据：所辖学生数、申请率、待初审数量、未申请学生名单等。
     *
     * @return 统计指标 Map
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(applicationService.counselorDashboard());
    }

    /**
     * 按班级、贫困等级、审批状态筛选本班（所辖）学生申请列表。
     * 列表中的敏感字段已由 Service 层脱敏。
     *
     * @param className    可选，班级名称
     * @param povertyLevel 可选，贫困等级
     * @param status       可选，审批状态
     * @return 申请明细列表
     */
    @GetMapping("/applications")
    public Result<List<Map<String, Object>>> list(
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String povertyLevel,
            @RequestParam(required = false) String status) {
        return Result.ok(applicationService.listForCounselor(className, povertyLevel, status));
    }

    /**
     * 辅导员初审：通过、驳回修改、拒绝申请。
     *
     * @param req 含 appId、action、opinion（驳回时建议填写）
     * @return 成功无业务数据
     */
    @PostMapping("/audit")
    public Result<Void> audit(@Valid @RequestBody AuditRequest req) {
        applicationService.counselorAudit(req);
        return Result.ok();
    }

    /**
     * 导出所辖学生申请数据，供前端转 Excel 下载。
     *
     * @return 扁平化的行数据列表
     */
    @GetMapping("/export")
    public Result<List<Map<String, Object>>> export() {
        return Result.ok(applicationService.exportCounselorData());
    }
}
