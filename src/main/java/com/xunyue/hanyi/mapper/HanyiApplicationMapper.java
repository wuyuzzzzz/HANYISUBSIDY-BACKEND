package com.xunyue.hanyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xunyue.hanyi.entity.HanyiApplication;
import org.apache.ibatis.annotations.Mapper;

/**
 * 寒衣补助申请表（hanyi_application）数据访问层。
 * <p>
 * 继承 MyBatis-Plus 的 {@link BaseMapper}，自动提供按主键增删改查、
 * 条件构造器查询等常用方法，无需编写 XML。
 * 复杂统计（如尺码矩阵）在 ApplicationService 中通过 Wrapper 或内存聚合实现。
 * </p>
 */
@Mapper
public interface HanyiApplicationMapper extends BaseMapper<HanyiApplication> {
}
