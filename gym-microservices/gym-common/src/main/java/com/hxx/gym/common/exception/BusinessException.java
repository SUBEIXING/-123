package com.hxx.gym.common.exception;

/**
 * 业务异常
 */
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private int code = 500;

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }

    public int getCode() {
        return code;
    }

    /** 400 - 请求参数错误 */
    public static BusinessException badRequest(String message) {
        return new BusinessException(400, message);
    }

    /** 401 - 未认证 */
    public static BusinessException unauthorized(String message) {
        return new BusinessException(401, message);
    }

    /** 403 - 无权限 */
    public static BusinessException forbidden(String message) {
        return new BusinessException(403, message);
    }

    /** 404 - 资源不存在 */
    public static BusinessException notFound(String message) {
        return new BusinessException(404, message);
    }
}
