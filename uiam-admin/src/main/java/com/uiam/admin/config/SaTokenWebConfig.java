package com.uiam.admin.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 注册 Sa-Token 注解鉴权拦截器。
 *
 * <p>Sa-Token 的 {@code @SaCheckLogin} / {@code @SaCheckPermission} / {@code @SaCheckRole}
 * 注解由 {@code SaInterceptor} 统一处理，必须手动注册才会生效。</p>
 */
@Configuration
public class SaTokenWebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // isAnnotation=true（默认）：自动处理 @SaCheckXxx 注解
        registry.addInterceptor(new SaInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/error");
    }
}
