package com.xunyue.hanyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xunyue.hanyi.entity.SubsidyBatch;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资助批次表（subsidy_batch）数据访问层。
 * <p>
 * 管理每学年/学期的寒衣补助申请窗口（开放时间、状态、预算等）。
 * BatchService 负责批次的列表、保存及查询当前 OPEN 批次供学生申请。
 * </p>
 */
@Mapper
public interface SubsidyBatchMapper extends BaseMapper<SubsidyBatch> {
}
