package com.as.ky.omniscient.aspect;

import com.as.ky.omniscient.common.utils.dataUtils.MDCUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName InterfaceAspect
 * @Description TODO 接口信息切面
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Slf4j
@Aspect
@Component
public class InterfaceAspect {
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 切入点：所有Controller方法
     */
    @Pointcut("@within(org.springframework.web.bind.annotation.RestController) || " +
            "@within(org.springframework.stereotype.Controller)")
    public void controllerPointcut() {}

    /**
     * 切入点：所有Service方法
     */
    @Pointcut("@within(org.springframework.stereotype.Service)")
    public void servicePointcut() {}

    /**
     * 环绕通知：记录Controller日志
     */
    @Around("controllerPointcut()")
    public Object aroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 设置跟踪ID
        String traceId = MDCUtils.generateTraceId();
        MDCUtils.setTraceId(traceId);

        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes)
                RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = Objects.requireNonNull(attributes).getRequest();

        // 记录请求日志
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String uri = request.getRequestURI();
        String httpMethod = request.getMethod();
        String params = getRequestParams(joinPoint);

        log.info("----请求信息---- >>> 【{}】 请求接口: {}, 请求参数: {}",
                httpMethod, uri, params);

        try {
            // 执行方法
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            // 设置执行时间
            MDCUtils.setExecutionTime(executionTime);

            // 记录响应日志
            String resultJson = result != null ? objectMapper.writeValueAsString(result) : "";
            log.info("----返回报文---- <<<  结果: {}, Time: {}ms",
                    resultJson, executionTime);

            return result;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            MDCUtils.setExecutionTime(executionTime);
            log.error("请求异常 <<< URI: {}, Method: {}, Time: {}ms, Error: {}",
                    uri, httpMethod, executionTime, e.getMessage(), e);
            throw e;
        } finally {
            MDCUtils.clear();
        }
    }

    /**
     * 获取请求参数
     */
    private String getRequestParams(ProceedingJoinPoint joinPoint) {
        try {
            Object[] args = joinPoint.getArgs();
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = signature.getParameterNames();

            if (args == null || args.length == 0) {
                return "{}";
            }

            Map<String, Object> params = new HashMap<>();
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                if (arg == null) {
                    params.put(paramNames[i], null);
                } else if (arg instanceof HttpServletRequest ||
                        arg instanceof HttpServletResponse ||
                        arg instanceof MultipartFile) {
                    // 过滤特殊参数
                    params.put(paramNames[i], arg.getClass().getSimpleName());
                } else {
                    params.put(paramNames[i], arg);
                }
            }

            return objectMapper.writeValueAsString(params);
        } catch (Exception e) {
            return "参数解析失败";
        }
    }
}
