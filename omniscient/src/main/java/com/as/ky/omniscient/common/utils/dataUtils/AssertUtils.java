package com.as.ky.omniscient.common.utils.dataUtils;

import com.as.ky.omniscient.entity.enums.ErrorCode;
import com.as.ky.omniscient.common.utils.configUtils.BusinessException;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName AssertUtils
 * @Description TODO 断言工具类
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
public class AssertUtils {
    private AssertUtils() {
        // 防止实例化
    }

    /**
     * 断言为真
     */
    public static void isTrue(boolean expression, ErrorCode errorCode) {
        if (!expression) {
            throw new BusinessException(errorCode);
        }
    }

    public static void isTrue(boolean expression, String message) {
        if (!expression) {
            throw new BusinessException(ErrorCode.SUCCESS, message);
        }
    }

    /**
     * 断言不为空
     */
    public static void notNull(Object object, ErrorCode errorCode) {
        if (object == null) {
            throw new BusinessException(errorCode);
        }
    }

    public static void notNull(Object object, String message) {
        if (object == null) {
            throw new BusinessException(ErrorCode.SUCCESS, message);
        }
    }

    /**
     * 断言字符串不为空
     */
    public static void notBlank(String text, ErrorCode errorCode) {
        if (!StrUtils.hasText(text)) {
            throw new BusinessException(errorCode);
        }
    }

    public static void notBlank(String text, String message) {
        if (!StrUtils.hasText(text)) {
            throw new BusinessException(ErrorCode.SUCCESS, message);
        }
    }

    /**
     * 断言集合不为空
     */
    public static void notEmpty(Collection<?> collection, ErrorCode errorCode) {
        if (CollectionUtils.isEmpty(collection)) {
            throw new BusinessException(errorCode);
        }
    }

    public static void notEmpty(Collection<?> collection, String message) {
        if (CollectionUtils.isEmpty(collection)) {
            throw new BusinessException(ErrorCode.SUCCESS, message);
        }
    }

    /**
     * 断言Map不为空
     */
    public static void notEmpty(Map<?, ?> map, ErrorCode errorCode) {
        if (CollectionUtils.isEmpty(map)) {
            throw new BusinessException(errorCode);
        }
    }

    /**
     * 断言相等
     */
    public static void equals(Object obj1, Object obj2, ErrorCode errorCode) {
        if (!Objects.equals(obj1, obj2)) {
            throw new BusinessException(errorCode);
        }
    }

    /**
     * 断言不相等
     */
    public static void notEquals(Object obj1, Object obj2, ErrorCode errorCode) {
        if (Objects.equals(obj1, obj2)) {
            throw new BusinessException(errorCode);
        }
    }

    /**
     * 参数断言
     */
    public static void paramNotNull(Object object, String message) {
        if (object == null) {
            throw new ValidationException(message);
        }
    }

    public static void paramNotBlank(String text, String message) {
        if (!StrUtils.hasText(text)) {
            throw new ValidationException(message);
        }
    }
}
