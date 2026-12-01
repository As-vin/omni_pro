package com.as.ky.omniscient.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
/**
 * @ClassName WebConfig
 * @Description TODO token拦截器
 * @Author ***shenjinwen***
 * @Date 2025/12/28
 * @Version 1.0
 */

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**") // 拦截所有请求
                .excludePathPatterns(
                        "/api/user/login",                   // 登录
                        "/api/user/register",                // 注册
                        "/api/user/resetPassword",           // 重置密码
                        "/api/user/securityQuestions/**",    // 查询找回密码的安全问题（支持路径参数）
                        "/api/user/verifySecurityQuestion",  // 验证安全问题答案
                        "/api/user/updateSecurityQuestions", // 更新安全问题
                        "/api/user/registerValidate",        // 用户注册时身份信息验证
                        "/api/user/logout"                   // 退出登录
                );
    }
}