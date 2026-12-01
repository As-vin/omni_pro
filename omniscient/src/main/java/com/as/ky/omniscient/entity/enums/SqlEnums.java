package com.as.ky.omniscient.entity.enums;

/**
 * @ClassName SqlEnums
 * @Description SQL ID枚举类，统一管理所有SQL语句的标识符
 * @Author ***shenjinwen***
 * @Date 2025/12/10
 * @Version 1.0
 */
public enum SqlEnums {

    // 用户相关SQL
    CHECK_USERNAME_EXISTS("CHECK_USERNAME_EXISTS", "检查用户名是否存在"),
    CHECK_IDCARD_EXISTS("CHECK_IDCARD_EXISTS", "检查身份证号是否存在"),
    INSERT_USER_INFO("INSERT_USER_INFO", "插入用户数据"),
    QUERY_USER_BY_LOGINNAME("QUERY_USER_BY_LOGINNAME", "根据登录名查询用户"),
    QUERY_USER_BY_ID("QUERY_USER_BY_ID", "根据用户ID查询用户"),
    QUERY_USER_DETAIL("QUERY_USER_DETAIL", "查询用户详情"),
    QUERY_ALL_USERS_PAGE("QUERY_ALL_USERS_PAGE", "分页查询所有用户"),
    UPDATE_USER_PASSWORD("UPDATE_USER_PASSWORD", "更新用户密码"),
    UPDATE_USER_INFO("UPDATE_USER_INFO", "更新用户信息"),
    UPDATE_LAST_LOGIN_TIME("UPDATE_LAST_LOGIN_TIME", "更新最后登录时间"),
    DELETE_USER_LOGICAL("DELETE_USER_LOGICAL", "逻辑删除用户"),

    // 安全问题相关SQL
    BATCH_INSERT_SECURITY_QUESTIONS("BATCH_INSERT_SECURITY_QUESTIONS", "批量插入安全问题"),
    QUERY_SECURITY_QUESTIONS("QUERY_SECURITY_QUESTIONS", "查询用户安全问题"),
    QUERY_SECURITY_QUESTION_BY_USER_AND_QUESTION("QUERY_SECURITY_QUESTION_BY_USER_AND_QUESTION", "根据用户和问题查询安全问题"),
    DELETE_SECURITY_QUESTIONS("DELETE_SECURITY_QUESTIONS", "删除安全问题"),

    // 密码相关SQL
    INSERT_PASSWORD_EXPIRY("INSERT_PASSWORD_EXPIRY", "插入密码期限记录"),
    QUERY_PASSWORD_EXPIRY("QUERY_PASSWORD_EXPIRY", "查询密码期限记录"),
    UPDATE_PASSWORD_EXPIRY("UPDATE_PASSWORD_EXPIRY", "更新密码期限记录"),
    INSERT_PASSWORD_HISTORY("INSERT_PASSWORD_HISTORY", "插入密码历史记录"),
    QUERY_PASSWORD_HISTORY("QUERY_PASSWORD_HISTORY", "查询密码历史记录");

    private final String sqlId;
    private final String description;

    SqlEnums(String sqlId, String description) {
        this.sqlId = sqlId;
        this.description = description;
    }

    public String getSqlId() {
        return sqlId;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据SQL ID获取枚举值
     */
    public static SqlEnums getBySqlId(String sqlId) {
        for (SqlEnums sqlEnum : values()) {
            if (sqlEnum.getSqlId().equals(sqlId)) {
                return sqlEnum;
            }
        }
        return null;
    }

    /**
     * 检查SQL ID是否存在
     */
    public static boolean containsSqlId(String sqlId) {
        return getBySqlId(sqlId) != null;
    }
}