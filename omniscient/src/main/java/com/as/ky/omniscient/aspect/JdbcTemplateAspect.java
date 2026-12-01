package com.as.ky.omniscient.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @ClassName JdbcTemplateAspect
 * @Description TODO SQL执行监控切面,监控所有JdbcTemplate方法的执行
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Aspect
@Component
@ConditionalOnProperty(name = "sql.monitor.enabled", havingValue = "true", matchIfMissing = true)
public class    JdbcTemplateAspect {
    private static final Logger logger = LoggerFactory.getLogger("SQL-MONITOR");

    // 排除SQL语句中包含[db_sql]表的日志打印
    private static final List<String> EXCLUDED_TABLES = Arrays.asList(
            "SELECT 1", "db_sql", "DB_SQL"
    );

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    // 新增：匹配#{参数名}的正则表达式（适配动态SQL模板）
    private static final Pattern PARAM_PATTERN = Pattern.compile("#\\{([^}]+)\\}");

    /**
     * 切点：拦截JdbcTemplate的所有public方法
     */
    @Pointcut("execution(public * org.springframework.jdbc.core.JdbcTemplate.*(..))")
    public void jdbcTemplateMethods() {}

    /**
     * 切点：拦截NamedParameterJdbcTemplate的所有public方法
     */
    @Pointcut("execution(public * org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate.*(..))")
    public void namedParameterJdbcTemplateMethods() {}

    /**
     * 切点：监听带有@MonitorSql注解的方法
     */
    @Pointcut("@annotation(com.as.ky.omniscient.common.annotation.MonitorSql)")
    public void monitorSqlAnnotation() {}

    private boolean shouldExcludeSql(String sql) {
        if (sql == null) return false;
        String upperSql = sql.toUpperCase();
        for (String table : EXCLUDED_TABLES) {
            if (upperSql.contains(table.toUpperCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 环绕通知：监控SQL执行
     */
    @Around("jdbcTemplateMethods() || namedParameterJdbcTemplateMethods() || monitorSqlAnnotation()")
    public Object monitorSqlExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();

        // 记录开始时间
        long startTime = System.currentTimeMillis();

        // 提取SQL信息
        SqlInfo sqlInfo = extractSqlInfo(methodName, args, className);

        // 如果SQL为空，直接执行不记录日志
        if (sqlInfo.getSql() == null || sqlInfo.getSql().isEmpty()) {
            // 直接执行原方法，不记录日志
            return joinPoint.proceed();
        }
        // 生成最终执行的SQL（替换所有#{参数}占位符）
        String finalSql = generateFinalSql(sqlInfo.getSql(), sqlInfo.getParams());
        sqlInfo.setFinalSql(finalSql); // 新增finalSql字段存储最终SQL

        // 过滤特定表的SQL
        if (!shouldExcludeSql(finalSql)) {
            // 打印SQL开始信息
            logSqlStart(methodName, className, sqlInfo);
        }

        try {
            // 执行原方法
            Object result = joinPoint.proceed();
//            // 计算耗时
//            long costTime = System.currentTimeMillis() - startTime;
//            // 过滤特定表的SQL
//            if (!shouldExcludeSql(finalSql)) {
//                // 打印SQL结果信息
//                logSqlResult(methodName, className, result, costTime, sqlInfo);
//            }
            return result;

        } catch (Throwable e) {
            // 计算耗时
            long costTime = System.currentTimeMillis() - startTime;

            // 检查是否是查询结果为空的异常
            boolean isQueryEmptyException = isQueryEmptyException(e);

            if (!isQueryEmptyException) {
                // 如果不是查询结果为空的异常，打印SQL错误信息
                logSqlError(methodName, className, e, costTime, sqlInfo);
            } else {
                // 如果是查询结果为空的异常，可以记录为正常情况（可选）
                if (!shouldExcludeSql(finalSql)) {
                    logSqlEmptyResult(methodName, className, costTime, sqlInfo);
                }
            }

            throw e;
        }
    }

    // 替换SQL模板中的#{参数}为实际值，生成最终执行的SQL
    private String generateFinalSql(String sqlTemplate, Object params) {
        if (sqlTemplate == null || params == null) {
            return sqlTemplate;
        }
        String finalSql = sqlTemplate;
        Matcher matcher = PARAM_PATTERN.matcher(finalSql);

        // 处理Map类型参数
        if (params instanceof Map) {
            Map<?, ?> paramMap = (Map<?, ?>) params;
            while (matcher.find()) {
                String paramName = matcher.group(1).trim();
                Object value = paramMap.get(paramName);
                String valueStr = formatValue(value);
                finalSql = finalSql.replace("#{" + paramName + "}", valueStr);
            }
        }
        // 处理SqlParameterSource类型参数（NamedParameterJdbcTemplate）
        else if (params instanceof SqlParameterSource) {
            SqlParameterSource paramSource = (SqlParameterSource) params;
            while (matcher.find()) {
                String paramName = matcher.group(1).trim();
                if (paramSource.hasValue(paramName)) {
                    Object value = paramSource.getValue(paramName);
                    String valueStr = formatValue(value);
                    finalSql = finalSql.replace("#{" + paramName + "}", valueStr);
                }
            }
        }
        // 清理多余空格，优化显示
        return finalSql.replaceAll("\\s+", " ").trim();
    }

    /**
     * 判断是否是查询结果为空的异常
     */
    private boolean isQueryEmptyException(Throwable e) {
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof EmptyResultDataAccessException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    /**
     * 记录查询结果为空的日志
     */
    private void logSqlEmptyResult(String methodName, String className, long costTime, SqlInfo sqlInfo) {
        if (logger.isInfoEnabled()) {
            String logMsg = String.format("SQL执行完成 [空结果] - 类: %s, 方法: %s, SQL: %s, 耗时: %dms",
                    className, methodName,
                    sqlInfo.getFinalSql() != null ? sqlInfo.getFinalSql() : sqlInfo.getSql(),
                    costTime);
            logger.info(logMsg);
        }
    }

    /**
     * 提取SQL信息 - 增强版，支持多种参数类型
     */
    private SqlInfo extractSqlInfo(String methodName, Object[] args, String className) {
        SqlInfo sqlInfo = new SqlInfo();
        sqlInfo.setMethodName(methodName);
        sqlInfo.setClassName(className);

        try {
            // 根据不同的模板类型提取信息
            if (className.contains("NamedParameterJdbcTemplate")) {
                extractFromNamedParameterJdbcTemplate(sqlInfo, args);
            } else if (className.contains("JdbcTemplate")) {
                extractFromJdbcTemplate(sqlInfo, args);
            } else {
                // 其他类型，尝试通用提取
                extractGenericSqlInfo(sqlInfo, args);
            }
        } catch (Exception e) {
            logger.warn("提取SQL信息失败: {}", e.getMessage());
        }

        return sqlInfo;
    }

    /**
     * 从NamedParameterJdbcTemplate提取SQL信息
     */
    private void extractFromNamedParameterJdbcTemplate(SqlInfo sqlInfo, Object[] args) {
        if (args.length >= 1 && args[0] instanceof String) {
            String sql = (String) args[0];
            sqlInfo.setSql(sql);
            sqlInfo.setFormattedSql(formatSql(sql));

            // 处理参数
            if (args.length >= 2) {
                Object paramObj = args[1];
                if (paramObj instanceof SqlParameterSource) {
                    SqlParameterSource paramSource = (SqlParameterSource) paramObj;
                    sqlInfo.setParams(extractNamedParameters(paramSource));
                } else if (paramObj instanceof Map) {
                    sqlInfo.setParams(extractMapParameters((Map<?, ?>) paramObj));
                } else if (paramObj instanceof Object[]) {
                    sqlInfo.setParams((Object[]) paramObj);
                }
            }
        }
    }

    /**
     * 从JdbcTemplate提取SQL信息
     */
    private void extractFromJdbcTemplate(SqlInfo sqlInfo, Object[] args) {
        if (args.length >= 1 && args[0] instanceof String) {
            String sql = (String) args[0];
            sqlInfo.setSql(sql);
            sqlInfo.setFormattedSql(formatSql(sql));

            // 处理参数
            if (args.length > 1) {
                // 跳过第一个参数（SQL字符串）
                Object[] sqlArgs = new Object[args.length - 1];
                System.arraycopy(args, 1, sqlArgs, 0, sqlArgs.length);
                sqlInfo.setParams(sqlArgs);
            }
        }
    }

    /**
     * 通用SQL信息提取
     */
    private void extractGenericSqlInfo(SqlInfo sqlInfo, Object[] args) {
        // 查找第一个String参数作为SQL
        for (Object arg : args) {
            if (arg instanceof String) {
                String sql = (String) arg;
                if (sql.trim().toUpperCase().startsWith("SELECT") ||
                        sql.trim().toUpperCase().startsWith("INSERT") ||
                        sql.trim().toUpperCase().startsWith("UPDATE") ||
                        sql.trim().toUpperCase().startsWith("DELETE")) {
                    sqlInfo.setSql(sql);
                    sqlInfo.setFormattedSql(formatSql(sql));
                    break;
                }
            }
        }

        // 如果没有找到SQL，使用第一个参数（如果有）
        if (sqlInfo.getSql() == null && args.length > 0) {
            sqlInfo.setSql(String.valueOf(args[0]));
        }
    }

    /**
     * 提取命名参数
     */
    private Map<String, Object> extractNamedParameters(SqlParameterSource paramSource) {
        Map<String, Object> params = new HashMap<>();
        try {
            // 使用反射获取参数值
            Method getParameterNamesMethod = paramSource.getClass().getMethod("getParameterNames");
            String[] paramNames = (String[]) getParameterNamesMethod.invoke(paramSource);

            for (String paramName : paramNames) {
                Object value = paramSource.getValue(paramName);
                params.put(paramName, value);
            }
        } catch (Exception e) {
            // 如果反射失败，尝试其他方式
            logger.debug("无法通过反射获取命名参数: {}", e.getMessage());
        }
        return params;
    }

    /**
     * 提取Map参数
     */
    private Map<String, Object> extractMapParameters(Map<?, ?> map) {
        Map<String, Object> params = new HashMap<>();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            params.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        return params;
    }

    /**
     * 打印SQL开始信息 - 优化版
     */
    private void logSqlStart(String methodName, String className, SqlInfo sqlInfo) {
        if (logger.isDebugEnabled()) {
            StringBuilder logMsg = new StringBuilder();
            logMsg.append("\n").append("┌─ SQL执行开始 ────────────────────────────");
            logMsg.append(" 时间: ").append(sdf.format(new Date()));
//            logMsg.append("\n").append("│ 类名: ").append(className);
//            logMsg.append("\n").append("│ 方法: ").append(methodName);

            if (sqlInfo.getSql() != null) {
                logMsg.append("\n").append("│ SQL语句: ");
                String formattedSql = sqlInfo.getFinalSql() != null ? sqlInfo.getFinalSql() : sqlInfo.getSql();
                if (formattedSql != null && formattedSql.contains("\n")) {
                    // 多行SQL
                    String[] lines = formattedSql.split("\n");
                    for (String line : lines) {
                        logMsg.append("\n").append("   ").append(line);
                    }
                } else {
                    // 单行SQL
                    logMsg.append("\n").append("   ").append(formattedSql);
                }
            }

            // 处理参数显示
            if (sqlInfo.getParams() != null) {
                logMsg.append("\n").append("│ 参数: ");
                if (sqlInfo.getParams() instanceof Map) {
                    Map<?, ?> paramMap = (Map<?, ?>) sqlInfo.getParams();
                    if (!paramMap.isEmpty()) {
                        for (Map.Entry<?, ?> entry : paramMap.entrySet()) {
                            logMsg.append("\n").append("│   ")
                                    .append(entry.getKey()).append(" = ")
                                    .append(formatValue(entry.getValue()));
                        }
                    } else {
                        logMsg.append("\n").append("│   无");
                    }
                } else if (sqlInfo.getParams() instanceof Object[]) {
                    Object[] params = (Object[]) sqlInfo.getParams();
                    if (params.length > 0) {
                        for (int i = 0; i < params.length; i++) {
                            logMsg.append("\n").append("│   [").append(i).append("] = ")
                                    .append(formatValue(params[i]));
                        }
                    } else {
                        logMsg.append("\n").append("│   无");
                    }
                }
            } else {
                logMsg.append("\n").append("│ 参数: 无");
            }

            logMsg.append("\n").append("└─────────────────────────────────────────────────────────────────────");
            logger.debug(logMsg.toString());
        }
    }

    /**
     * 格式化参数值
     */
    private String formatValue(Object value) {
        if (value == null) {
            return "null";
        }

        if (value instanceof String) {
            return "'" + value + "'";
        }

        if (value instanceof Date) {
            return "'" + sdf.format((Date) value) + "'";
        }

        return String.valueOf(value);
    }

    /**
     * 打印SQL结果信息
     */
    private void logSqlResult(String methodName, String className, Object result, long costTime, SqlInfo sqlInfo) {
        if (logger.isDebugEnabled()) {
            StringBuilder logMsg = new StringBuilder();
            logMsg.append("\n").append("┌─ SQL执行成功 ─────────────────────────────────────");
            logMsg.append(" 耗时: ").append(costTime).append(" ms");
//            logMsg.append("\n").append("│ 类名: ").append(className);
//            logMsg.append("\n").append("│ 方法: ").append(methodName);

            // 显示SQL（简短版）
            if (sqlInfo.getFinalSql() != null) {
                String shortSql = sqlInfo.getFinalSql();
                if (shortSql.length() > 100) {
                    shortSql = shortSql.substring(0, 100) + "...";
                }
                logMsg.append("\n").append("│ SQL: ").append(shortSql);
            }

            // 根据返回类型处理结果
            String resultInfo = processResultInfo(result);
            if (!resultInfo.isEmpty()) {
                logMsg.append("\n").append(resultInfo);
            }

            logMsg.append("\n").append("└─────────────────────────────────────────────────────────────────────\n");
            logger.debug(logMsg.toString());
        }
    }

    /**
     * 处理返回结果信息
     */
    private String processResultInfo(Object result) {
        if (result == null) {
            return "│ 返回: null";
        }

        StringBuilder resultBuilder = new StringBuilder();

        if (result instanceof Integer) {
            int rows = (Integer) result;
            resultBuilder.append("│ 影响行数: ").append(rows);

        } else if (result instanceof int[]) {
            int[] batchResult = (int[]) result;
            int total = Arrays.stream(batchResult).sum();
            resultBuilder.append("│ 批量操作结果: ")
                    .append(Arrays.toString(batchResult))
                    .append("\n│ 总行数: ").append(total);

        } else if (result instanceof List) {
            List<?> list = (List<?>) result;
            resultBuilder.append("│ 返回记录数: ").append(list.size());

        } else if (result instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) result;
            resultBuilder.append("│ 返回字段数: ").append(map.size());

        } else {
            resultBuilder.append("│ 返回类型: ").append(result.getClass().getSimpleName());
        }

        return resultBuilder.toString();
    }

    /**
     * 打印SQL错误信息
     */
    private void logSqlError(String methodName, String className, Throwable e, long costTime, SqlInfo sqlInfo) {
        StringBuilder logMsg = new StringBuilder();
        logMsg.append("\n").append("┌─ SQL执行失败 ────────────────────────────────────────────────────");
        logMsg.append("\n").append("│ 耗时: ").append(costTime).append(" ms");
        logMsg.append("\n").append("│ 类名: ").append(className);
        logMsg.append("\n").append("│ 方法: ").append(methodName);

        if (sqlInfo.getFinalSql() != null) {
            logMsg.append("\n").append("│ SQL: ").append(sqlInfo.getFinalSql());
        }else if (sqlInfo.getSql() != null) {
            logMsg.append("\n").append("│ SQL: ").append(sqlInfo.getSql());
        }

        if (sqlInfo.getParams() != null) {
            logMsg.append("\n").append("│ 参数: ").append(sqlInfo.getParams().toString());
        }

        logMsg.append("\n").append("│ 错误: ").append(e.getMessage());
        logMsg.append("\n").append("└─────────────────────────────────────────────────────────────────────\n");

        logger.error(logMsg.toString(), e);
    }

    /**
     * 美化SQL格式
     */
    private String formatSql(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return sql;
        }

        // 简化处理，只添加关键词换行
        String formatted = sql
                .replaceAll("(?i)\\b(SELECT)\\b", "\n$1 ")
                .replaceAll("(?i)\\b(FROM)\\b", "\n$1 ")
                .replaceAll("(?i)\\b(WHERE)\\b", "\n$1 ")
                .replaceAll("(?i)\\b(ORDER BY)\\b", "\n$1 ")
                .replaceAll("(?i)\\b(GROUP BY)\\b", "\n$1 ")
                .replaceAll("(?i)\\b(JOIN)\\b", "\n$1 ")
                .replaceAll("(?i)\\b(LEFT)\\b", "\n$1")
                .replaceAll("(?i)\\b(RIGHT)\\b", "\n$1")
                .replaceAll("(?i)\\b(INNER)\\b", "\n$1")
                .replaceAll("(?i)\\b(ON)\\b", "\n$1 ")
                .replaceAll("(?i)\\b(AND)\\b", "\n  $1 ")
                .replaceAll("(?i)\\b(OR)\\b", "\n  $1 ")
                .trim();

        // 移除多余的换行
        formatted = formatted.replaceAll("\n\\s*\n", "\n");

        return formatted;
    }

    /**
     * SQL信息封装类
     */
    static class SqlInfo {
        private String className;
        private String methodName;
        private String sql;
        private String finalSql; // 替换参数后的最终SQL
        private String formattedSql;
        private Object params;

        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }
        public String getMethodName() { return methodName; }
        public void setMethodName(String methodName) { this.methodName = methodName; }
        public String getSql() { return sql; }
        public void setSql(String sql) { this.sql = sql; }
        public String getFinalSql() { return finalSql; }
        public void setFinalSql(String finalSql) { this.finalSql = finalSql; }
        public String getFormattedSql() { return formattedSql; }
        public void setFormattedSql(String formattedSql) { this.formattedSql = formattedSql; }
        public Object getParams() { return params; }
        public void setParams(Object params) { this.params = params; }
    }
}