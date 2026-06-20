package com.levionyx.vitalis.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.util.TimeZone;

/**
 * Jackson 序列化配置。
 *
 * <p>关键点:
 * <ul>
 *   <li>关闭 timestamp 写法,所有 {@code java.time.*} 序列化为 ISO-8601 字符串</li>
 *   <li>时区统一 UTC(数据库也存 UTC,前端拿到时无需二次转换)</li>
 * </ul>
 */
@Configuration
public class JacksonConfig {

    /**
     * 全局 Jackson 行为定制(Spring Boot 自动装配的 ObjectMapper 会应用此定制)。
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> builder
                .timeZone(TimeZone.getTimeZone("UTC"))
                .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .modulesToInstall(new JavaTimeModule());
    }

    /**
     * 显式暴露 ObjectMapper,便于在工具类(例如 JWT 解析)中复用同一份时区配置。
     */
    @Bean
    public ObjectMapper objectMapper() {
        Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();
        jacksonCustomizer().customize(builder);   // void 方法,直接修改 builder
        return builder.build();                   // 再用 builder 构造 ObjectMapper
    }
}
