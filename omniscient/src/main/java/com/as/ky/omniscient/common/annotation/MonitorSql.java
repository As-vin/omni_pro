package com.as.ky.omniscient.common.annotation;

import java.lang.annotation.*;
/**
 * @ClassName MonitorSql
 * @Description TODO 监控SQL注解,用于标记需要监控的方法
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MonitorSql {

    /**
     * 是否显示参数
     */
    boolean showParams() default true;

    /**
     * 是否显示结果
     */
    boolean showResult() default true;

    /**
     * 最大结果显示数量
     */
    int maxResultSize() default 10;

    /**
     * 慢SQL阈值（毫秒）
     */
    long slowSqlThreshold() default 1000;
}
