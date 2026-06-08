package com.xunyue.hanyi.config;

import com.xunyue.hanyi.common.Result;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 * <p>
 * 使用 {@code @RestControllerAdvice} 拦截所有 Controller 抛出的异常，
 * 统一转换为 {@link Result} 格式返回，避免前端收到 Spring 默认的 HTML 错误页。
 * HTTP 状态码与 Result.code 保持一致，便于前端根据 code 做提示。
 * </p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务参数错误，如「批次未开放」「申请不存在」等。
     * Service 层通常通过 {@code throw new IllegalArgumentException("...")} 触发。
     *
     * @param e 非法参数异常
     * @return code=400 的失败结果
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleIllegal(IllegalArgumentException e) {
        return Result.fail(400, e.getMessage());
    }

    /**
     * 处理权限不足，如学生访问管理员接口、非辅导员做初审等。
     *
     * @param e 安全异常
     * @return code=403 的失败结果
     */
    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleSecurity(SecurityException e) {
        return Result.fail(403, e.getMessage());
    }

    /**
     * 处理表单校验失败，如登录时用户名为空（{@code @NotBlank} 等注解触发）。
     * 只取第一个字段错误信息返回，避免一次返回过多提示。
     *
     * @param e 参数校验异常
     * @return code=400 的失败结果，message 为第一个校验失败字段的提示
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getDefaultMessage())
                .orElse("参数校验失败");
        return Result.fail(400, msg);
    }

    /**
     * 兜底处理其他未预料的异常（如空指针、数据库连接失败等）。
     * 生产环境可考虑记录日志并返回通用提示，避免泄露内部细节。
     *
     * @param e 任意异常
     * @return code=500 的失败结果
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleGeneral(Exception e) {
        return Result.fail(e.getMessage());
    }
}
