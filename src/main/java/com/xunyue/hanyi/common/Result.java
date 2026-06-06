package com.xunyue.hanyi.common;

import lombok.Data;

/**
 * 统一接口返回格式封装类。
 * <p>
 * 本系统所有 Controller 接口均返回此类型，便于前端统一处理响应。
 * 前端约定：{@code code=200} 表示成功，其他值表示失败；
 * {@code message} 为提示文字（成功时通常为 "success"，失败时为具体原因）；
 * {@code data} 为业务数据，成功时可能有值，失败时一般为 null。
 * </p>
 * <p>
 * 使用示例：{@code return Result.ok(userList);} 或 {@code return Result.fail(400, "参数错误");}
 * </p>
 */
@Data
public class Result<T> {
    /** 状态码：200 成功，400 参数/业务错误，403 无权限，500 服务器错误 */
    private int code;
    /** 提示信息，供前端弹窗或页面展示 */
    private String message;
    /** 返回的业务数据，泛型 T 由具体接口决定，可为 null */
    private T data;

    /**
     * 构造成功响应并携带业务数据。
     *
     * @param data 要返回给前端的业务对象或集合
     * @param <T>  数据类型
     * @return code=200 的成功结果
     */
    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "success";
        r.data = data;
        return r;
    }

    /**
     * 构造成功响应但不返回业务数据（如删除、审批等只需告知成功的操作）。
     *
     * @param <T> 数据类型占位
     * @return code=200、data 为 null 的成功结果
     */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /**
     * 构造失败响应，默认使用 500 错误码。
     *
     * @param message 失败原因说明
     * @param <T>     数据类型占位
     * @return 失败结果，data 为 null
     */
    public static <T> Result<T> fail(String message) {
        Result<T> r = new Result<>();
        r.code = 500;
        r.message = message;
        return r;
    }

    /**
     * 构造失败响应，可自定义错误码（如 400、403）。
     *
     * @param code    HTTP 语义对应的业务错误码
     * @param message 失败原因说明
     * @param <T>     数据类型占位
     * @return 失败结果，data 为 null
     */
    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }
}
