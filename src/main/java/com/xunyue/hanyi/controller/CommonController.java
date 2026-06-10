package com.xunyue.hanyi.controller;

import com.xunyue.hanyi.common.Result;
import com.xunyue.hanyi.entity.SubsidyBatch;
import com.xunyue.hanyi.entity.SysAnnouncement;
import com.xunyue.hanyi.service.BatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 公共 REST 接口（无需登录）。
 * <p>
 * 路径前缀：{@code /api/common}。首页在未登录时也需要展示公告和当前开放批次，
 * 因此这些只读数据放在公共接口而非各角色 Controller 下。
 * </p>
 */
@RestController
@RequestMapping("/api/common")
@RequiredArgsConstructor
public class CommonController {
    private final BatchService batchService;

    /**
     * 获取已发布的系统公告列表。
     *
     * @return 公告列表，按发布时间倒序
     */
    @GetMapping("/announcements")
    public Result<List<SysAnnouncement>> announcements() {
        return Result.ok(batchService.listAnnouncements());
    }

    /**
     * 获取当前处于 OPEN 状态的资助批次（通常仅一条）。
     * 用于首页判断学生是否可申请、展示批次名称与截止时间。
     *
     * @return 开放批次；无开放批次时 data 可能为 null
     */
    @GetMapping("/open-batch")
    public Result<SubsidyBatch> openBatch() {
        return Result.ok(batchService.getOpenBatch());
    }
}
