package com.as.ky.omniscient.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import javax.sql.DataSource;

/**
 * @ClassName DatabaseConfig
 * @Description TODO JDBC配置
 * @Author ***shenjinwen***
 * @Date 2025/12/10
 * @Version 1.0
 */
@Configuration
public class DatabaseConfig {
    /**
     * 创建数据源（读取spring.datasource前缀配置）
     */
    @Bean
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource dataSource() {
        return DataSourceBuilder.create().build();
    }

    /**
     * 创建JdbcTemplate（依赖上面的DataSource）
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /**
     * 创建NamedParameterJdbcTemplate（基于JdbcTemplate）
     */
    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate(JdbcTemplate jdbcTemplate) {
        return new NamedParameterJdbcTemplate(jdbcTemplate);
    }
}
