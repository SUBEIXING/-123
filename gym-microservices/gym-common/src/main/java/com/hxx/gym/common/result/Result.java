package com.hxx.gym.common.result;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一返回结果
 */
@Data
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private int code;
    private String message;
    private T data;

    // ========== 成功 ==========
    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    // ========== 失败 ==========
    public static <T> Result<T> error(String message) {
        return error(500, message);
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /** @deprecated 请使用 error()，此方法保留向后兼容 */
    public static <T> Result<T> fail(String message) {
        return error(message);
    }

    /** @deprecated 请使用 error()，此方法保留向后兼容 */
    public static <T> Result<T> fail(int code, String message) {
        return error(code, message);
    }

    // ========== 常用错误快捷方法 ==========
    public static <T> Result<T> badRequest(String message) {
        return error(400, message);
    }

    public static <T> Result<T> unauthorized(String message) {
        return error(401, message);
    }

    public static <T> Result<T> forbidden(String message) {
        return error(403, message);
    }

    public static <T> Result<T> notFound(String message) {
        return error(404, message);
    }

    // ========== 分页结果 ==========
    @Data
    public static class PageResult<T> implements Serializable {
        private static final long serialVersionUID = 1L;
        private int code;
        private String message;
        private long total;
        private long page;
        private long size;
        private T data;

        public static <T> PageResult<T> of(long total, long page, long size, T data) {
            PageResult<T> result = new PageResult<>();
            result.setCode(200);
            result.setMessage("success");
            result.setTotal(total);
            result.setPage(page);
            result.setSize(size);
            result.setData(data);
            return result;
        }
    }
}
