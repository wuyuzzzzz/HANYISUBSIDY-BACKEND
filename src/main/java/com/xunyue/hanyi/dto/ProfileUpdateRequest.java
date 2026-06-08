package com.xunyue.hanyi.dto;

import lombok.Data;

/**
 * 学生修改个人信息的请求参数。
 * <p>
 * 学生只能在「个人中心」修改部分非核心字段；学号、学院、贫困等级等
 * 由教务或管理员维护，不在此接口开放修改。
 * </p>
 */
@Data
public class ProfileUpdateRequest {
    /** 联系电话 */
    private String phone;
    /** 银行卡号，用于补助发放 */
    private String bankCard;
    /** 专业名称 */
    private String major;
    /** 班级名称 */
    private String className;
}
