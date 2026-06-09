package com.xunyue.hanyi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xunyue.hanyi.common.AuditStatus;
import com.xunyue.hanyi.common.MaskUtil;
import com.xunyue.hanyi.dto.ApplicationRequest;
import com.xunyue.hanyi.dto.AuditRequest;
import com.xunyue.hanyi.dto.ProfileUpdateRequest;
import com.xunyue.hanyi.dto.ProfileVO;
import com.xunyue.hanyi.entity.*;
import com.xunyue.hanyi.mapper.*;
import com.xunyue.hanyi.security.UserContext;
import com.xunyue.hanyi.security.UserContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 寒衣补助申请核心业务服务。
 * <p>
 * 审批全流程状态机：
 * 草稿 → 辅导员初审 → 学院复审 → 公示 → 终审通过 → 物资发放 → 学生签收
 * （驳回修改可回到草稿重新提交；拒绝则流程终止）
 * </p>
 */
@Service
@RequiredArgsConstructor
public class ApplicationService {

    /** 申请表 Mapper */
    private final HanyiApplicationMapper appMapper;
    /** 学生档案 Mapper */
    private final StudentProfileMapper profileMapper;
    /** 系统用户 Mapper */
    private final SysUserMapper userMapper;
    /** 资助批次 Mapper */
    private final SubsidyBatchMapper batchMapper;
    /** 审批日志 Mapper */
    private final AuditLogMapper auditLogMapper;

    // ======================== 学生：档案与申请 ========================

    /**
     * 获取当前登录用户的档案信息。
     * <p>学生本人可看到完整银行卡号；辅导员/管理员查看时会脱敏。</p>
     */
    public ProfileVO getMyProfile() {
        UserContext ctx = requireLogin();
        // 根据 userId 查学生档案（一个用户对应一条档案）
        StudentProfile profile = profileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getUserId, ctx.getUserId()));
        if (profile == null) throw new IllegalArgumentException("学生档案不存在");
        SysUser user = userMapper.selectById(ctx.getUserId());
        ProfileVO vo = toProfileVO(profile, user);
        // 非学生角色查看时，银行卡号脱敏
        if ("STUDENT".equals(ctx.getRoleCode())) {
            return vo;
        }
        vo.setBankCard(MaskUtil.bankCard(vo.getBankCard()));
        return vo;
    }

    /**
     * 学生修改个人信息（手机号、银行卡、专业、班级）。
     * 仅 STUDENT 角色可调用。
     */
    public ProfileVO updateMyProfile(ProfileUpdateRequest input) {
        UserContext ctx = requireLogin();
        if (!"STUDENT".equals(ctx.getRoleCode())) throw new SecurityException("仅学生可修改个人信息");
        StudentProfile profile = profileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getUserId, ctx.getUserId()));
        if (profile == null) throw new IllegalArgumentException("学生档案不存在");
        // 更新档案表字段
        profile.setBankCard(input.getBankCard());
        if (input.getMajor() != null) profile.setMajor(input.getMajor());
        if (input.getClassName() != null) profile.setClassName(input.getClassName());
        profileMapper.updateById(profile);
        // 手机号存在用户表，需单独更新
        SysUser user = userMapper.selectById(ctx.getUserId());
        if (input.getPhone() != null) {
            user.setPhone(input.getPhone());
            userMapper.updateById(user);
        }
        return getMyProfile();
    }

    /** 将档案实体和用户实体合并为前端展示用的 VO 对象 */
    private ProfileVO toProfileVO(StudentProfile profile, SysUser user) {
        ProfileVO vo = new ProfileVO();
        vo.setProfileId(profile.getProfileId());
        vo.setUserId(profile.getUserId());
        vo.setStudentNo(profile.getStudentNo());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setCollege(profile.getCollege());
        vo.setMajor(profile.getMajor());
        vo.setClassName(profile.getClassName());
        vo.setBankCard(profile.getBankCard());
        vo.setPovertyLevel(profile.getPovertyLevel());
        vo.setIsRegistered(profile.getIsRegistered());
        vo.setGpa(profile.getGpa());
        return vo;
    }

    /**
     * 学生保存或提交寒衣补助申请。
     * <ul>
     *   <li>draft=true：暂存草稿，状态保持 DRAFT</li>
     *   <li>draft=false：校验必填项后提交，状态变为 COUNSELOR_REVIEW（辅导员初审）</li>
     * </ul>
     */
    @Transactional
    public HanyiApplication saveApplication(ApplicationRequest req) {
        UserContext ctx = requireRole("STUDENT");
        StudentProfile profile = profileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getUserId, ctx.getUserId()));

        // 校验批次是否存在且处于开放状态
        SubsidyBatch batch = batchMapper.selectById(req.getBatchId());
        if (batch == null || !"OPEN".equals(batch.getStatus())) {
            throw new IllegalArgumentException("当前批次未开放申请");
        }
        // 校验当前时间是否在申请时间窗口内
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(batch.getStartTime()) || now.isAfter(batch.getEndTime())) {
            throw new IllegalArgumentException("不在申请时间范围内");
        }

        // 每个学生在每个批次只能有一条申请记录
        HanyiApplication app = appMapper.selectOne(new LambdaQueryWrapper<HanyiApplication>()
                .eq(HanyiApplication::getStudentId, profile.getProfileId())
                .eq(HanyiApplication::getBatchId, req.getBatchId()));
        if (app == null) {
            // 首次申请，创建新记录
            app = new HanyiApplication();
            app.setStudentId(profile.getProfileId());
            app.setBatchId(req.getBatchId());
            app.setAuditStatus(AuditStatus.DRAFT);
            app.setCurrentNode("填写申请");
            app.setIsDraft(1);
            appMapper.insert(app);
        } else if (!AuditStatus.DRAFT.equals(app.getAuditStatus())
                && !AuditStatus.REJECTED_MODIFY.equals(app.getAuditStatus())) {
            // 已提交且未被驳回的申请不允许再修改
            throw new IllegalArgumentException("当前状态不可修改申请");
        }

        // 更新申请表单内容
        app.setReason(req.getReason());
        app.setItemType(req.getItemType());
        app.setClothStyle(req.getClothStyle());
        app.setClothSize(req.getClothSize());
        app.setClothColor(req.getClothColor());

        boolean isDraft = Boolean.TRUE.equals(req.getDraft());
        if (isDraft) {
            // 暂存草稿
            app.setIsDraft(1);
            app.setAuditStatus(AuditStatus.DRAFT);
            app.setCurrentNode("草稿");
        } else {
            // 正式提交：校验 → 变更状态 → 写审批日志
            validateApplication(app);
            app.setIsDraft(0);
            app.setAuditStatus(AuditStatus.COUNSELOR_REVIEW);
            app.setCurrentNode(AuditStatus.label(AuditStatus.COUNSELOR_REVIEW));
            app.setRejectReason(null);
            saveAuditLog(app.getAppId(), ctx.getUserId(), "提交", "学生提交申请",
                    AuditStatus.DRAFT, AuditStatus.COUNSELOR_REVIEW);
        }
        appMapper.updateById(app);
        return app;
    }

    /**
     * 查询学生在指定批次下的申请详情。
     *
     * @return Map 包含 application（申请实体）、timeline（进度时间轴）、auditLogs（审批记录）
     */
    public Map<String, Object> getMyApplication(Long batchId) {
        UserContext ctx = requireRole("STUDENT");
        StudentProfile profile = profileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getUserId, ctx.getUserId()));
        HanyiApplication app = appMapper.selectOne(new LambdaQueryWrapper<HanyiApplication>()
                .eq(HanyiApplication::getStudentId, profile.getProfileId())
                .eq(HanyiApplication::getBatchId, batchId));
        Map<String, Object> result = new HashMap<>();
        result.put("application", app);
        if (app != null) {
            result.put("timeline", buildTimeline(app));
            result.put("auditLogs", auditLogMapper.selectList(new LambdaQueryWrapper<AuditLog>()
                    .eq(AuditLog::getAppId, app.getAppId())
                    .orderByAsc(AuditLog::getCreateTime)));
        }
        return result;
    }

    /**
     * 学生确认收到寒衣物资（签收）。
     * 仅 DISTRIBUTING（发放中）状态可签收，签收后变为 RECEIVED。
     */
    @Transactional
    public void confirmReceive(Long appId, String feedback) {
        UserContext ctx = requireRole("STUDENT");
        HanyiApplication app = getOwnedApplication(appId, ctx);
        if (!AuditStatus.DISTRIBUTING.equals(app.getAuditStatus())) {
            throw new IllegalArgumentException("当前状态不可签收");
        }
        app.setReceiveStatus(1);
        app.setFeedback(feedback);
        app.setAuditStatus(AuditStatus.RECEIVED);
        app.setCurrentNode(AuditStatus.label(AuditStatus.RECEIVED));
        appMapper.updateById(app);
        saveAuditLog(appId, ctx.getUserId(), "签收", "学生确认收到物资",
                AuditStatus.DISTRIBUTING, AuditStatus.RECEIVED);
    }

    // ======================== 辅导员：初审与看板 ========================

    /**
     * 辅导员查询所辖学生的申请列表，支持按班级、贫困等级、状态筛选。
     */
    public List<Map<String, Object>> listForCounselor(String className, String povertyLevel, String status) {
        UserContext ctx = requireRole("COUNSELOR");
        Long batchId = resolveOpenBatchId();
        List<StudentProfile> students = profileMapper.selectList(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getCounselorId, ctx.getUserId())
                .eq(className != null && !className.isBlank(), StudentProfile::getClassName, className)
                .eq(povertyLevel != null && !povertyLevel.isBlank(), StudentProfile::getPovertyLevel, povertyLevel));
        return students.stream()
                .map(s -> buildStudentAppView(s, status, true, batchId))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 辅导员工作台统计数据。
     *
     * @return 所辖学生总数、建档立卡数、已申请数、申请率、待初审数、未申请学生列表
     */
    public Map<String, Object> counselorDashboard() {
        UserContext ctx = requireRole("COUNSELOR");
        SubsidyBatch openBatch = getOpenBatchEntity();
        Long batchId = openBatch != null ? openBatch.getBatchId() : null;
        List<StudentProfile> students = profileMapper.selectList(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getCounselorId, ctx.getUserId()));
        long registered = students.stream().filter(s -> s.getIsRegistered() == 1).count();
        long applied = students.stream().filter(s -> hasApplication(s.getProfileId(), batchId)).count();
        long pending = countPendingForCounselor(ctx.getUserId(), batchId);
        Map<String, Object> dash = new HashMap<>();
        dash.put("openBatch", openBatch);
        dash.put("totalStudents", students.size());
        dash.put("registeredCount", registered);
        dash.put("appliedCount", applied);
        dash.put("applyRate", students.isEmpty() ? 0 : (applied * 100.0 / students.size()));
        dash.put("pendingCount", pending);
        dash.put("notAppliedStudents", students.stream()
                .filter(s -> s.getIsRegistered() == 1 && !hasApplication(s.getProfileId(), batchId))
                .map(s -> buildStudentAppView(s, null, true, batchId))
                .collect(Collectors.toList()));
        return dash;
    }

    /**
     * 辅导员初审操作。
     * <ul>
     *   <li>通过 → COLLEGE_REVIEW（进入学院复审）</li>
     *   <li>驳回 → REJECTED_MODIFY（学生可修改后重新提交）</li>
     *   <li>拒绝 → REJECTED（流程终止）</li>
     * </ul>
     */
    @Transactional
    public void counselorAudit(AuditRequest req) {
        UserContext ctx = requireRole("COUNSELOR");
        HanyiApplication app = appMapper.selectById(req.getAppId());
        if (app == null) throw new IllegalArgumentException("申请不存在");
        verifyCounselorOwnership(app, ctx.getUserId());
        if (!AuditStatus.COUNSELOR_REVIEW.equals(app.getAuditStatus())
                && !AuditStatus.REJECTED_MODIFY.equals(app.getAuditStatus())) {
            throw new IllegalArgumentException("当前状态不可初审");
        }
        String from = app.getAuditStatus();
        switch (req.getAction()) {
            case "通过" -> {
                app.setAuditStatus(AuditStatus.COLLEGE_REVIEW);
                app.setCurrentNode(AuditStatus.label(AuditStatus.COLLEGE_REVIEW));
                app.setRejectReason(null);
            }
            case "驳回" -> {
                app.setAuditStatus(AuditStatus.REJECTED_MODIFY);
                app.setCurrentNode(AuditStatus.label(AuditStatus.REJECTED_MODIFY));
                app.setRejectReason(req.getOpinion());
                app.setIsDraft(1);
            }
            case "拒绝" -> {
                app.setAuditStatus(AuditStatus.REJECTED);
                app.setCurrentNode(AuditStatus.label(AuditStatus.REJECTED));
                app.setRejectReason(req.getOpinion());
            }
            default -> throw new IllegalArgumentException("无效操作");
        }
        appMapper.updateById(app);
        saveAuditLog(app.getAppId(), ctx.getUserId(), req.getAction(), req.getOpinion(), from, app.getAuditStatus());
    }

    /** 导出辅导员所辖班级的申请数据（前端转 CSV/Excel） */
    public List<Map<String, Object>> exportCounselorData() {
        UserContext ctx = requireRole("COUNSELOR");
        Long batchId = resolveOpenBatchId();
        List<StudentProfile> students = profileMapper.selectList(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getCounselorId, ctx.getUserId()));
        return students.stream().map(s -> {
            HanyiApplication app = getAppForBatch(s.getProfileId(), batchId);
            Map<String, Object> row = new HashMap<>();
            row.put("学号", s.getStudentNo());
            row.put("姓名", userMapper.selectById(s.getUserId()).getRealName());
            row.put("班级", s.getClassName());
            row.put("贫困等级", s.getPovertyLevel());
            if (app != null) {
                row.put("物资类型", app.getItemType());
                row.put("款式", app.getClothStyle());
                row.put("尺码", app.getClothSize());
                row.put("颜色", app.getClothColor());
                row.put("状态", AuditStatus.label(app.getAuditStatus()));
            }
            return row;
        }).collect(Collectors.toList());
    }

    // ======================== 管理员：复审/终审/统计 ========================

    /**
     * 管理员查询申请列表，排除草稿状态。
     *
     * @param status  可选，按审批状态筛选
     * @param batchId 可选，按批次筛选
     */
    public List<Map<String, Object>> listForAdmin(String status, Long batchId) {
        requireRole("ADMIN");
        LambdaQueryWrapper<HanyiApplication> wrapper = new LambdaQueryWrapper<>();
        if (batchId != null) wrapper.eq(HanyiApplication::getBatchId, batchId);
        if (status != null && !status.isBlank()) wrapper.eq(HanyiApplication::getAuditStatus, status);
        wrapper.ne(HanyiApplication::getAuditStatus, AuditStatus.DRAFT);
        wrapper.orderByDesc(HanyiApplication::getUpdateTime);
        return appMapper.selectList(wrapper).stream()
                .map(a -> buildAppDetail(a, false))
                .collect(Collectors.toList());
    }

    /**
     * 管理员审批操作。
     * <ul>
     *   <li>复审通过 → PUBLICITY（进入公示）</li>
     *   <li>终审通过 → FINAL_APPROVED</li>
     *   <li>发放 → DISTRIBUTING（等待学生签收）</li>
     *   <li>驳回 / 拒绝 → 同辅导员逻辑</li>
     * </ul>
     */
    @Transactional
    public void adminAudit(AuditRequest req) {
        UserContext ctx = requireRole("ADMIN");
        HanyiApplication app = appMapper.selectById(req.getAppId());
        if (app == null) throw new IllegalArgumentException("申请不存在");
        String from = app.getAuditStatus();
        switch (req.getAction()) {
            case "复审通过" -> {
                if (!AuditStatus.COLLEGE_REVIEW.equals(from)) throw new IllegalArgumentException("状态不匹配");
                app.setAuditStatus(AuditStatus.PUBLICITY);
                app.setCurrentNode(AuditStatus.label(AuditStatus.PUBLICITY));
            }
            case "终审通过" -> {
                if (!AuditStatus.PUBLICITY.equals(from)) throw new IllegalArgumentException("状态不匹配");
                app.setAuditStatus(AuditStatus.FINAL_APPROVED);
                app.setCurrentNode(AuditStatus.label(AuditStatus.FINAL_APPROVED));
            }
            case "发放" -> {
                if (!AuditStatus.FINAL_APPROVED.equals(from)) throw new IllegalArgumentException("状态不匹配");
                app.setAuditStatus(AuditStatus.DISTRIBUTING);
                app.setCurrentNode(AuditStatus.label(AuditStatus.DISTRIBUTING));
            }
            case "驳回" -> {
                app.setAuditStatus(AuditStatus.REJECTED_MODIFY);
                app.setCurrentNode(AuditStatus.label(AuditStatus.REJECTED_MODIFY));
                app.setRejectReason(req.getOpinion());
            }
            case "拒绝" -> {
                app.setAuditStatus(AuditStatus.REJECTED);
                app.setCurrentNode(AuditStatus.label(AuditStatus.REJECTED));
                app.setRejectReason(req.getOpinion());
            }
            default -> throw new IllegalArgumentException("无效操作");
        }
        appMapper.updateById(app);
        saveAuditLog(app.getAppId(), ctx.getUserId(), req.getAction(), req.getOpinion(), from, app.getAuditStatus());
    }

    /**
     * 尺码统计矩阵：按物资类型/款式/尺码/颜色分组统计数量，供采购订货使用。
     * 只统计终审通过及之后状态的申请。
     */
    public List<Map<String, Object>> sizeMatrix(Long batchId) {
        requireRole("ADMIN");
        List<HanyiApplication> apps = appMapper.selectList(new LambdaQueryWrapper<HanyiApplication>()
                .eq(HanyiApplication::getBatchId, batchId)
                .in(HanyiApplication::getAuditStatus,
                        AuditStatus.FINAL_APPROVED, AuditStatus.DISTRIBUTING, AuditStatus.RECEIVED));
        // 按 "寒衣/男款/L/黑色" 这样的组合键分组计数
        Map<String, Long> matrix = apps.stream().collect(Collectors.groupingBy(
                a -> String.format("%s/%s/%s/%s",
                        a.getItemType(), a.getClothStyle(), a.getClothSize(), a.getClothColor()),
                Collectors.counting()));
        return matrix.entrySet().stream().map(e -> {
            String[] parts = e.getKey().split("/");
            Map<String, Object> row = new HashMap<>();
            row.put("itemType", parts[0]);
            row.put("clothStyle", parts.length > 1 ? parts[1] : "");
            row.put("clothSize", parts.length > 2 ? parts[2] : "");
            row.put("clothColor", parts.length > 3 ? parts[3] : "");
            row.put("count", e.getValue());
            return row;
        }).sorted(Comparator.comparing(m -> (String) m.get("itemType")))
                .collect(Collectors.toList());
    }

    /**
     * 公示名单：只展示 PUBLICITY 状态的申请，且只返回脱敏后的基本信息。
     */
    public List<Map<String, Object>> publicityList(Long batchId) {
        requireLogin();
        List<HanyiApplication> apps = appMapper.selectList(new LambdaQueryWrapper<HanyiApplication>()
                .eq(HanyiApplication::getBatchId, batchId)
                .eq(HanyiApplication::getAuditStatus, AuditStatus.PUBLICITY));
        return apps.stream().map(a -> {
            StudentProfile s = profileMapper.selectById(a.getStudentId());
            Map<String, Object> row = new HashMap<>();
            row.put("studentNo", s.getStudentNo());
            row.put("college", s.getCollege());
            row.put("povertyLevel", s.getPovertyLevel());
            row.put("itemType", a.getItemType());
            return row;
        }).collect(Collectors.toList());
    }

    /**
     * 批次数据统计：总申请数、终审通过数、已签收数、完成率、贫困等级分布、状态分布。
     */
    public Map<String, Object> statistics(Long batchId) {
        requireRole("ADMIN");
        List<HanyiApplication> apps = appMapper.selectList(new LambdaQueryWrapper<HanyiApplication>()
                .eq(HanyiApplication::getBatchId, batchId)
                .ne(HanyiApplication::getAuditStatus, AuditStatus.DRAFT));
        long total = apps.size();
        long approved = apps.stream().filter(a -> List.of(
                AuditStatus.FINAL_APPROVED, AuditStatus.DISTRIBUTING, AuditStatus.RECEIVED
        ).contains(a.getAuditStatus())).count();
        long received = apps.stream().filter(a -> AuditStatus.RECEIVED.equals(a.getAuditStatus())).count();
        Map<String, Long> byLevel = apps.stream().collect(Collectors.groupingBy(a -> {
            StudentProfile s = profileMapper.selectById(a.getStudentId());
            return s.getPovertyLevel();
        }, Collectors.counting()));
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalApplications", total);
        stats.put("approvedCount", approved);
        stats.put("receivedCount", received);
        stats.put("completionRate", approved == 0 ? 0 : (received * 100.0 / approved));
        stats.put("byPovertyLevel", byLevel);
        stats.put("byStatus", apps.stream().collect(Collectors.groupingBy(
                HanyiApplication::getAuditStatus, Collectors.counting())));
        return stats;
    }

    // ======================== 私有辅助方法 ========================

    /** 提交前校验：申请理由、物资类型必填；选寒衣时款式/尺码/颜色也必填 */
    private void validateApplication(HanyiApplication app) {
        if (app.getReason() == null || app.getReason().isBlank()) throw new IllegalArgumentException("请填写申请理由");
        if (app.getItemType() == null) throw new IllegalArgumentException("请选择物资类型");
        if ("寒衣".equals(app.getItemType())) {
            if (app.getClothStyle() == null || app.getClothSize() == null || app.getClothColor() == null) {
                throw new IllegalArgumentException("请完善寒衣款式、尺码和颜色");
            }
        }
    }

    /** 判断学生在指定批次是否已有非草稿申请；batchId 为空时查全部批次 */
    private boolean hasApplication(Long profileId, Long batchId) {
        LambdaQueryWrapper<HanyiApplication> wrapper = new LambdaQueryWrapper<HanyiApplication>()
                .eq(HanyiApplication::getStudentId, profileId)
                .ne(HanyiApplication::getAuditStatus, AuditStatus.DRAFT);
        if (batchId != null) {
            wrapper.eq(HanyiApplication::getBatchId, batchId);
        }
        return appMapper.selectCount(wrapper) > 0;
    }

    private long countPendingForCounselor(Long counselorUserId, Long batchId) {
        List<StudentProfile> students = profileMapper.selectList(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getCounselorId, counselorUserId));
        List<Long> ids = students.stream().map(StudentProfile::getProfileId).toList();
        if (ids.isEmpty()) return 0;
        LambdaQueryWrapper<HanyiApplication> wrapper = new LambdaQueryWrapper<HanyiApplication>()
                .in(HanyiApplication::getStudentId, ids)
                .eq(HanyiApplication::getAuditStatus, AuditStatus.COUNSELOR_REVIEW);
        if (batchId != null) {
            wrapper.eq(HanyiApplication::getBatchId, batchId);
        }
        return appMapper.selectCount(wrapper);
    }

    /** 查询学生在指定批次下的申请；无记录则返回 null */
    private HanyiApplication getAppForBatch(Long profileId, Long batchId) {
        if (batchId == null) return null;
        return appMapper.selectOne(new LambdaQueryWrapper<HanyiApplication>()
                .eq(HanyiApplication::getStudentId, profileId)
                .eq(HanyiApplication::getBatchId, batchId));
    }

    /** 与前端学生端一致：取最新创建的 OPEN 批次 */
    private SubsidyBatch getOpenBatchEntity() {
        return batchMapper.selectOne(new LambdaQueryWrapper<SubsidyBatch>()
                .eq(SubsidyBatch::getStatus, "OPEN")
                .orderByDesc(SubsidyBatch::getCreateTime)
                .last("LIMIT 1"));
    }

    private Long resolveOpenBatchId() {
        SubsidyBatch batch = getOpenBatchEntity();
        return batch != null ? batch.getBatchId() : null;
    }

    /** 获取某学生跨批次的最新一条申请（管理员统计等场景使用） */
    private HanyiApplication getLatestApp(Long profileId) {
        return appMapper.selectOne(new LambdaQueryWrapper<HanyiApplication>()
                .eq(HanyiApplication::getStudentId, profileId)
                .orderByDesc(HanyiApplication::getCreateTime)
                .last("LIMIT 1"));
    }

    /**
     * 构建辅导员视角的学生+申请视图。
     *
     * @param statusFilter 状态筛选，不匹配则返回 null
     * @param mask         true 时对手机号和档案敏感字段脱敏
     */
    private Map<String, Object> buildStudentAppView(StudentProfile s, String statusFilter, boolean mask, Long batchId) {
        HanyiApplication app = getAppForBatch(s.getProfileId(), batchId);
        // 按状态筛选：无申请或不匹配当前状态的学生不展示
        if (statusFilter != null && !statusFilter.isBlank()) {
            if (app == null || !statusFilter.equals(app.getAuditStatus())) {
                return null;
            }
        }
        Map<String, Object> view = new HashMap<>();
        view.put("profile", maskProfile(s, mask));
        SysUser user = userMapper.selectById(s.getUserId());
        view.put("realName", user.getRealName());
        view.put("phone", mask ? MaskUtil.phone(user.getPhone()) : user.getPhone());
        view.put("application", app);
        if (app != null) view.put("auditStatusLabel", AuditStatus.label(app.getAuditStatus()));
        return view;
    }

    /** 构建管理员视角的申请详情（含学生信息、审批日志） */
    private Map<String, Object> buildAppDetail(HanyiApplication app, boolean mask) {
        StudentProfile s = profileMapper.selectById(app.getStudentId());
        SysUser user = userMapper.selectById(s.getUserId());
        Map<String, Object> detail = new HashMap<>();
        detail.put("application", app);
        detail.put("student", maskProfile(s, mask));
        detail.put("realName", user.getRealName());
        detail.put("phone", mask ? MaskUtil.phone(user.getPhone()) : user.getPhone());
        detail.put("auditStatusLabel", AuditStatus.label(app.getAuditStatus()));
        detail.put("auditLogs", auditLogMapper.selectList(new LambdaQueryWrapper<AuditLog>()
                .eq(AuditLog::getAppId, app.getAppId())
                .orderByAsc(AuditLog::getCreateTime)));
        return detail;
    }

    /** 对档案中的身份证、地址、银行卡进行脱敏处理 */
    private StudentProfile maskProfile(StudentProfile p, boolean fullAccess) {
        if (fullAccess) return p;
        p.setIdCard(MaskUtil.idCard(p.getIdCard()));
        p.setHomeAddress(MaskUtil.address(p.getHomeAddress()));
        p.setBankCard(MaskUtil.bankCard(p.getBankCard()));
        return p;
    }

    /** 校验申请是否属于当前登录学生，防止越权操作他人申请 */
    private HanyiApplication getOwnedApplication(Long appId, UserContext ctx) {
        HanyiApplication app = appMapper.selectById(appId);
        if (app == null) throw new IllegalArgumentException("申请不存在");
        StudentProfile profile = profileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getUserId, ctx.getUserId()));
        if (!app.getStudentId().equals(profile.getProfileId())) {
            throw new SecurityException("无权操作他人申请");
        }
        return app;
    }

    /** 校验申请是否属于当前辅导员所辖学生，防止跨班审批 */
    private void verifyCounselorOwnership(HanyiApplication app, Long counselorUserId) {
        StudentProfile s = profileMapper.selectById(app.getStudentId());
        if (!counselorUserId.equals(s.getCounselorId())) {
            throw new SecurityException("无权审批非本班学生申请");
        }
    }

    /**
     * 构建进度时间轴数据，供前端 el-timeline 组件展示。
     * 正常流程：按 TIMELINE 顺序标记 done/active；
     * 驳回/拒绝：只显示当前异常节点及原因。
     */
    private List<Map<String, Object>> buildTimeline(HanyiApplication app) {
        List<Map<String, Object>> timeline = new ArrayList<>();
        int currentIdx = AuditStatus.TIMELINE.indexOf(app.getAuditStatus());
        // 驳回或拒绝时，时间轴只显示异常节点
        if (AuditStatus.REJECTED_MODIFY.equals(app.getAuditStatus())
                || AuditStatus.REJECTED.equals(app.getAuditStatus())) {
            Map<String, Object> node = new HashMap<>();
            node.put("status", app.getAuditStatus());
            node.put("label", AuditStatus.label(app.getAuditStatus()));
            node.put("active", true);
            node.put("rejectReason", app.getRejectReason());
            timeline.add(node);
            return timeline;
        }
        for (int i = 0; i < AuditStatus.TIMELINE.size(); i++) {
            String status = AuditStatus.TIMELINE.get(i);
            Map<String, Object> node = new HashMap<>();
            node.put("status", status);
            node.put("label", AuditStatus.label(status));
            node.put("done", i < currentIdx || status.equals(app.getAuditStatus()));
            node.put("active", status.equals(app.getAuditStatus()));
            timeline.add(node);
        }
        return timeline;
    }

    /** 写入一条审批日志，记录状态变更 */
    private void saveAuditLog(Long appId, Long auditorId, String action, String opinion,
                              String from, String to) {
        AuditLog log = new AuditLog();
        log.setAppId(appId);
        log.setAuditorId(auditorId);
        log.setAction(action);
        log.setOpinion(opinion);
        log.setFromStatus(from);
        log.setToStatus(to);
        auditLogMapper.insert(log);
    }

    /** 要求已登录，未登录抛 403 */
    private UserContext requireLogin() {
        UserContext ctx = UserContextHolder.get();
        if (ctx == null) throw new SecurityException("未登录");
        return ctx;
    }

    /** 要求已登录且角色匹配，否则抛 403 */
    private UserContext requireRole(String role) {
        UserContext ctx = requireLogin();
        if (!role.equals(ctx.getRoleCode())) throw new SecurityException("权限不足");
        return ctx;
    }
}
