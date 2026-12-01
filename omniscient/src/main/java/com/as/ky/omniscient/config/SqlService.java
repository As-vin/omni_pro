package com.as.ky.omniscient.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.lang.reflect.ParameterizedType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @ClassName SqlService
 * @Description TODO 通用SQL执行服务类
 * 支持：查询单条/多条、PageInfo分页、新增/批量新增/修改/删除/UPSERT
 * 查询结果下划线key自动转驼峰，适配DTO驼峰字段, 并且兼容旧语法，不传最后一位默认转驼峰，传false，则不转驼峰
 * @Author ***shenjinwen***
 * @Date 2025/12/24
 * @Version 1.4
 */
@Slf4j
@Service
public class SqlService {

    private static SqlService INSTANCE;
    @Resource private DynamicSqlCore dynamicSqlCore;
    private static final ObjectMapper OBJECT_MAPPER;

    static {
        // 初始化ObjectMapper并注册日期模块
        OBJECT_MAPPER = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        // 配置JDK 8日期类型的序列化/反序列化格式（统一格式）
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        // 注册LocalDateTime序列化器/反序列化器
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter));
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(dateTimeFormatter));

        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter));
        javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(dateFormatter));

        javaTimeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(timeFormatter));
        javaTimeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(timeFormatter));

        // 注册JDK 8日期模块到ObjectMapper
        OBJECT_MAPPER.registerModule(javaTimeModule);

        // 关闭日期转时间戳
        OBJECT_MAPPER.configure(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        // JDK 8兼容配置：忽略未知字段（避免转换时因字段不匹配报错）
        OBJECT_MAPPER.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @PostConstruct
    public void init() {
        INSTANCE = this;
    }

    // ===================== 业务方法（核心功能） =====================
    /**
     * 获取一条数据（双泛型 + 静态方法）
     * @param code    DS_SQL的sqlId
     * @param request 请求参数对象（任意类型）
     * @param clazz   返回类型Class
     * @param <T>     返回类型泛型
     * @param <R>     请求参数类型泛型
     * @return T      单条结果（无结果返回null）
     *
     * 调用示例
     * UserParam param = new UserParam();
     * param.setId(1001);
     * User user = SqlService.getData("user_query", param, User.class);
     */
    public static <T, R> T getData(String code, R request, Class<T> clazz) {
        return getData(code, request, clazz, true); // 默认转驼峰
    }
    public static <T, R> T getData(String code, R request, Class<T> clazz, Boolean bool) {
        try {
            Map<String, Object> paramMap = convertParams(request);
            String sql = getProcessedSql(code, paramMap, "SELECT");
            MapSqlParameterSource paramSource = buildParamSource(paramMap);

            Map<String, Object> resultMap = INSTANCE.dynamicSqlCore.getNamedParameterJdbcTemplate().queryForMap(sql, paramSource);
            if(bool){
                // 转换Map的key为驼峰
                resultMap = convertKeysToCamel(resultMap);
            }
            return convertToTargetType(resultMap, clazz);
        } catch (EmptyResultDataAccessException e) {
            log.warn("查询单条数据无结果：sqlId={}", code);
            return null;
        } catch (Exception e) {
            throw new RuntimeException("查询单条数据失败：sqlId=" + code, e);
        }
    }

    /**
     * 获取一条数据（支持复杂泛型返回 + 双泛型）
     * @param code           DS_SQL的sqlId
     * @param request        请求参数对象
     * @param typeReference  返回类型TypeReference（支持复杂泛型）
     * @param <T>            返回类型泛型
     * @param <R>            请求参数类型泛型
     * @return T             单条结果
     *
     * 调用示例
     * OrderParam param = new OrderParam();
     * param.setOrderId(1001);
     * TypeReference<Map<String, List<OrderItem>>> typeRef = new TypeReference<Map<String, List<OrderItem>>>() {};
     * Map<String, List<OrderItem>> result = SqlService.getData("order_item_query", param, typeRef);
     */
    public static <T, R> T getData(String code, R request, TypeReference<T> typeReference) {
        return getData(code, request, typeReference, true);
    }
    public static <T, R> T getData(String code, R request, TypeReference<T> typeReference, Boolean bool) {
        try {
            Map<String, Object> paramMap = convertParams(request);
            String sql = getProcessedSql(code, paramMap, "SELECT");
            MapSqlParameterSource paramSource = buildParamSource(paramMap);

            Map<String, Object> resultMap = INSTANCE.dynamicSqlCore.getNamedParameterJdbcTemplate().queryForMap(sql, paramSource);
            if(bool){
                // 转换Map的key为驼峰
                resultMap = convertKeysToCamel(resultMap);
            }
            return convertToTargetType(resultMap, typeReference);
        } catch (EmptyResultDataAccessException e) {
            log.warn("查询单条数据无结果：sqlId={}", code);
            return null;
        } catch (Exception e) {
            throw new RuntimeException("查询单条数据失败：sqlId=" + code, e);
        }
    }

    /**
     * 获取多条数据（双泛型 + 静态方法）
     * @param code    DS_SQL的sqlId
     * @param request 请求参数对象
     * @param clazz   返回类型Class
     * @param <T>     返回类型泛型
     * @param <R>     请求参数类型泛型
     * @return List<T> 多条结果（空返回空列表）
     *
     * 调用示例
     * Map<String, Object> paramMap = new HashMap<>();
     * paramMap.put("userId", 1001);
     * List<Order> orderList = SqlService.getListData("order_list", paramMap, Order.class);
     */
    public static <T, R> List<T> getListData(String code, R request, Class<T> clazz) {
        return getListData(code, request,clazz,true);
    }
    public static <T, R> List<T> getListData(String code, R request, Class<T> clazz, Boolean bool) {
        try {
            Map<String, Object> paramMap = convertParams(request);
            String sql = getProcessedSql(code, paramMap, "SELECT");
            MapSqlParameterSource paramSource = buildParamSource(paramMap);

            List<Map<String, Object>> resultList = INSTANCE.dynamicSqlCore.getNamedParameterJdbcTemplate().queryForList(sql, paramSource);
            if(bool){
                // 转换List中所有Map的key为驼峰
                resultList = convertListKeysToCamel(resultList);
            }
            return convertToList(resultList, clazz);
        } catch (Exception e) {
            throw new RuntimeException("查询多条数据失败：sqlId=" + code, e);
        }
    }

    /**
     * 获取分页数据（返回PageInfo<T> + 双泛型 + TypeReference）
     * @param code           DS_SQL的sqlId
     * @param request        请求参数对象（需包含pageNum/pageSize）
     * @param typeReference  返回类型TypeReference<PageInfo<T>>
     * @param <T>            返回数据列表的泛型
     * @param <R>            请求参数类型泛型
     * @return PageInfo<T>   分页结果（PageHelper格式）
     *
     * 调用示例
     * Map<String, Object> requestParams = new HashMap<>();
     * requestParams.put("pageNum", 1);
     * requestParams.put("pageSize", 20);
     * requestParams.put("deptId", 10);
     * TypeReference<PageInfo<User>> typeReference = new TypeReference<PageInfo<User>>() {};
     * PageInfo<User> pageInfo = SqlService.getPageInfo("user_page", requestParams, typeReference);
     */
    public static <T, R> PageInfo<T> getPageInfo(String code, R request, TypeReference<PageInfo<T>> typeReference) {
        return getPageInfo(code, request, typeReference, true);
    }
    public static <T, R> PageInfo<T> getPageInfo(String code, R request, TypeReference<PageInfo<T>> typeReference, Boolean bool) {
        try {
            Map<String, Object> paramMap = convertParams(request);
            Map<String, Object> pageParamMap = parsePageParams(paramMap);

            String parsedSql = (String) INSTANCE.dynamicSqlCore.getAndValidateSql(code, paramMap, "SELECT").get("parsed_sql");
            String pageSql = parsedSql + " LIMIT :pageOffset, :pageLimit";
            String countSql = "SELECT COUNT(*) FROM (" + parsedSql + ") as temp_table";
            MapSqlParameterSource paramSource = buildParamSource(paramMap);

            Integer total = INSTANCE.dynamicSqlCore.getNamedParameterJdbcTemplate().queryForObject(countSql, paramSource, Integer.class);
            List<Map<String, Object>> dataMapList = INSTANCE.dynamicSqlCore.getNamedParameterJdbcTemplate().queryForList(pageSql, paramSource);
            if(bool){
                // 转换List中所有Map的key为驼峰
                dataMapList = convertListKeysToCamel(dataMapList);
            }
            Class<T> elementType = (Class<T>) ((ParameterizedType) typeReference.getType()).getActualTypeArguments()[0];
            List<T> dataList = convertToList(dataMapList, elementType);
            return buildPageInfo(pageParamMap, dataList, total);
        } catch (Exception e) {
            throw new RuntimeException("分页查询失败：sqlId=" + code, e);
        }
    }

    /**
     * 获取分页数据（返回PageInfo<T>）
     * @param code    DS_SQL的sqlId
     * @param request 请求参数对象（需包含pageNum/pageSize）
     * @param clazz   返回数据列表的Class<T>类型
     * @param <T>     返回数据列表的泛型
     * @param <R>     请求参数类型泛型
     * @return PageInfo<T>   分页结果（PageHelper格式）
     *
     * 调用示例
     * Map<String, Object> requestParams = new HashMap<>();
     * requestParams.put("pageNum", 1);   // 页码
     * requestParams.put("pageSize", 20); // 页大小
     * requestParams.put("deptId", 10);   // 业务参数
     * PageInfo<User> pageInfo = SqlService.getPageInfo("user_page", requestParams, User.class);
     */
    public static <T, R> PageInfo<T> getPageInfo(String code, R request, Class<T> clazz) {
        return getPageInfo(code, request, clazz, true);
    }
    public static <T, R> PageInfo<T> getPageInfo(String code, R request, Class<T> clazz, Boolean bool) {
        try {
            Map<String, Object> paramMap = convertParams(request);
            Map<String, Object> pageParamMap = parsePageParams(paramMap);

            String parsedSql = (String) INSTANCE.dynamicSqlCore.getAndValidateSql(code, paramMap, "SELECT").get("parsed_sql");
            String pageSql = parsedSql + " LIMIT :pageOffset, :pageLimit";
            String countSql = "SELECT COUNT(*) FROM (" + parsedSql + ") as temp_table";
            MapSqlParameterSource paramSource = buildParamSource(paramMap);

            Integer total = INSTANCE.dynamicSqlCore.getNamedParameterJdbcTemplate().queryForObject(countSql, paramSource, Integer.class);
            List<Map<String, Object>> dataMapList = INSTANCE.dynamicSqlCore.getNamedParameterJdbcTemplate().queryForList(pageSql, paramSource);
            if(bool){
                // 转换List中所有Map的key为驼峰
                dataMapList = convertListKeysToCamel(dataMapList);
            }
            List<T> dataList = convertToList(dataMapList, clazz);

            return buildPageInfo(pageParamMap, dataList, total);
        } catch (Exception e) {
            throw new RuntimeException("分页查询失败：sqlId=" + code, e);
        }
    }

    /**
     * 新增数据（双泛型 + 静态方法）
     * @param code    DS_SQL的sqlId
     * @param request 请求参数对象
     * @param <R>     请求参数类型泛型
     * @return int    影响行数
     *
     * 调用示例
     * User user = new User();
     * user.setName("张三");
     * user.setAge(25);
     * user.setDeptId(10);
     * int insertRows = SqlService.insertData("user_insert", user);
     */
    public static <R> int insertData(String code, R request) {
        try {
            Map<String, Object> paramMap = convertParams(request);
            String sql = getProcessedSql(code, paramMap, "INSERT");
            MapSqlParameterSource paramSource = buildParamSource(paramMap);
            return INSTANCE.dynamicSqlCore.executeInsert(sql, paramSource, code);
        } catch (Exception e) {
            throw new RuntimeException("新增失败：sqlId=" + code, e);
        }
    }

    /**
     * 批量新增（双泛型 + 静态方法）
     * @param code         DS_SQL的sqlId
     * @param batchRequest 批量请求参数列表
     * @param <R>          请求参数类型泛型
     * @return int         总影响行数
     *
     * 调用示例
     * List<User> userList = new ArrayList<>();
     * User user1 = new User(null, "张三", 25, 10);
     * User user2 = new User(null, "李四", 26, 10);
     * userList.add(user1);
     * userList.add(user2);
     * int batchInsertRows = SqlService.batchInsertData("user_batch_insert", userList);
     */
    public static <R> int batchInsertData(String code, List<R> batchRequest) {
        try {
            List<Map<String, Object>> paramMapList = convertBatchParams(batchRequest);
            Map<String, Object> sqlConfig = INSTANCE.dynamicSqlCore.getAndValidateSql(code, null, "INSERT");
            String rawSql = (String) sqlConfig.get("sql_content");

            DynamicSqlCore.BatchSqlResult batchResult = INSTANCE.dynamicSqlCore.buildBatchParamSource(paramMapList, rawSql);
            if (batchResult.getParamSources().length == 0) {
                throw new RuntimeException("批量新增参数为空：sqlId=" + code);
            }
            return INSTANCE.dynamicSqlCore.executeBatchInsert(batchResult.getProcessedSql(), batchResult.getParamSources(), code);
        } catch (Exception e) {
            throw new RuntimeException("批量新增失败：sqlId=" + code, e);
        }
    }

    /**
     * 修改数据（双泛型 + 静态方法）
     * @param code    DS_SQL的sqlId
     * @param request 请求参数对象
     * @param <R>     请求参数类型泛型
     * @return int    影响行数
     *
     * 调用示例
     * Map<String, Object> updateParam = new HashMap<>();
     * updateParam.put("id", 1001);
     * updateParam.put("name", "张三_修改");
     * updateParam.put("age", 26);
     * int updateRows = SqlService.updateData("user_update", updateParam);
     */
    public static <R> int updateData(String code, R request) {
        try {
            Map<String, Object> paramMap = convertParams(request);
            String sql = getProcessedSql(code, paramMap, "UPDATE");
            MapSqlParameterSource paramSource = buildParamSource(paramMap);

            return INSTANCE.dynamicSqlCore.executeUpdateOrDelete(sql, paramSource, code, "UPDATE");
        } catch (Exception e) {
            throw new RuntimeException("修改失败：sqlId=" + code, e);
        }
    }

    /**
     * 删除数据（双泛型 + 静态方法）
     * @param code    DS_SQL的sqlId
     * @param request 请求参数对象
     * @param <R>     请求参数类型泛型
     * @return int    影响行数
     *
     * 调用示例
     * Map<String, Object> deleteParam = new HashMap<>();
     * deleteParam.put("id", 1001);
     * int deleteRows = SqlService.deleteData("user_delete", deleteParam);
     */
    public static <R> int deleteData(String code, R request) {
        try {
            Map<String, Object> paramMap = convertParams(request);
            String sql = getProcessedSql(code, paramMap, "DELETE");
            MapSqlParameterSource paramSource = buildParamSource(paramMap);

            return INSTANCE.dynamicSqlCore.executeUpdateOrDelete(sql, paramSource, code, "DELETE");
        } catch (Exception e) {
            throw new RuntimeException("删除失败：sqlId=" + code, e);
        }
    }

    /**
     * 新增或修改（UPSERT + 双泛型）
     * @param updateCode 更新SQLID
     * @param insertCode 插入SQLID
     * @param queryCode  查询SQLID
     * @param request    请求参数对象
     * @param clazz      返回类型Class
     * @param <T>        返回类型泛型
     * @param <R>        请求参数类型泛型
     * @return T         操作后的最新数据
     *
     * 调用示例
     * User upsertUser = new User();
     * upsertUser.setId(1001); // 有ID则更新，无则插入
     * upsertUser.setName("张三_UPSERT");
     * upsertUser.setAge(27);
     * User result = SqlService.upsertData("user_update", "user_insert", "user_query", upsertUser, User.class);
     */
    public static <T, R> T upsertData(String updateCode, String insertCode, String queryCode, R request, Class<T> clazz) {
        try {
            Map<String, Object> paramMap = convertParams(request);
            int updateRows = updateData(updateCode, paramMap);

            if (updateRows > 0) {
                log.info("UPSERT成功：执行更新，影响行数={}, updateSqlId={}", updateRows, updateCode);
                return getData(queryCode, paramMap, clazz);
            }

            int insertRows = insertData(insertCode, paramMap);
            if (insertRows > 0) {
                log.info("UPSERT成功：执行插入，影响行数={}, insertSqlId={}", insertRows, insertCode);
                return getData(queryCode, paramMap, clazz);
            }
            throw new RuntimeException("UPSERT操作失败：更新和插入均无影响");
        } catch (Exception e) {
            throw new RuntimeException("UPSERT操作异常：updateSqlId=" + updateCode + ", insertSqlId=" + insertCode, e);
        }
    }

    // ===================== 下划线转驼峰核心工具方法 =====================
    /**
     * 下划线命名转驼峰命名
     * @param underscoreName 下划线命名的字符串
     * @return 驼峰命名的字符串
     */
    private static String underscoreToCamel(String underscoreName) {
        if (underscoreName == null || underscoreName.isEmpty()) {
            return underscoreName;
        }
        // 兼容全大写的下划线字段（例如 USER_ID → userId）
        underscoreName = underscoreName.toLowerCase();
        StringBuilder sb = new StringBuilder();
        boolean nextUpper = false;
        for (char c : underscoreName.toCharArray()) {
            if (c == '_') {
                nextUpper = true;
            } else {
                if (nextUpper) {
                    sb.append(Character.toUpperCase(c));
                    nextUpper = false;
                } else {
                    sb.append(c);
                }
            }
        }
        return sb.toString();
    }

    /**
     * 转换Map的所有key为驼峰命名
     * @param map 源Map（key为下划线风格）
     * @return 转换后的Map（key为驼峰风格）
     */
    private static Map<String, Object> convertKeysToCamel(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return map;
        }
        Map<String, Object> camelMap = new LinkedHashMap<>(map.size());
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String camelKey = underscoreToCamel(entry.getKey());
            camelMap.put(camelKey, entry.getValue());
        }
        return camelMap;
    }

    /**
     * 转换List<Map>中所有Map的key为驼峰命名
     * @param list 源List（元素Map的key为下划线风格）
     * @return 转换后的List（元素Map的key为驼峰风格）
     */
    private static List<Map<String, Object>> convertListKeysToCamel(List<Map<String, Object>> list) {
        if (list == null || list.isEmpty()) {
            return list;
        }
        List<Map<String, Object>> resultList = new ArrayList<>(list.size());
        for (Map<String, Object> map : list) {
            resultList.add(convertKeysToCamel(map));
        }
        return resultList;
    }

    // ===================== 公共工具方法（后置，统一维护） =====================
    /**
     * 公共方法：转换任意参数为Map（统一参数处理）
     */
    private static <R> Map<String, Object> convertParams(R request) {
        if (request == null) return new HashMap<>();
        if (request instanceof Map) return new HashMap<>((Map<String, Object>) request);
        try {
            return OBJECT_MAPPER.convertValue(request, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("参数转换失败：无法将类型[" + request.getClass().getName() + "]转为Map，原因：" + e.getMessage(), e);
        }
    }

    /**
     * 公共方法：转换批量参数为Map列表（统一批量参数处理）
     */
    private static <R> List<Map<String, Object>> convertBatchParams(List<R> batchRequest) {
        if (CollectionUtils.isEmpty(batchRequest)) return new ArrayList<>();
        List<Map<String, Object>> result = new ArrayList<>(batchRequest.size());
        for (R request : batchRequest) {
            result.add(convertParams(request));
        }
        return result;
    }

    /**
     * 公共方法：获取解析后的SQL（统一SQL获取逻辑）
     */
    private static String getProcessedSql(String code, Map<String, Object> paramMap, String sqlType) {
        Map<String, Object> sqlConfig = INSTANCE.dynamicSqlCore.getAndValidateSql(code, paramMap, sqlType);
        return (String) sqlConfig.get("processed_sql");
    }

    /**
     * 公共方法：构建JDBC参数源（统一参数源构建）
     */
    private static MapSqlParameterSource buildParamSource(Map<String, Object> paramMap) {
        return INSTANCE.dynamicSqlCore.buildParamSource(paramMap);
    }

    /**
     * 公共方法：解析分页参数（统一分页参数处理）
     */
    private static Map<String, Object> parsePageParams(Map<String, Object> paramMap) {
        int pageNum = 1;
        int pageSize = 10;
        if (paramMap.containsKey("pageNum") && !ObjectUtils.isEmpty(paramMap.get("pageNum"))) {
            pageNum = Integer.parseInt(paramMap.get("pageNum").toString());
        }
        if (paramMap.containsKey("pageSize") && !ObjectUtils.isEmpty(paramMap.get("pageSize"))) {
            pageSize = Integer.parseInt(paramMap.get("pageSize").toString());
        }

        paramMap.put("pageOffset", (pageNum - 1) * pageSize);
        paramMap.put("pageLimit", pageSize);

        Map<String, Object> pageInfoMap = new HashMap<>(paramMap);
        pageInfoMap.put("pageNum", pageNum);
        pageInfoMap.put("pageSize", pageSize);
        return pageInfoMap;
    }

    /**
     * 公共方法：封装PageInfo对象（统一分页结果封装）
     */
    private static <T> PageInfo<T> buildPageInfo(Map<String, Object> pageParamMap, List<T> dataList, Integer total) {
        int pageNum = (int) pageParamMap.get("pageNum");
        int pageSize = (int) pageParamMap.get("pageSize");

        PageInfo<T> pageInfo = new PageInfo<>();
        pageInfo.setPageNum(pageNum);
        pageInfo.setPageSize(pageSize);
        pageInfo.setTotal(total);
        pageInfo.setList(dataList);
        pageInfo.setPages(total == 0 ? 0 : (int) Math.ceil((double) total / pageSize));

        pageInfo.setSize(dataList.size());
        pageInfo.setStartRow(pageNum > 0 ? (pageNum - 1) * pageSize + 1 : 0);
        pageInfo.setEndRow(pageNum > 0 ? Math.min(pageNum * pageSize, total) : 0);
        pageInfo.setHasNextPage(pageNum * pageSize < total);
        pageInfo.setHasPreviousPage(pageNum > 1);
        return pageInfo;
    }

    /**
     * 公共方法：Map转目标类型（统一类型转换）
     */
    private static <T> T convertToTargetType(Object source, Class<T> clazz) {
        if (source == null) return null;
        try {
            return OBJECT_MAPPER.convertValue(source, clazz);
        } catch (Exception e) {
            throw new RuntimeException("类型转换失败：无法将对象转为[" + clazz.getName() + "]，原因：" + e.getMessage(), e);
        }
    }

    /**
     * 公共方法：Map转复杂泛型类型（统一复杂类型转换）
     */
    private static <T> T convertToTargetType(Object source, TypeReference<T> typeReference) {
        if (source == null) return null;
        try {
            return OBJECT_MAPPER.convertValue(source, typeReference);
        } catch (Exception e) {
            throw new RuntimeException("类型转换失败：无法将对象转为[" + typeReference.getType().getTypeName() + "]，原因：" + e.getMessage(), e);
        }
    }

    /**
     * 公共方法：Map列表转目标类型列表（统一列表转换）
     */
    private static <T> List<T> convertToList(List<Map<String, Object>> sourceList, Class<T> clazz) {
        if (CollectionUtils.isEmpty(sourceList)) return new ArrayList<>();
        try {
            return OBJECT_MAPPER.convertValue(sourceList, OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (Exception e) {
            throw new RuntimeException("列表转换失败：无法转为[" + clazz.getName() + "]列表，原因：" + e.getMessage(), e);
        }
    }
}