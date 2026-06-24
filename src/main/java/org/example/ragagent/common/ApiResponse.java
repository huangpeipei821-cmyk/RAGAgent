package org.example.ragagent.common;

/**
 * 全局统一的 API 响应封装类
 * 用于规范后端与客户端的数据交互格式。
 */

public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    /**
     * 构建成功的响应对象
     * @param data 需要返回给前端的数据
     * @param <T>  数据类型
     * @return 状态为成功、携带数据的 ApiResponse 实例
     */
    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.message = "success";
        response.data = data;
        return response;
    }
    /**
     * 构建失败的响应对象
     * @param message 错误提示信息
     * @param <T>     数据类型
     * @return 状态为失败、无数据的 ApiResponse 实例
     */
    public static <T> ApiResponse<T> fail(String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.message = message;
        return response;
    }
    public boolean isSuccess() {
        return success;
    }
    public String getMessage() {
        return message;
    }
    public T getData() {
        return data;
    }
}
