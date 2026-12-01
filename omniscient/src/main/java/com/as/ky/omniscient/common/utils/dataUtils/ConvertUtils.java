package com.as.ky.omniscient.common.utils.dataUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;

/**
 * @ClassName ConvertUtils
 * @Description TODO 数据类型转换工具类
 * @Author ***shenjinwen***
 * @Date 2025/12/28
 * @Version 1.0
 */
@Component
public class ConvertUtils {


    private static ObjectMapper objectMapper;

    @Autowired
    private ObjectMapper autowiredObjectMapper;

    @PostConstruct
    public void init() {
        ConvertUtils.objectMapper = this.autowiredObjectMapper;
    }

    /**
     * 将任意 Java 对象转换为 Map<String, Object>
     * 注意：仅转换非 null 字段（依赖 ObjectMapper 配置）
     *
     * @param obj 源对象（如 DTO、POJO）
     * @return 转换后的 Map，若 obj 为 null 则返回 null
     * @throws IllegalArgumentException 当转换失败时
     */
    public static Map<String, Object> toMap(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.convertValue(obj, Map.class);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Failed to convert object to Map: " + e.getMessage(), e);
        }
    }

    /**
     * 将 Map 转换为指定类型的 Java 对象
     *
     * @param map   源 Map
     * @param clazz 目标类型 Class
     * @param <T>   目标类型
     * @return 转换后的对象，若 map 为 null 则返回 null
     * @throws IllegalArgumentException 当转换失败时
     */
    public static <T> T toObject(Map<String, Object> map, Class<T> clazz) {
        if (map == null || clazz == null) {
            return null;
        }
        try {
            return objectMapper.convertValue(map, clazz);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Failed to convert Map to " + clazz.getSimpleName() + ": " + e.getMessage(), e);
        }
    }

    /**
     * 将任意对象序列化为 JSON 字符串
     *
     * @param obj 源对象
     * @return JSON 字符串，若 obj 为 null 返回 "null"
     * @throws JsonProcessingException 序列化失败
     */
    public static String toJsonString(Object obj) throws JsonProcessingException {
        if (obj == null) {
            return "null";
        }
        return objectMapper.writeValueAsString(obj);
    }

    /**
     * 将 JSON 字符串反序列化为 Map
     *
     * @param json JSON 字符串
     * @return Map 对象
     * @throws JsonProcessingException 反序列化失败
     */
    public static Map<String, Object> fromJsonString(String json) throws JsonProcessingException {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        return objectMapper.readValue(json, Map.class);
    }

    /**
     * 将 JSON 字符串反序列化为指定类型对象
     *
     * @param json  JSON 字符串
     * @param clazz 目标类型
     * @param <T>   目标类型
     * @return 对象实例
     * @throws JsonProcessingException 反序列化失败
     */
    public static <T> T fromJsonString(String json, Class<T> clazz) throws JsonProcessingException {
        if (json == null || json.trim().isEmpty() || clazz == null) {
            return null;
        }
        return objectMapper.readValue(json, clazz);
    }

    // ========================
    // 非 Spring 环境备用方法（可选）
    // ========================

    /**
     * 手动设置 ObjectMapper（用于单元测试或非 Spring 环境）
     */
    public static void setObjectMapper(ObjectMapper mapper) {
        ConvertUtils.objectMapper = mapper;
    }
}
