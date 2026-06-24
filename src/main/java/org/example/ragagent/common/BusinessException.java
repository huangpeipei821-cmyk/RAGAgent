package org.example.ragagent.common;
/**
 * 全局业务异常类
 * 用于在代码中主动抛出业务逻辑错误（如：文件为空、检索失败等）。
 * 继承 RuntimeException，这样调用时就不需要强制写 try-catch 捕获。
 */
public class BusinessException extends RuntimeException {
    /**
     * 抛出普通的业务报错信息
     * * @param message 错误提示（最终会通过 ApiResponse 的 fail 方法发给前端）
     */
    public BusinessException(String message) {
        super(message);
    }
    /**
     * 包装系统底层的真实报错
     * * @param message 业务层的错误提示
     * @param cause   底层的真实异常（保留原始堆栈，方便后台查日志）
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}