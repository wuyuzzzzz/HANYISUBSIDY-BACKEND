package com.xunyue.hanyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xunyue.hanyi.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 审批日志表（audit_log）数据访问层。
 * <p>
 * 记录每次提交、审批、签收等操作，供进度时间轴和审计追溯使用。
 * 继承 BaseMapper 提供标准 CRUD；按 appId 查日志列表在 Service 层用 LambdaQueryWrapper 实现。
 * </p>
 */
@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {
}
