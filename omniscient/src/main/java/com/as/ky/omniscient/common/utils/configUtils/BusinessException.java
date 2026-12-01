package com.as.ky.omniscient.common.utils.configUtils;

import com.as.ky.omniscient.entity.enums.ErrorCode;

/**
 * @ClassName BusinessException
 * @Description TODO 业务异常
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
public class BusinessException extends BaseException {

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getCode(), errorCode.getMessage());
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(errorCode.getCode(), message);
    }

    public BusinessException(String code, String message) {
        super(code, message);
    }

    // 新增：接受三个参数的构造器
    public BusinessException(String code, String message, Throwable cause) {
        super(code, message, cause);
    }

    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getCode(), errorCode.getMessage(), cause);
    }
}