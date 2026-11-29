package com.uiam.admin.config;

import cn.dev33.satoken.sso.SaSsoManager;
import cn.dev33.satoken.sso.config.SaSsoClientModel;
import cn.dev33.satoken.sso.config.SaSsoServerConfig;
import com.uiam.admin.entity.SysSsoClient;
import com.uiam.admin.mapper.SysSsoClientMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

/**
 * SSO 认证中心（服务端）配置。
 *
 * <p>模式三：客户端通过 HTTP + secret-key 签名校验 ticket，无需与认证中心共享 Redis。</p>
 */
@Configuration
public class SsoServerConfig {

    @Bean
    @Primary
    public SaSsoServerConfig saSsoServerConfig(
            SysSsoClientMapper ssoClientMapper,
            @Value("${uiam.sso.server-url:http://localhost:8080}") String serverUrl,
            @Value("${uiam.sso.secret-key:uiam-sso-secret}") String secretKey,
            @Value("${uiam.sso.ticket-timeout:300}") long ticketTimeout,
            @Value("${uiam.sso.check-sign:true}") boolean checkSign,
            @Value("${uiam.sso.allow-anon-client:false}") boolean allowAnonClient) {

        SaSsoServerConfig config = new SaSsoServerConfig();
        config.setMode("server");
        config.setTicketTimeout(ticketTimeout);
        config.setAllowUrl("*");
        config.setHomeRoute(serverUrl);
        config.setIsSlo(true);
        config.setIsCheckSign(checkSign);
        config.setAllowAnonClient(allowAnonClient);
        config.setSecretKey(secretKey);

        // 从数据库加载已注册客户端（表不存在或 DB 不可用时降级为空）
        loadClientsFromDb(config, ssoClientMapper, secretKey);

        SaSsoManager.setServerConfig(config);
        return config;
    }

    private void loadClientsFromDb(SaSsoServerConfig config, SysSsoClientMapper mapper, String defaultSecret) {
        try {
            List<SysSsoClient> clients = mapper.selectList(null);
            if (clients == null) {
                return;
            }
            for (SysSsoClient c : clients) {
                if (c.getIsEnabled() == null || c.getIsEnabled() != 1) {
                    continue;
                }
                SaSsoClientModel model = new SaSsoClientModel();
                model.setClient(c.getClientId());
                model.setAllowUrl(c.getRedirectUri() != null && !c.getRedirectUri().isBlank() ? c.getRedirectUri() : "*");
                model.setSecretKey(c.getClientSecret() != null && !c.getClientSecret().isBlank() ? c.getClientSecret() : defaultSecret);
                model.setIsSlo(true);
                config.getClients().put(c.getClientId(), model);
            }
        } catch (Exception ignored) {
            // 数据库不可用或表不存在：跳过，仅依赖 allowAnonClient 控制接入
        }
    }
}
