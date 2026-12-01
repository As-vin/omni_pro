package com.as.ky.omniscient.common.utils.configUtils;

import lombok.Data;
import lombok.EqualsAndHashCode;
/**
 * @ClassName BaseException
 * @Description TODO 参数返回状态码
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BaseException extends RuntimeException {

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误信息
     */
    private final String message;

    /**
     * 时间戳
     */
    private final long timestamp = System.currentTimeMillis();

    public BaseException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public BaseException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }
}
