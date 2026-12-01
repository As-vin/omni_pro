package com.as.ky.omniscient.entity.enums;

import lombok.Getter;

/**
 * @ClassName DatabaseErrorCode
 * @Description TODO 用户服务错误码枚举  格式: U-XX-XXX
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Getter
public enum UserErrorCode {


    USER_UN_KNOWN_ERROR("U-01-001", "未知的用户信息错误"),

    // ================== 用户认证错误 U-01-XXX ==================
    USER_AUTH_FAILED("U-01-002", "用户认证失败"),
    USER_CREDENTIAL_INVALID("U-01-003", "用户名或密码错误"),
    USER_ACCOUNT_DISABLED("U-01-004", "用户账户已禁用"),
    USER_ACCOUNT_LOCKED("U-01-005", "用户账户已锁定"),
    USER_ACCOUNT_EXPIRED("U-01-006", "用户账户已过期"),
    USER_CREDENTIAL_EXPIRED("U-01-007", "用户凭证已过期"),

    // 注册相关 U-01-1XX
    USER_REGISTER_FAILED("U-01-101", "用户注册失败"),
    USERNAME_ALREADY_EXISTS("U-01-102", "用户名已存在"),
    PHONE_ALREADY_REGISTERED("U-01-103", "手机号已注册"),
    EMAIL_ALREADY_REGISTERED("U-01-104", "邮箱已注册"),

    // 密码相关 U-01-2XX
    PASSWORD_VALIDATE_FAILED("U-01-201", "密码验证失败"),
    PASSWORD_TOO_SIMPLE("U-01-202", "密码强度不足"),
    PASSWORD_EXPIRED("U-01-303", "密码已过期"),
    PASSWORD_HISTORY_REUSE("U-01-304", "不能使用最近用过的密码"),
    PASSWORD_RESET_FAILED("U-01-305", "密码重置失败"),

    // ================== 用户管理错误 U-02-XXX ==================
    USER_NOT_FOUND("U-02-001", "用户不存在"),
    USER_INFO_INCOMPLETE("U-02-002", "用户信息不完整"),
    USER_STATUS_INVALID("U-02-003", "用户状态无效"),

    // 用户信息相关 U-02-1XX
    USER_PROFILE_UPDATE_FAILED("U-02-101", "用户资料更新失败"),
    USER_AVATAR_UPLOAD_FAILED("U-02-102", "用户头像上传失败"),
    USER_SIGNATURE_INVALID("U-02-103", "用户签名无效"),

    // ================== 权限与角色错误 U-03-XXX ==================
    PERMISSION_DENIED("U-03-001", "权限不足"),
    ROLE_ASSIGN_FAILED("U-03-002", "角色分配失败"),

    // 角色管理 U-03-1XX
    ROLE_NOT_FOUND("U-03-101", "角色不存在"),
    ROLE_IN_USE("U-03-102", "角色正在被使用"),

    // 权限管理 U-03-2XX
    PERMISSION_NOT_FOUND("U-03-201", "权限不存在"),

    // ================== 会话与令牌错误 U-04-XXX ==================
    TOKEN_INVALID("U-04-001", "令牌无效"),
    TOKEN_EXPIRED("U-04-002", "令牌已过期"),
    TOKEN_MISSING("U-04-003", "令牌缺失"),

    // 会话管理 U-04-1XX
    SESSION_EXPIRED("U-04-101", "会话已过期"),
    SESSION_INVALID("U-04-102", "会话无效");

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误描述
     */
    private final String message;

    UserErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 通过code获取枚举
     */
    public static UserErrorCode getByCode(String code) {
        for (UserErrorCode errorCode : UserErrorCode.values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return USER_UN_KNOWN_ERROR;
    }
}
