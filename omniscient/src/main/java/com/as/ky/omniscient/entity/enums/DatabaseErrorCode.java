package com.as.ky.omniscient.entity.enums;
import lombok.Getter;

/**
 * @ClassName DatabaseErrorCode
 * @Description TODO 数据库错误码枚举  格式: B-XX-XXX
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Getter
public enum DatabaseErrorCode {


    DB_UN_KNOWN_ERROR("B-01-001", "未知的数据库错误"),

    // ================== 数据库连接错误 B-01-XXX ==================
    DB_CONNECTION_ERROR("B-01-002", "数据库连接错误"),
    DB_CONNECTION_TIMEOUT("B-01-003", "数据库连接超时"),
    DB_CONNECTION_REFUSED("B-01-004", "数据库连接被拒绝"),
    DB_CONNECTION_LIMIT("B-01-005", "数据库连接数超限"),

    // ================== 数据库查询错误 B-02-XXX ==================
    DB_QUERY_ERROR("B-02-001", "数据库查询错误"),
    DB_QUERY_TIMEOUT("B-02-002", "数据库查询超时"),
    DB_QUERY_SYNTAX_ERROR("B-02-003", "数据库查询语法错误"),
    DB_QUERY_PERMISSION_DENIED("B-02-004", "数据库查询权限不足"),

    // SQL执行 B-02-1XX
    SQL_EXECUTION_ERROR("B-02-101", "SQL执行错误"),
    SQL_SELECT_ERROR("B-02-102", "SQL查询错误"),
    SQL_INSERT_ERROR("B-02-103", "SQL新增错误"),
    SQL_UPDATE_ERROR("B-02-104", "SQL修改错误"),
    SQL_DELETE_ERROR("B-02-105", "SQL删除错误"),
    SQL_EXECUTION_TIMEOUT("B-02-106", "SQL执行超时"),

    INDEX_MISSING("B-02-203", "索引缺失"),

    // ================== 数据库事务错误 B-03-XXX ==================
    DB_TRANSACTION_ERROR("B-03-001", "数据库事务错误"),
    TRANSACTION_ROLLBACK("B-03-002", "事务回滚"),
    TRANSACTION_TIMEOUT("B-03-003", "事务超时"),
    TRANSACTION_DEADLOCK("B-03-004", "事务死锁"),


    // ================== 数据库数据错误 B-04-XXX ==================
    DB_DATA_ERROR("B-04-001", "数据库数据错误"),
    DATA_NOT_FOUND("B-04-002", "数据不存在"),
    DATA_ALREADY_EXISTS("B-04-003", "数据已存在"),
    DATA_CONSTRAINT_VIOLATION("B-04-004", "数据约束违反"),

    // 数据完整性 B-04-1XX
    DATA_INTEGRITY_ERROR("B-04-101", "数据完整性错误"),
    FOREIGN_KEY_VIOLATION("B-04-102", "外键约束违反"),
    UNIQUE_CONSTRAINT_VIOLATION("B-04-103", "唯一约束违反"),
    NOT_NULL_VIOLATION("B-04-104", "非空约束违反"),
    CHECK_CONSTRAINT_VIOLATION("B-04-105", "检查约束违反"),

    // 数据格式 B-04-2XX
    DATA_FORMAT_ERROR("B-04-201", "数据格式错误"),
    DATA_TYPE_MISMATCH("B-04-202", "数据类型不匹配"),
    DATA_LENGTH_EXCEEDED("B-04-203", "数据长度超限"),
    DATA_ENCODING_ERROR("B-04-204", "数据编码错误"),

    // 数据一致性 B-04-3XX
    DATA_CONSISTENCY_ERROR("B-04-301", "数据一致性错误"),

    // ================== 数据库结构错误 B-08-XXX ==================
    // 表结构 B-08-1XX
    TABLE_STRUCTURE_ERROR("B-08-101", "表结构错误"),
    TABLE_NOT_FOUND("B-08-102", "表不存在"),
    TABLE_ALREADY_EXISTS("B-08-103", "表已存在"),
    COLUMN_NOT_FOUND("B-08-104", "列不存在"),
    COLUMN_TYPE_ERROR("B-08-105", "列类型错误"),

    // 索引结构 B-08-2XX
    INDEX_NOT_FOUND("B-08-202", "索引不存在"),
    INDEX_ALREADY_EXISTS("B-08-203", "索引已存在"),

    // 约束结构 B-08-3XX
    CONSTRAINT_NOT_FOUND("B-08-302", "约束不存在"),
    CONSTRAINT_ALREADY_EXISTS("B-08-303", "约束已存在"),

    // 数据加密 B-09-3XX
    DB_ENCRYPTION_ERROR("B-09-301", "数据库加密错误"),
    ENCRYPTION_FAILED("B-09-302", "数据加密失败"),
    DECRYPTION_FAILED("B-09-303", "数据解密失败"),
    ENCRYPTION_KEY_ERROR("B-09-304", "加密密钥错误");


    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误描述
     */
    private final String message;

    DatabaseErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 通过code获取枚举
     */
    public static DatabaseErrorCode getByCode(String code) {
        for (DatabaseErrorCode errorCode : DatabaseErrorCode.values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return DB_UN_KNOWN_ERROR;
    }
}
