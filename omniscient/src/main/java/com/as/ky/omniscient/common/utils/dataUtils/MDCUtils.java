package com.as.ky.omniscient.common.utils.dataUtils;

import org.slf4j.MDC;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;

/**
 * @ClassName MDCUtils
 * @Description TODO  MDC工具类
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
public class MDCUtils {

    private MDCUtils() {
        // 防止实例化
    }

    /**
     * 设置跟踪ID
     */
    public static void setTraceId(String traceId) {
        if (traceId == null || traceId.isEmpty()) {
            traceId = generateTraceId();
        }
        MDC.put(LogConstants.TRACE_ID, traceId);
    }

    /**
     * 获取跟踪ID
     */
    public static String getTraceId() {
        return MDC.get(LogConstants.TRACE_ID);
    }

    /**
     * 设置用户ID
     */
    public static void setUserId(String userId) {
        MDC.put(LogConstants.USER_ID, userId);
    }

    /**
     * 设置请求ID
     */
    public static void setRequestId(String requestId) {
        MDC.put(LogConstants.REQUEST_ID, requestId);
    }

    /**
     * 设置模块
     */
    public static void setModule(String module) {
        MDC.put(LogConstants.MODULE, module);
    }

    /**
     * 设置操作类型
     */
    public static void setOperation(String operation) {
        MDC.put(LogConstants.OPERATION, operation);
    }

    /**
     * 设置执行时间
     */
    public static void setExecutionTime(long executionTime) {
        MDC.put(LogConstants.EXECUTION_TIME, String.valueOf(executionTime));
    }

    /**
     * 清理所有MDC
     */
    public static void clear() {
        MDC.clear();
    }

    /**
     * 生成跟踪ID
     */
    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 获取当前MDC上下文
     */
    public static Map<String, String> getCopyOfContextMap() {
        return MDC.getCopyOfContextMap();
    }

    /**
     * 设置MDC上下文
     */
    public static void setContextMap(Map<String, String> contextMap) {
        MDC.setContextMap(contextMap);
    }

    /**
     * 包装Runnable，传递MDC上下文
     */
    public static Runnable wrap(Runnable runnable) {
        Map<String, String> context = MDC.getCopyOfContextMap();
        return () -> {
            Map<String, String> previous = MDC.getCopyOfContextMap();
            if (context != null) {
                MDC.setContextMap(context);
            }
            try {
                runnable.run();
            } finally {
                if (previous != null) {
                    MDC.setContextMap(previous);
                } else {
                    MDC.clear();
                }
            }
        };
    }

    /**
     * 包装Callable，传递MDC上下文
     */
    public static <T> Callable<T> wrap(Callable<T> callable) {
        Map<String, String> context = MDC.getCopyOfContextMap();
        return () -> {
            Map<String, String> previous = MDC.getCopyOfContextMap();
            if (context != null) {
                MDC.setContextMap(context);
            }
            try {
                return callable.call();
            } finally {
                if (previous != null) {
                    MDC.setContextMap(previous);
                } else {
                    MDC.clear();
                }
            }
        };
    }
}
