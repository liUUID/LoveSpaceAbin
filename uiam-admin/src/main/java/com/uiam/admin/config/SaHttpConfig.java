package com.uiam.admin.config;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.http.SaHttpTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 给认证中心注册真实的 HTTP 模板（RestTemplate）。
 *
 * <p>SSO 单点登出（SLO）时，服务端需要主动向各客户端发起 HTTP 请求（推送 logoutCall 回调），
 * 而 Sa-Token 默认的 {@code SaHttpTemplateDefaultImpl} 只是占位桩（会抛 NotImplException），
 * 因此这里用 RestTemplate 提供真正的 HTTP 能力。</p>
 */
@Configuration
public class SaHttpConfig {

    @Bean
    public SaHttpTemplate saHttpTemplate() {
        SaHttpTemplate template = new RestTemplateSaHttpTemplate(new RestTemplate());
        SaManager.setSaHttpTemplate(template);
        return template;
    }

    /**
     * 基于 RestTemplate 的 Sa-Token HTTP 实现。
     */
    public static class RestTemplateSaHttpTemplate implements SaHttpTemplate {

        private final RestTemplate restTemplate;

        public RestTemplateSaHttpTemplate(RestTemplate restTemplate) {
            this.restTemplate = restTemplate;
        }

        @Override
        public String get(String url) {
            return restTemplate.getForObject(url, String.class);
        }

        @Override
        public String postByFormData(String url, Map<String, Object> paramMap) {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            if (paramMap != null) {
                paramMap.forEach((k, v) -> form.add(k, v == null ? "" : String.valueOf(v)));
            }
            HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(form, headers);
            return restTemplate.postForObject(url, entity, String.class);
        }
    }
}
