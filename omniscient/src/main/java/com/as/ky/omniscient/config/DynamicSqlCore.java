package com.as.ky.omniscient.config;

import com.as.ky.omniscient.entity.enums.SqlEnums;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.mapping.SqlSource;
import org.apache.ibatis.parsing.XNode;
import org.apache.ibatis.parsing.XPathParser;
import org.apache.ibatis.scripting.xmltags.XMLScriptBuilder;
import org.apache.ibatis.session.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * @ClassName DatabaseConfig
 * @Description TODO 动态SQL核心处理类
 * @Author ***shenjinwen***
 * @Date 2025/12/10
 * @Version 1.0
 */
@Slf4j
@Component
@Transactional
public class DynamicSqlCore {
    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    // MyBatis配置（用于动态SQL解析）
    private final Configuration myBatisConfiguration;

    private static final List<String> USER_REQUIRED_SQL_IDS = Arrays.asList();

    // ===================== 初始化 =====================
    public DynamicSqlCore() {
        // 初始化MyBatis配置（用于动态SQL解析）
        this.myBatisConfiguration = new Configuration();
        this.myBatisConfiguration.getTypeAliasRegistry().registerAlias("map", Map.class);
    }

    // ===================== 原有核心逻辑 =====================
    // 查询SQL配置的固定SQL
    private static final String QUERY_SQL_BY_ID =
            "SELECT sql_id, sql_content, sql_type, status FROM DB_SQL WHERE sql_id = ? AND status = 1";

    // SQL缓存（5分钟刷新）
    private final Map<String, Map<String, Object>> sqlCache = new ConcurrentHashMap<>();

    /**
     * 初始化：项目启动时执行，初始化数据 或 验证数据库连接
     */
    @PostConstruct
    public void init() {
        log.info("动态SQL核心组件初始化");
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            log.info("数据库连接验证成功");
        } catch (Exception e) {
            log.error("数据库连接失败", e);
            throw new RuntimeException("数据库连接失败");
        }
    }

    /**
     * 预处理SQL：#{param} → :param
     */
    public String preprocessSql(String sql) {
        if (!StringUtils.hasText(sql)) {
            return sql;
        }
        String processedSql = sql.replaceAll("#\\{(\\w+)\\}", ":$1");
        log.debug("SQL预处理完成：原始= {}, 处理后= {}", sql, processedSql);
        return processedSql;
    }

    /**
     * 获取并验证SQL配置（解析动态标签）
     */
    public Map<String, Object> getAndValidateSql(String sqlId, Map<String, Object> params, String expectedType) {
        // 优先从缓存获取
        if (sqlCache.containsKey(sqlId)) {
            log.debug("从缓存获取SQL配置：sqlId={}", sqlId);
            Map<String, Object> cacheConfig = sqlCache.get(sqlId);
            // 重新解析动态SQL（参数可能变化）
            String rawSql = (String) cacheConfig.get("sql_content");
            String parsedSql = parseDynamicSql(rawSql, params);
            String processedSql = preprocessSql(parsedSql);
            cacheConfig.put("parsed_sql", parsedSql);
            cacheConfig.put("processed_sql", processedSql);
            return cacheConfig;
        }

        // 缓存未命中，从数据库查询
        try {
            // 1. 查询SQL配置
            Map<String, Object> sqlConfig = jdbcTemplate.queryForMap(QUERY_SQL_BY_ID, sqlId);
            // 2. 获取SQL内容、类型和状态
            String rawSqlContent = (String) sqlConfig.get("sql_content");
            String sqlType = (String) sqlConfig.get("sql_type");
            log.debug("找到SQL配置 - sqlId: {}, type: {}, 原始SQL长度: {}",
                    sqlId, sqlType, rawSqlContent != null ? rawSqlContent.length() : 0);

            // 3. 验证SQL类型（如果指定了期望类型）
            if (expectedType != null && !expectedType.equalsIgnoreCase(sqlType)) {
                String errorMsg = String.format("SQL类型错误！期望类型: %s，实际类型: %s，sqlId: %s",
                        expectedType, sqlType, sqlId);
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            // 4. 验证原始SQL内容
            if (!StringUtils.hasText(rawSqlContent)) {
                String errorMsg = String.format("SQL内容为空！sqlId: %s", sqlId);
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            // 解析动态SQL + 预处理参数
            String parsedSql = parseDynamicSql(rawSqlContent, params);
            log.debug("解析动态SQL完成 - sqlId: {}, 解析后SQL: {}", sqlId, parsedSql);

            // 5. 预处理参数格式（#{param} → :param）
            String processedSql = preprocessSql(parsedSql);

            // 6. 封装最终SQL到配置中
            sqlConfig.put("raw_sql", rawSqlContent);       // 原始SQL（带动态标签）
            sqlConfig.put("parsed_sql", parsedSql);        // 解析动态标签后的SQL
            sqlConfig.put("processed_sql", processedSql);  // 预处理参数后的最终执行SQL
            sqlCache.put(sqlId, sqlConfig);

            return sqlConfig;
        } catch (EmptyResultDataAccessException e) {
            log.error("SQL不存在或已禁用：sqlId= " + sqlId);
            throw new RuntimeException("SQL不存在或已禁用：sqlId= " + sqlId);
        } catch (DataAccessException e) {
            log.error("查询SQL配置失败：sqlId= " + sqlId);
            throw new RuntimeException("查询SQL配置失败：sqlId= " + sqlId, e);
        }
    }

    /**
     * 获取原始SQL配置（仅查询，不解析动态标签）
     */
    public Map<String, Object> getRawSqlConfig(String sqlId) {
        try {
            return jdbcTemplate.queryForMap(QUERY_SQL_BY_ID, sqlId);
        } catch (EmptyResultDataAccessException e) {
            throw new RuntimeException("SQL不存在或已禁用：sqlId= " + sqlId);
        }
    }

    /**
     * 构建命名参数源
     */
    public MapSqlParameterSource buildParamSource(Map<String, Object> params) {
        MapSqlParameterSource paramSource = new MapSqlParameterSource();
        if (params != null && !params.isEmpty()) {
            params.forEach((k, v) -> paramSource.addValue(k, v));
        }
        return paramSource;
    }

    /**
     * 构建批量参数源（兼容null参数）
     */
    public BatchSqlResult buildBatchParamSource(List<Map<String, Object>> batchParams, String rawSql) {
        if (batchParams == null || batchParams.isEmpty()) {
            return new BatchSqlResult(new SqlParameterSource[0], rawSql);
        }

        // 解析动态SQL（使用第一条参数）
        Map<String, Object> firstParam = batchParams.get(0) == null ? Collections.emptyMap() : batchParams.get(0);
        String parsedSql = parseDynamicSql(rawSql, firstParam);
        String processedSql = preprocessSql(parsedSql);

        // 构建批量参数
        SqlParameterSource[] paramSources = batchParams.stream()
                .map(p -> p == null ? new MapSqlParameterSource() : new MapSqlParameterSource(p))
                .toArray(SqlParameterSource[]::new);

        return new BatchSqlResult(paramSources, processedSql);
    }

    /**
     * 执行单条INSERT（返回自增主键）
     */
    public int executeInsert(String sql, MapSqlParameterSource paramSource, String sqlId) {
        int affectedRows = namedParameterJdbcTemplate.update(sql, paramSource);
        return affectedRows;
    }

    /**
     * 执行批量INSERT
     */
    public int executeBatchInsert(String sql, SqlParameterSource[] batchParams, String sqlId) {
        int[] results = namedParameterJdbcTemplate.batchUpdate(sql, batchParams);
        int total = IntStream.of(results).sum();
        log.info("批量INSERT成功，总影响行数：{}，sqlId= {}", total, sqlId);
        return total;
    }

    /**
     * 执行UPDATE/DELETE
     */
    public int executeUpdateOrDelete(String sql, MapSqlParameterSource paramSource, String sqlId, String type) {
        int affectedRows = namedParameterJdbcTemplate.update(sql, paramSource);
        log.info("{}成功，影响行数：{}，sqlId= {}", type, affectedRows, sqlId);
        return affectedRows;
    }

    // ===================== 缓存刷新（定时任务） =====================
//    @Scheduled(fixedRate = 300000) // 5分钟刷新一次
    public void refreshCache() {
        try {
            sqlCache.clear();
            log.info("SQL缓存刷新成功");
        } catch (Exception e) {
            log.error("SQL缓存刷新失败", e);
        }
    }

    // ===================== MyBatis动态SQL解析逻辑 =====================
    /**
     * 解析动态SQL，保留命名占位符（:param）而非转为?
     */
    public String parseDynamicSql(String dynamicSql, Map<String, Object> params) {
        try {
            Map<String, Object> safeParams = params == null ? Collections.emptyMap() : params;

            String xmlContent = String.format(
                    "<script>%s</script>",
                    dynamicSql.replace("&", "&amp;")
            );

            XPathParser xPathParser = new XPathParser(xmlContent, false, new Properties(), null);
            XNode scriptNode = xPathParser.evalNode("/script");

            XMLScriptBuilder scriptBuilder = new XMLScriptBuilder(myBatisConfiguration, scriptNode);
            SqlSource sqlSource = scriptBuilder.parseScriptNode();

            BoundSql boundSql = sqlSource.getBoundSql(safeParams);
            String pureSql = boundSql.getSql().trim();

            // 核心修正：将?占位符还原为命名占位符（:param）
            pureSql = restoreNamedParameters(pureSql, boundSql.getParameterMappings());

            pureSql = pureSql.replaceAll("\\s+", " ");
            return pureSql;

        } catch (Exception e) {
            throw new RuntimeException("解析MyBatis动态SQL失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将MyBatis解析后的?占位符还原为命名占位符（:参数名）
     */
    private String restoreNamedParameters(String sql, List<ParameterMapping> parameterMappings) {
        if (parameterMappings == null || parameterMappings.isEmpty()) {
            return sql;
        }

        // 按顺序替换?为:参数名
        String[] sqlParts = sql.split("\\?");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sqlParts.length; i++) {
            sb.append(sqlParts[i]);
            if (i < parameterMappings.size()) {
                String paramName = parameterMappings.get(i).getProperty();
                sb.append(":").append(paramName);
            }
        }
        return sb.toString();
    }

    // ===================== 内部封装类 =====================
    /**
     * 批量SQL结果封装
     */
    public static class BatchSqlResult {
        private final SqlParameterSource[] paramSources;
        private final String processedSql;

        public BatchSqlResult(SqlParameterSource[] paramSources, String processedSql) {
            this.paramSources = paramSources;
            this.processedSql = processedSql;
        }

        public SqlParameterSource[] getParamSources() {
            return paramSources;
        }

        public String getProcessedSql() {
            return processedSql;
        }
    }

    // 提供NamedParameterJdbcTemplate的访问（供通用方法类调用）
    public NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
        return namedParameterJdbcTemplate;
    }
}