package org.example.ragagent.common;

/**
 * 全局异常拦截器
 * 自动拦截所有的报错，并包装成标准的 ApiResponse 格式发给前端。
 * 防止后端报错时，前端页面直接看到一堆乱码或服务器崩溃的原始代码。
 */

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 拦截主动抛出的业务错误
     * 拦截前面我们写的 BusinessException（如：文件格式不对、检索失败等）。
     */
    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException exception) {
        return ApiResponse.fail(exception.getMessage());
    }
    /**
     * 拦截参数校验错误
     * 拦截接口请求参数不符合规范的情况（比如：前端漏传了某个必填字段）。
     * 这里的流式代码(stream)作用是：如果有多个参数报错，只提取第一个报错的具体字段和原因发给前端。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleValidationException(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("参数校验失败");

        return ApiResponse.fail(message);
    }

    /**
     * 拦截所有未知的系统崩溃（比如：空指针异常、数据库突然连不上了等）。
     * 确保即使代码写出了 bug，系统也不会彻底死机，而是体面地告诉前端“系统异常”。
     */
    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception exception) {
        return ApiResponse.fail("系统异常: " + exception.getMessage());
    }
}