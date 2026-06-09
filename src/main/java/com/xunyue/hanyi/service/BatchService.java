package com.xunyue.hanyi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.xunyue.hanyi.dto.BatchRequest;
import com.xunyue.hanyi.entity.SubsidyBatch;
import com.xunyue.hanyi.entity.SysAnnouncement;
import com.xunyue.hanyi.mapper.SubsidyBatchMapper;
import com.xunyue.hanyi.mapper.SysAnnouncementMapper;
import com.xunyue.hanyi.security.UserContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 资助批次与系统公告管理业务服务（管理员专用）。
 * <p>
 * 负责：批次的新增/编辑/列表、公告发布与列表。
 * 公共只读接口（当前开放批次、公告列表）也会调用本类中无权限校验的方法。
 * </p>
 */
@Service
@RequiredArgsConstructor
public class BatchService {
    private final SubsidyBatchMapper batchMapper;
    private final SysAnnouncementMapper announcementMapper;

    /**
     * 查询所有资助批次，按创建时间倒序（管理员批次管理页）。
     *
     * @return 批次列表
     * @throws SecurityException 当前用户非管理员时抛出
     */
    public List<SubsidyBatch> listBatches() {
        requireAdmin();
        return batchMapper.selectList(new LambdaQueryWrapper<SubsidyBatch>()
                .orderByDesc(SubsidyBatch::getCreateTime));
    }

    /**
     * 获取当前唯一开放中的批次（status=OPEN，取最新一条）。
     * 学生申请页、首页展示申请入口时使用；无开放批次时返回 null。
     *
     * @return 开放中的批次，或 null
     */
    public SubsidyBatch getOpenBatch() {
        return batchMapper.selectOne(new LambdaQueryWrapper<SubsidyBatch>()
                .eq(SubsidyBatch::getStatus, "OPEN")
                .orderByDesc(SubsidyBatch::getCreateTime)
                .last("LIMIT 1"));
    }

    /**
     * 新建或编辑资助批次。
     * 若保存为 OPEN，会自动将其它 OPEN 批次改为 CLOSED，保证同时只有一个开放批次。
     *
     * @param req 批次表单数据
     * @return 保存后的批次实体（含数据库生成的 batchId）
     * @throws IllegalArgumentException 编辑时批次不存在
     * @throws SecurityException 非管理员
     */
    @Transactional
    public SubsidyBatch saveBatch(BatchRequest req) {
        requireAdmin();
        SubsidyBatch batch;
        if (req.getBatchId() != null) {
            batch = batchMapper.selectById(req.getBatchId());
            if (batch == null) throw new IllegalArgumentException("批次不存在");
        } else {
            batch = new SubsidyBatch();
            batch.setCreateBy(UserContextHolder.get().getUserId());
        }
        batch.setBatchName(req.getBatchName());
        batch.setStartTime(req.getStartTime());
        batch.setEndTime(req.getEndTime());
        batch.setCounselorDeadline(req.getCounselorDeadline());
        batch.setTotalBudget(req.getTotalBudget());
        if (req.getStatus() != null) batch.setStatus(req.getStatus());
        if (req.getBatchId() == null) {
            batchMapper.insert(batch);
        } else {
            batchMapper.updateById(batch);
        }
        if ("OPEN".equals(batch.getStatus())) {
            closeOtherOpenBatches(batch.getBatchId());
        }
        return batch;
    }

    /** 将除当前批次外的所有 OPEN 批次关闭 */
    private void closeOtherOpenBatches(Long currentBatchId) {
        batchMapper.update(null, new LambdaUpdateWrapper<SubsidyBatch>()
                .eq(SubsidyBatch::getStatus, "OPEN")
                .ne(SubsidyBatch::getBatchId, currentBatchId)
                .set(SubsidyBatch::getStatus, "CLOSED"));
    }

    /**
     * 获取已发布的公告列表，按发布时间倒序。
     * 登录前后均可通过 CommonController 访问，不做角色校验。
     *
     * @return 已发布公告列表（status=1）
     */
    public List<SysAnnouncement> listAnnouncements() {
        return announcementMapper.selectList(new LambdaQueryWrapper<SysAnnouncement>()
                .eq(SysAnnouncement::getStatus, 1)
                .orderByDesc(SysAnnouncement::getPublishTime));
    }

    /**
     * 管理员发布新公告。
     *
     * @param body 含 title、content、可选 annType（默认 NOTICE）的 Map
     * @return 插入后的公告实体
     * @throws SecurityException 非管理员
     */
    public SysAnnouncement publishAnnouncement(Map<String, String> body) {
        requireAdmin();
        SysAnnouncement ann = new SysAnnouncement();
        ann.setTitle(body.get("title"));
        ann.setContent(body.get("content"));
        ann.setAnnType(body.getOrDefault("annType", "NOTICE"));
        ann.setPublishBy(UserContextHolder.get().getUserId());
        ann.setStatus(1);
        announcementMapper.insert(ann);
        return ann;
    }

    /**
     * 校验当前登录用户是否为管理员；否则抛出 SecurityException。
     */
    private void requireAdmin() {
        if (UserContextHolder.get() == null || !"ADMIN".equals(UserContextHolder.get().getRoleCode())) {
            throw new SecurityException("仅管理员可操作");
        }
    }
}
