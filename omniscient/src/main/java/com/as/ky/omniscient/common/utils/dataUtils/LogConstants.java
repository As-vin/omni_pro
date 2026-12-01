package com.as.ky.omniscient.common.utils.dataUtils;

/**
 * @ClassName LogConstants
 * @Description TODO  日志相关常量
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
public class LogConstants {
    private LogConstants() {
        // 防止实例化
    }

    /**
     * 日志跟踪ID
     */
    public static final String TRACE_ID = "traceId";

    /**
     * 用户ID
     */
    public static final String USER_ID = "userId";

    /**
     * 请求ID
     */
    public static final String REQUEST_ID = "requestId";

    /**
     * 模块名称
     */
    public static final String MODULE = "module";

    /**
     * 操作类型
     */
    public static final String OPERATION = "operation";

    /**
     * 操作结果
     */
    public static final String RESULT = "result";

    /**
     * 执行时间
     */
    public static final String EXECUTION_TIME = "executionTime";

    /**
     * 日志级别
     */
    public static class Level {
        public static final String DEBUG = "DEBUG";
        public static final String INFO = "INFO";
        public static final String WARN = "WARN";
        public static final String ERROR = "ERROR";
    }

    /**
     * 业务模块
     */
    public static class Module {
        public static final String USER = "USER";
        public static final String ORDER = "ORDER";
        public static final String PRODUCT = "PRODUCT";
        public static final String PAYMENT = "PAYMENT";
        public static final String SYSTEM = "SYSTEM";
    }

    /**
     * 操作类型
     */
    public static class Operation {
        public static final String CREATE = "CREATE";
        public static final String UPDATE = "UPDATE";
        public static final String DELETE = "DELETE";
        public static final String QUERY = "QUERY";
        public static final String LOGIN = "LOGIN";
        public static final String LOGOUT = "LOGOUT";
    }
}
