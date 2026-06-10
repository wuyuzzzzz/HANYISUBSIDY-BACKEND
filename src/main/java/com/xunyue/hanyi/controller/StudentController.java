package com.xunyue.hanyi.controller;

import com.xunyue.hanyi.common.Result;
import com.xunyue.hanyi.dto.ApplicationRequest;
import com.xunyue.hanyi.dto.ProfileUpdateRequest;
import com.xunyue.hanyi.dto.ProfileVO;
import com.xunyue.hanyi.entity.HanyiApplication;
import com.xunyue.hanyi.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 学生端 REST 接口。
 * <p>
 * 路径前缀：{@code /api/student}。需登录且当前用户为学生角色。
 * 功能：个人档案查看与修改、寒衣补助申请（草稿/提交）、进度查询、物资签收。
 * </p>
 */
@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {
    private final ApplicationService applicationService;

    /**
     * 获取当前登录学生的档案信息。
     *
     * @return 合并用户表与档案表的 ProfileVO
     */
    @GetMapping("/profile")
    public Result<ProfileVO> profile() {
        return Result.ok(applicationService.getMyProfile());
    }

    /**
     * 更新当前学生允许自助修改的档案字段。
     *
     * @param profile 含 phone、bankCard、major、className 等
     * @return 更新后的档案展示对象
     */
    @PutMapping("/profile")
    public Result<ProfileVO> updateProfile(@RequestBody ProfileUpdateRequest profile) {
        return Result.ok(applicationService.updateMyProfile(profile));
    }

    /**
     * 暂存草稿或正式提交寒衣补助申请。
     *
     * @param req 申请表单，draft=true 为草稿，false 为提交
     * @return 保存后的申请实体
     */
    @PostMapping("/application")
    public Result<HanyiApplication> saveApplication(@RequestBody ApplicationRequest req) {
        return Result.ok(applicationService.saveApplication(req));
    }

    /**
     * 查询本人在指定批次下的申请详情及审批进度时间轴。
     *
     * @param batchId 资助批次 ID
     * @return 含申请信息、日志时间轴等的 Map
     */
    @GetMapping("/application/{batchId}")
    public Result<Map<String, Object>> getApplication(@PathVariable Long batchId) {
        return Result.ok(applicationService.getMyApplication(batchId));
    }

    /**
     * 物资发放后，学生确认签收并可填写反馈。
     *
     * @param appId  申请 ID
     * @param body   请求体，可选 feedback 字段
     * @return 成功无业务数据
     */
    @PostMapping("/application/{appId}/receive")
    public Result<Void> confirmReceive(@PathVariable Long appId, @RequestBody Map<String, String> body) {
        applicationService.confirmReceive(appId, body.get("feedback"));
        return Result.ok();
    }
}
