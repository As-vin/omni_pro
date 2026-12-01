package com.as.ky.omniscient.entity.enums;

import lombok.Getter;

/**
 * @ClassName SystemErrorCode
 * @Description TODO 系统内部错误码枚举  格式: S-XX-XXX
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Getter
public enum SystemErrorCode {

    // ================== 系统通用错误 S-01-XXX ==================
    SYSTEM_SUCCESS("00000", "操作成功"),
    SYSTEM_ERROR("S-01-001", "系统执行出错"),

    // 系统配置错误 S-01-1XX
    SYSTEM_CONFIG_ERROR("S-01-101", "系统配置错误"),
    SYSTEM_CONFIG_MISSING("S-01-102", "系统配置缺失"),
    SYSTEM_CONFIG_INVALID("S-01-103", "系统配置无效"),

    // 系统资源错误 S-01-2XX
    SYSTEM_RESOURCE_EXHAUSTED("S-01-201", "系统资源耗尽"),
    SYSTEM_MEMORY_OVERFLOW("S-01-202", "系统内存溢出"),
    SYSTEM_DISK_FULL("S-01-203", "系统磁盘空间不足"),

    // 系统组件错误 S-01-3XX
    SYSTEM_COMPONENT_FAILURE("S-01-301", "系统组件故障"),
    SYSTEM_DEPENDENCY_ERROR("S-01-302", "系统依赖服务异常"),

    // ================== 网络通信错误 S-02-XXX ==================
    NETWORK_ERROR("S-02-001", "网络通信异常"),
    NETWORK_TIMEOUT("S-02-002", "网络连接超时"),
    NETWORK_CONNECTION_FAILED("S-02-003", "网络连接失败"),

    // SSL/TLS错误 S-02-1XX
    NETWORK_SSL_ERROR("S-02-101", "SSL/TLS握手失败"),
    NETWORK_CERTIFICATE_ERROR("S-02-102", "证书验证失败"),

    // ================== 系统安全错误 S-03-XXX ==================
    SECURITY_ERROR("S-03-001", "系统安全错误"),
    SECURITY_VALIDATION_FAILED("S-03-002", "安全校验失败"),

    // 防重放攻击 S-03-1XX
    SECURITY_REPLAY_ATTACK("S-03-101", "检测到重放攻击"),
    SECURITY_TIMESTAMP_EXPIRED("S-03-102", "请求时间戳过期"),

    // 防暴力破解 S-03-2XX
    SECURITY_TOO_MANY_ATTEMPTS("S-03-201", "尝试次数过多"),
    SECURITY_IP_BLOCKED("S-03-202", "IP地址已被限制"),

    // ================== 分布式系统错误 S-04-XXX ==================
    DISTRIBUTED_ERROR("S-04-001", "分布式系统错误"),
    DISTRIBUTED_LOCK_FAILED("S-04-002", "分布式锁获取失败"),
    DISTRIBUTED_TRANSACTION_ERROR("S-04-003", "分布式事务异常"),

    // 限流熔断 S-04-1XX
    RATE_LIMIT_EXCEEDED("S-04-101", "请求频率超过限制"),
    CIRCUIT_BREAKER_OPEN("S-04-102", "熔断器已打开");

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误描述
     */
    private final String message;

    SystemErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 通过code获取枚举
     */
    public static SystemErrorCode getByCode(String code) {
        for (SystemErrorCode errorCode : SystemErrorCode.values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return SYSTEM_ERROR;
    }
}
