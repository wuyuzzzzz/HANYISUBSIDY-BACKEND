package com.xunyue.hanyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xunyue.hanyi.entity.StudentProfile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学生档案表（student_profile）数据访问层。
 * <p>
 * 存储学号、班级、贫困等级、辅导员关联等；与 sys_user 通过 userId 关联。
 * ApplicationService 中大量通过 userId、counselorId 查询所辖学生及申请关联档案。
 * </p>
 */
@Mapper
public interface StudentProfileMapper extends BaseMapper<StudentProfile> {
}
