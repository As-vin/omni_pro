package com.as.ky.omniscient.common.utils.dataUtils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * @ClassName DateTimeUtil
 * @Description TODO 日期工具类
 * @Author ***shenjinwen***
 * @Date 2025/12/11
 * @Version 1.0
 */
@Slf4j
public class DateTimeUtil extends org.apache.commons.lang3.time.DateUtils {

    private static ObjectMapper objectMapper;

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String TIME_FORMAT = "HH:mm:ss";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String TIMESTAMP_FORMAT = "yyyy-MM-dd HH:mm:ss.SSS";

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_FORMAT);
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(TIME_FORMAT);
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
    public static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern(TIMESTAMP_FORMAT);

    /**
     * 获取当前时间字符串
     */
    public static String getCurrentDateTime() {
        return LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }

    /**
     * 获取当前日期字符串
     */
    public static String getCurrentDate() {
        return LocalDate.now().format(DATE_FORMATTER);
    }

    /**
     * 获取当前时间戳
     */
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * 字符串转日期
     */
    public static LocalDate parseDate(String dateStr) {
        if (!StrUtils.hasText(dateStr)) {
            return null;
        }
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }

    /**
     * 字符串转日期时间
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        if (!StrUtils.hasText(dateTimeStr)) {
            return null;
        }
        return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
    }

    /**
     * Date转LocalDateTime
     */
    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * LocalDateTime转Date
     */
    public static Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * LocalDate 转 String
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DATE_FORMATTER);
    }

    /**
     * LocalDateTime 转 String
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    /**
     * 判断是否在时间段内
     */
    public static boolean isBetween(LocalDateTime time, LocalDateTime start, LocalDateTime end) {
        if (time == null || start == null || end == null) {
            return false;
        }
        return !time.isBefore(start) && !time.isAfter(end);
    }

    /**
     * 获取北京时间
     */
    public String getBeijingTime() {
        try {
            // 设置时区为北京时间

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sdf.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
            return sdf.format(new Date());
        } catch (Exception e) {
            // 如果出错，返回默认格式
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.format(new Date()) + " (UTC)";
        }
    }

    /**
     * 获取详细的北京时间信息
     */
    public static String getDetailedBeijingTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 HH时mm分ss秒 E", Locale.CHINA);
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        return sdf.format(new Date());
    }

    /**
     * 转换Map中的日期时间字段为字符串
     */
    public static void convertDateTimeFields(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return;
        }

        map.forEach((key, value) -> {
            if (value != null) {
                try {
                    if (value instanceof java.sql.Timestamp) {
                        java.sql.Timestamp timestamp = (java.sql.Timestamp) value;
                        map.put(key, timestamp.toLocalDateTime().format(DATE_TIME_FORMATTER));
                    } else if (value instanceof java.sql.Date) {
                        java.sql.Date sqlDate = (java.sql.Date) value;
                        map.put(key, sqlDate.toLocalDate().format(DATE_FORMATTER));
                    } else if (value instanceof LocalDateTime) {
                        LocalDateTime localDateTime = (LocalDateTime) value;
                        map.put(key, localDateTime.format(DATE_TIME_FORMATTER));
                    } else if (value instanceof java.time.LocalDate) {
                        java.time.LocalDate localDate = (java.time.LocalDate) value;
                        map.put(key, localDate.format(DATE_FORMATTER));
                    } else if (value instanceof Date) {
                        Date date = (Date) value;
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        map.put(key, sdf.format(date));
                    }
                } catch (Exception e) {
                    log.warn("转换日期时间字段失败: {} = {}", key, value, e);
                }
            }
        });
    }

    public static ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // 注册 JavaTime 模块（支持 LocalDateTime 等）
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DATE_TIME_FORMATTER));

        mapper.registerModule(javaTimeModule);

        // 可选：禁用时间戳（避免 Date 被转为 long）
        mapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return mapper;
    }


    /**
     * 创建Jackson模块，用于序列化Java 8日期时间
     */
    public static SimpleModule createDateTimeModule() {
        SimpleModule module = new SimpleModule();

        // 注册LocalDateTime序列化器
        module.addSerializer(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
            @Override
            public void serialize(LocalDateTime value, JsonGenerator gen, SerializerProvider serializers)
                    throws IOException {
                gen.writeString(value.format(DATE_TIME_FORMATTER));
            }
        });

        // 注册LocalDate序列化器
        module.addSerializer(java.time.LocalDate.class, new JsonSerializer<java.time.LocalDate>() {
            @Override
            public void serialize(java.time.LocalDate value, JsonGenerator gen, SerializerProvider serializers)
                    throws IOException {
                gen.writeString(value.format(DATE_FORMATTER));
            }
        });

        return module;
    }
}

