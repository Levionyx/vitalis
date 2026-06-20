package com.levionyx.vitalis.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置(开发环境)。
 *
 * <p>前端 Vite 默认跑在 {@code http://localhost:5173},
 * 后端在 {@code http://localhost:8080},不同源必须显式允许。
 *
 * <p>生产环境建议在后端不做 CORS,而是用 Nginx 反代同源,
 * 或者在网关层处理。
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                        "http://localhost:5173",          // Vite dev
                        "http://localhost:4173",          // Vite preview
                        "http://127.0.0.1:5173"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Authorization")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
