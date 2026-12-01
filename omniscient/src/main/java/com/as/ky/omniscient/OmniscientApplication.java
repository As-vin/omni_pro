package com.as.ky.omniscient;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Slf4j
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,    // 排除数据源自动配置（可使用自定义数据源）
        RedisAutoConfiguration.class    // 排除 Redis 自动配置
})
@EnableScheduling  // 启用 Spring 的定时任务功能（允许在项目中使用 @Scheduled 注解）
@EnableAspectJAutoProxy(proxyTargetClass = true)  // 确保能代理JdbcTemplate
public class OmniscientApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(OmniscientApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // 启动后执行...
    }
}
