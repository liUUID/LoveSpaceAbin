package com.uiam.starter.config;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.http.SaHttpTemplate;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.sso.SaSsoManager;
import cn.dev33.satoken.sso.config.SaSsoClientConfig;
import com.uiam.starter.http.RestTemplateSaHttpTemplate;
import com.uiam.starter.exception.UiamExceptionHandler;
import com.uiam.starter.permission.UiamStpInterface;
import com.uiam.starter.sso.SsoClientController;
import com.uiam.starter.sso.UiamSsoInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * UIAM SSO 客户端自动配置（模式三）。
 *
 * <p>接入方只需引入依赖并配置 {@code uiam.sso.*} 即可获得：
 * SSO 登录拦截、ticket 回调、单点登出、远程权限拉取，无需编写任何 SSO 代码。</p>
 */
@AutoConfiguration
@EnableConfigurationProperties(UiamProperties.class)
public class UiamAutoConfiguration {

    private final UiamProperties properties;

    public UiamAutoConfiguration(UiamProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnMissingBean
    public RestTemplate uiamRestTemplate() {
        return new RestTemplate();
    }

    /**
     * Sa-Token HTTP 实现（模式三客户端与认证中心通信必需）。
     */
    @Bean
    @ConditionalOnMissingBean
    public SaHttpTemplate uiamSaHttpTemplate(RestTemplate uiamRestTemplate) {
        SaHttpTemplate template = new RestTemplateSaHttpTemplate(uiamRestTemplate);
        SaManager.setSaHttpTemplate(template);
        return template;
    }

    @Bean
    @ConditionalOnMissingBean
    public UiamStpInterface uiamStpInterface(RestTemplate uiamRestTemplate) {
        return new UiamStpInterface(properties, uiamRestTemplate);
    }

    /**
     * 全局异常处理：把 Sa-Token 鉴权异常转成干净的 401/403。
     */
    @Bean
    @ConditionalOnMissingBean
    public UiamExceptionHandler uiamExceptionHandler() {
        return new UiamExceptionHandler();
    }

    /**
     * Sa-Token SSO 客户端配置（模式三：HTTP 校验 ticket）。
     *
     * <p>注意：必须用 {@code @Primary}（而非 {@code @ConditionalOnMissingBean}），
     * 因为 Sa-Token 的 {@code SaSsoBeanRegister} 会自动注册一个绑定 {@code sa-token.sso-client.*}
     * 的 {@code SaSsoClientConfig} Bean；用 {@code @Primary} 才能让本 Bean 注入到
     * {@code SaSsoBeanInject} 并生效。</p>
     */
    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "uiam.sso", name = "enabled", havingValue = "true", matchIfMissing = true)
    public SaSsoClientConfig uiamSsoClientConfig() {
        UiamProperties.SsoProperties sso = properties.getSso();
        SaSsoClientConfig config = new SaSsoClientConfig();
        config.setMode("client");
        config.setClient(sso.getClientId());
        config.setServerUrl(sso.getServerUrl());
        config.setSecretKey(sso.getClientSecret());
        config.setIsHttp(true);              // 模式三：使用 HTTP 请求校验 ticket
        config.setIsSlo(sso.isSlo());
        config.setRegLogoutCall(sso.isSlo()); // 注册单点登出回调地址
        config.setIsCheckSign(sso.isCheckSign());
        SaSsoManager.setClientConfig(config);
        return config;
    }

    /**
     * SSO 客户端回调控制器。
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "uiam.sso", name = "enabled", havingValue = "true", matchIfMissing = true)
    public SsoClientController ssoClientController() {
        return new SsoClientController();
    }

    /**
     * 注册 SSO 登录拦截器。
     *
     * <p>注意：{@code WebMvcConfigurer} 允许存在多个（Spring 会合并），
     * 不能用 {@code @ConditionalOnMissingBean}，否则会被 Spring Boot 自带的
     * {@code WebMvcConfigurer} Bean 挡住。</p>
     */
    @Bean
    @ConditionalOnProperty(prefix = "uiam.sso", name = "enabled", havingValue = "true", matchIfMissing = true)
    public WebMvcConfigurer uiamSsoWebMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                UiamProperties.SsoProperties sso = properties.getSso();
                // 1) SSO 登录拦截器：未登录 302 重定向到认证中心
                registry.addInterceptor(new UiamSsoInterceptor(sso))
                        .addPathPatterns("/**")
                        .excludePathPatterns(sso.getExcludePaths().toArray(new String[0]));
                // 2) Sa-Token 注解鉴权拦截器：处理 @SaCheckLogin / @SaCheckPermission / @SaCheckRole
                registry.addInterceptor(new SaInterceptor())
                        .addPathPatterns("/**");
            }
        };
    }
}
