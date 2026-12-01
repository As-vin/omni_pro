package com.as.ky.omniscient.common.utils.dataUtils;

import com.as.ky.omniscient.common.utils.configUtils.BusinessException;
import com.as.ky.omniscient.entity.enums.ErrorCode;

/**
 * @ClassName ValidationException
 * @Description TODO 参数校验异常
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
public class ValidationException extends BusinessException {

    public ValidationException(String message) {
        super(ErrorCode.PARAM_VALIDATE_FAILED.getCode(), message);
    }

    public ValidationException(String message, Throwable cause) {
        super(ErrorCode.PARAM_VALIDATE_FAILED.getCode(), message, cause);
    }
}
