package com.uiam.starter.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * UIAM Starter 配置项，绑定 `uiam.*` 前缀。
 */
@Data
@ConfigurationProperties(prefix = "uiam")
public class UiamProperties {

    private SsoProperties sso = new SsoProperties();
    private PermissionProperties permission = new PermissionProperties();

    /**
     * SSO 客户端配置（模式三）
     */
    @Data
    public static class SsoProperties {

        /** 是否启用 SSO 拦截 */
        private boolean enabled = true;

        /** 认证中心后端地址（模式三下客户端通过 HTTP 与其通信） */
        private String serverUrl = "http://localhost:8080";

        /** 客户端唯一标识，需在认证中心注册 */
        private String clientId = "default-client";

        /** 客户端密钥，需与认证中心注册的一致 */
        private String clientSecret = "uiam-sso-secret";

        /** 客户端 SSO 登录回调路径 */
        private String loginPath = "/sso/login";

        /** 是否启用单点登出 (SLO) */
        private boolean isSlo = true;

        /** 是否校验接口签名（生产环境必须为 true） */
        private boolean isCheckSign = true;

        /** 不触发 SSO 拦截的路径 */
        private List<String> excludePaths = new ArrayList<>(List.of(
                "/error", "/static/**", "/public/**", "/assets/**", "/favicon.ico", "/sso/**"
        ));
    }

    /**
     * 远程权限拉取配置
     */
    @Data
    public static class PermissionProperties {

        /** 权限查询接口地址（认证中心） */
        private String remoteUrl = "http://localhost:8080";

        /** 是否开启本地缓存 */
        private boolean cacheEnabled = true;

        /** 缓存过期秒数 */
        private int cacheTtl = 300;
    }
}
