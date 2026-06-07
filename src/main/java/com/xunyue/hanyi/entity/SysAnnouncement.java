package com.xunyue.hanyi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统公告实体，对应数据库表 sys_announcement。
 * <p>
 * 管理员发布的通知和政策说明，在首页和公共接口中展示。
 * 仅 status=1（已发布）的公告会对所有用户可见。
 * </p>
 */
@Data
@TableName("sys_announcement")
public class SysAnnouncement {
    /** 公告主键，自增 */
    @TableId(type = IdType.AUTO)
    private Long annId;
    /** 公告标题 */
    private String title;
    /** 公告正文内容 */
    private String content;
    /** 公告类型：NOTICE=通知，POLICY=政策文件 */
    private String annType;
    /** 发布人用户 ID，关联 sys_user.user_id */
    private Long publishBy;
    /** 发布时间 */
    private LocalDateTime publishTime;
    /** 发布状态：1=已发布，0=草稿或未发布 */
    private Integer status;
}
