package com.as.ky.omniscient.entity.enums;

import lombok.Getter;

/**
 * @ClassName ErrorCode
 * @Description TODO 聚合错误码枚举  整合所有错误码，提供统一查询接口
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Getter
public enum ErrorCode {

    // ================== 系统通用错误 S-01-XXX ==================
    SYSTEM_ERROR("S-01-001", "系统执行出错"),
    // ================== 网络通信错误 S-02-XXX ==================
    NETWORK_ERROR("S-02-001", "网络通信异常"),
    NETWORK_TIMEOUT("S-02-002", "网络连接超时"),
    NETWORK_CONNECTION_FAILED("S-02-003", "网络连接失败"),

    // ================== 参数校验错误 A-01-XXX ==================
    PARAM_ERROR("A-01-002", "请求参数错误"),
    PARAM_MISSING("A-01-003", "缺少必要参数"),
    PARAM_FORMAT_ERROR("A-01-004", "参数格式错误"),
    PARAM_VALIDATE_FAILED("A-01-005", "参数校验失败"),
    PARAM_TYPE_ERROR("A-01-006", "参数类型错误"),
    PARAM_RANGE_ERROR("A-01-007", "参数范围错误"),
    // 数据校验 A-02-1XX
    DATA_VALIDATION_FAILED("A-02-101", "数据校验失败"),
    DATA_FORMAT_INVALID("A-02-102", "数据格式无效"),
    // ================== 操作错误 A-03-XXX ==================
    OPERATION_NOT_ALLOWED("A-03-001", "操作不允许"),
    OPERATION_FAILED("A-03-002", "操作失败"),
    OPERATION_TIMEOUT("A-03-003", "操作超时"),
    OPERATION_CONFLICT("A-03-004", "操作冲突"),
    OPERATION_REPEATED("A-03-005", "重复操作"),
    STATUS_INVALID("A-03-102", "状态无效"),
    // ================== 缓存操作错误 A-06-XXX ==================
    CACHE_ERROR("A-06-001", "缓存操作错误"),
    CACHE_READ_ERROR("A-06-002", "缓存读取错误"),
    CACHE_WRITE_ERROR("A-06-003", "缓存写入错误"),
    CACHE_DELETE_ERROR("A-06-004", "缓存删除错误"),

    // ================== 数据库连接错误 B-01-XXX ==================
    DB_CONNECTION_ERROR("B-01-002", "数据库连接错误"),
    DB_CONNECTION_TIMEOUT("B-01-003", "数据库连接超时"),
    // SQL执行 B-02-1XX
    SQL_EXECUTION_ERROR("B-02-101", "SQL执行错误"),
    SQL_SELECT_ERROR("B-02-102", "SQL查询错误"),
    SQL_INSERT_ERROR("B-02-103", "SQL新增错误"),
    SQL_UPDATE_ERROR("B-02-104", "SQL修改错误"),
    SQL_DELETE_ERROR("B-02-105", "SQL删除错误"),
    SQL_EXECUTION_TIMEOUT("B-02-106", "SQL执行超时"),
    // ================== 数据库数据错误 B-04-XXX ==================
    DATA_NOT_FOUND("B-04-002", "数据不存在"),
    DATA_ALREADY_EXISTS("B-04-003", "数据已存在"),
    UNIQUE_CONSTRAINT_VIOLATION("B-04-103", "唯一约束违反"),
    TABLE_NOT_FOUND("B-08-102", "表不存在"),
    COLUMN_NOT_FOUND("B-08-104", "列不存在"),
    COLUMN_TYPE_ERROR("B-08-105", "列类型错误"),
    INDEX_NOT_FOUND("B-08-202", "索引不存在"),


    // ================== 消息发送错误 M-01-XXX ==================
    TODO_SEND_FAILED("M-01-101", "待办发送失败"),
    TODO_RECEIVER_INVALID("M-01-102", "待办接收方无效"),
    TODO_CONTENT_EMPTY("M-01-103", "待办内容为空"),
    TODO_CONTENT_TOO_LONG("M-01-104", "待办内容过长"),

    // ================== 文件上传错误 F-01-XXX ==================
    FILE_UPLOAD_FAILED("F-01-002", "文件上传失败"),
    FILE_TOO_LARGE("F-01-003", "文件大小超过限制"),
    FILE_TYPE_NOT_SUPPORTED("F-01-004", "文件类型不支持"),
    FILE_NAME_INVALID("F-01-005", "文件名无效"),
    FILE_EMPTY("F-01-006", "文件为空"),
    FILE_SAVE_FAILED("F-02-002", "文件保存失败"),
    FILE_READ_FAILED("F-02-003", "文件读取失败"),
    FILE_DELETE_FAILED("F-02-004", "文件删除失败"),
    FILE_NOT_FOUND("F-02-005", "文件不存在"),

    // ================== 用户认证错误 U-01-XXX ==================
    TOKEN_EXPIRED_CODE("U-01-001", "登录已过期，请重新登录"),
    USER_AUTH_FAILED("U-01-002", "用户认证失败"),
    USER_CREDENTIAL_INVALID("U-01-003", "用户名或密码错误"),
    USER_ACCOUNT_DISABLED("U-01-004", "用户账户已禁用"),
    USER_ACCOUNT_LOCKED("U-01-005", "用户账户已锁定"),
    USER_ACCOUNT_EXPIRED("U-01-006", "用户账户已过期"),
    USER_CREDENTIAL_EXPIRED("U-01-007", "用户凭证已过期"),
    // 注册相关 U-01-1XX
    USER_REGISTER_FAILED("U-01-101", "用户注册失败"),
    USERNAME_ALREADY_EXISTS("U-01-102", "用户名已存在"),
    IDCARD_ALREADY_REGISTERED("U-01-103", "身份证号已存在"),
    PHONE_ALREADY_REGISTERED("U-01-104", "手机号已注册"),
    EMAIL_ALREADY_REGISTERED("U-01-105", "邮箱已注册"),

    // 密码相关 U-01-2XX
    PASSWORD_VALIDATE_FAILED("U-01-201", "密码验证失败"),
    PASSWORD_TOO_SIMPLE("U-01-202", "密码强度不足"),
    PASSWORD_EXPIRED("U-01-303", "密码已过期"),
    PASSWORD_HISTORY_REUSE("U-01-304", "不能使用最近用过的密码"),
    PASSWORD_RESET_FAILED("U-01-305", "密码重置失败"),

    // ================== 用户管理错误 U-02-XXX ==================
    USER_NOT_FOUND("U-02-001", "用户不存在"),
    // 用户信息相关 U-02-1XX
    USER_PROFILE_UPDATE_FAILED("U-02-101", "用户资料更新失败"),
    USER_AVATAR_UPLOAD_FAILED("U-02-102", "用户头像上传失败"),
    // ================== 权限与角色错误 U-03-XXX ==================
    PERMISSION_DENIED("U-03-001", "权限不足"),

    //成功
    SUCCESS("200", "执行成功");

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误描述
     */
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 通过code获取枚举
     */
    public static ErrorCode getByCode(String code) {
        for (ErrorCode errorCode : ErrorCode.values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return SYSTEM_ERROR;
    }
}
