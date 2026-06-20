package com.levionyx.vitalis.config;

import com.levionyx.vitalis.security.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * 注册 {@link AuthInterceptor} + 静态资源映射。
 *
 * <p>规则:
 * <ul>
 *   <li>拦截范围: {@code /api/**}</li>
 *   <li>放行范围: {@code /api/auth/**} — 注册/登录/刷新不需要 token</li>
 *   <li>静态资源: {@code /uploads/**} → {@code {app.upload.dir}/}</li>
 * </ul>
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 把 /uploads/** 映射到本地磁盘
        // "file:" 前缀告诉 Spring 这是文件系统路径(非 classpath)
        String location = "file:" + Paths.get(uploadDir).toAbsolutePath() + "/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
        log.info("Static resource mapping: /uploads/** → {}", location);
    }
}
