package org.clean.common.core;

import lombok.Getter;

/**
 * 响应结果码枚举
 */
@Getter
public enum ResultCode {

    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    CONFLICT(409, "数据冲突"),
    VALIDATION_FAILED(422, "参数校验失败"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),

    // 服务端错误
    INTERNAL_SERVER_ERROR(500, "系统内部错误"),
    BAD_GATEWAY(502, "网关错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),

    // 业务错误
    BIZ_ERROR(600, "业务处理失败"),
    USER_NOT_FOUND(601, "用户不存在"),
    USER_DISABLED(602, "用户已禁用"),
    INVALID_PASSWORD(603, "密码错误"),
    TOKEN_EXPIRED(604, "登录已过期"),
    ROLE_NOT_FOUND(605, "角色不存在"),
    PERMISSION_DENIED(606, "权限不足");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}