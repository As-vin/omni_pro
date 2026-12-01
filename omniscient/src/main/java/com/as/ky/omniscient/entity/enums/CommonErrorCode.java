package com.as.ky.omniscient.entity.enums;

import lombok.Getter;

/**
 * @ClassName DatabaseErrorCode
 * @Description TODO 通用业务错误码枚举  格式: A-XX-XXX
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Getter
public enum CommonErrorCode {


    UN_KNOWN_ERROR("A-01-001", "未知的错误类型"),

    // ================== 参数校验错误 A-01-XXX ==================
    PARAM_ERROR("A-01-002", "请求参数错误"),
    PARAM_MISSING("A-01-003", "缺少必要参数"),
    PARAM_FORMAT_ERROR("A-01-004", "参数格式错误"),
    PARAM_VALIDATE_FAILED("A-01-005", "参数校验失败"),
    PARAM_TYPE_ERROR("A-01-006", "参数类型错误"),
    PARAM_RANGE_ERROR("A-01-007", "参数范围错误"),

    // ================== 数据操作错误 A-02-XXX ==================
    DATA_NOT_FOUND("A-02-001", "数据不存在"),
    DATA_ALREADY_EXISTS("A-02-002", "数据已存在"),
    DATA_VERSION_CONFLICT("A-02-003", "数据版本冲突"),
    DATA_INTEGRITY_ERROR("A-02-004", "数据完整性错误"),

    // 数据校验 A-02-1XX
    DATA_VALIDATION_FAILED("A-02-101", "数据校验失败"),
    DATA_FORMAT_INVALID("A-02-102", "数据格式无效"),
    DATA_RELATIONSHIP_ERROR("A-02-103", "数据关系错误"),

    // ================== 操作错误 A-03-XXX ==================
    OPERATION_NOT_ALLOWED("A-03-001", "操作不允许"),
    OPERATION_FAILED("A-03-002", "操作失败"),
    OPERATION_TIMEOUT("A-03-003", "操作超时"),
    OPERATION_CONFLICT("A-03-004", "操作冲突"),
    OPERATION_REPEATED("A-03-005", "重复操作"),

    // 状态流转 A-03-1XX
    STATUS_TRANSITION_ERROR("A-03-101", "状态流转错误"),
    STATUS_INVALID("A-03-102", "状态无效"),
    STATUS_CONFLICT("A-03-103", "状态冲突"),

    // ================== 第三方服务错误 A-04-XXX ==================
    THIRD_PARTY_ERROR("A-04-001", "第三方服务异常"),
    THIRD_PARTY_TIMEOUT("A-04-002", "第三方服务超时"),
    THIRD_PARTY_LIMIT("A-04-003", "第三方服务限流"),
    THIRD_PARTY_AUTH_FAILED("A-04-004", "第三方服务认证失败"),

    // 第三方集成 A-04-1XX
    INTEGRATION_ERROR("A-04-101", "服务集成错误"),
    INTEGRATION_CONFIG_ERROR("A-04-102", "集成配置错误"),
    INTEGRATION_PROTOCOL_ERROR("A-04-103", "集成协议错误"),

    // ================== 缓存操作错误 A-06-XXX ==================
    CACHE_ERROR("A-06-001", "缓存操作错误"),
    CACHE_READ_ERROR("A-06-002", "缓存读取错误"),
    CACHE_WRITE_ERROR("A-06-003", "缓存写入错误"),
    CACHE_DELETE_ERROR("A-06-004", "缓存删除错误"),

    // 缓存失效 A-06-1XX
    CACHE_EXPIRED("A-06-101", "缓存已过期"),
    CACHE_MISS("A-06-102", "缓存未命中"),
    CACHE_INVALID("A-06-103", "缓存无效");

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误描述
     */
    private final String message;

    CommonErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 通过code获取枚举
     */
    public static CommonErrorCode getByCode(String code) {
        for (CommonErrorCode errorCode : CommonErrorCode.values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return UN_KNOWN_ERROR;
    }
}
