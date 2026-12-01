package com.as.ky.omniscient.config;

import com.as.ky.omniscient.entity.enums.ErrorCode;
import com.as.ky.omniscient.common.utils.configUtils.BaseResponse;
import com.as.ky.omniscient.common.utils.configUtils.BusinessException;
import com.as.ky.omniscient.common.utils.dataUtils.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

/**
 * @ClassName ExceptionAdvice
 * @Description TODO  全局处理异常
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Slf4j
@RestControllerAdvice
public class ExceptionAdvice {
    /**
     * 处理自定义业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public BaseResponse<?> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常: {} - {} - {}", e.getCode(), e.getMessage(), request.getRequestURI(), e);
        return BaseResponse.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(ValidationException.class)
    public BaseResponse<?> handleValidationException(ValidationException e, HttpServletRequest request) {
        log.warn("参数校验异常: {} - {} - {}", e.getCode(), e.getMessage(), request.getRequestURI(), e);
        return BaseResponse.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理JSR303参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public BaseResponse<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验异常: {} - {}", request.getRequestURI(), message, e);
        return BaseResponse.error(ErrorCode.PARAM_VALIDATE_FAILED.getCode(), message);
    }

    /**
     * 处理BindException异常
     */
    @ExceptionHandler(BindException.class)
    public BaseResponse<?> handleBindException(BindException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数绑定异常: {} - {}", request.getRequestURI(), message, e);
        return BaseResponse.error(ErrorCode.PARAM_VALIDATE_FAILED.getCode(), message);
    }

    /**
     * 处理ConstraintViolationException异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public BaseResponse<?> handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验异常: {} - {}", request.getRequestURI(), message, e);
        return BaseResponse.error(ErrorCode.PARAM_VALIDATE_FAILED.getCode(), message);
    }

    /**
     * 处理404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public BaseResponse<?> handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        log.warn("接口不存在: {} - {}", request.getMethod(), request.getRequestURI(), e);
        return BaseResponse.error(ErrorCode.SYSTEM_ERROR.getCode(), "接口不存在");
    }

    /**
     * 处理其他异常
     */
    @ExceptionHandler(Exception.class)
    public BaseResponse<?> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常: {} - {}", request.getRequestURI(), MDC.get("traceId"), e);
        return BaseResponse.error(ErrorCode.SYSTEM_ERROR.getCode(), "系统繁忙，请稍后重试");
    }
}
