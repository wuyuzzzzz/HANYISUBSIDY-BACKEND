package com.xunyue.hanyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xunyue.hanyi.entity.SysAnnouncement;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统公告表（sys_announcement）数据访问层。
 * <p>
 * 管理员发布公告、首页和公共接口拉取已发布通知时使用。
 * 继承 BaseMapper，按 status、publishTime 排序等查询在 BatchService 中构造条件完成。
 * </p>
 */
@Mapper
public interface SysAnnouncementMapper extends BaseMapper<SysAnnouncement> {
}
