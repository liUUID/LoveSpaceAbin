package com.uiam.starter.http;

import cn.dev33.satoken.http.SaHttpTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 基于 Spring RestTemplate 的 Sa-Token HTTP 实现。
 *
 * <p>Sa-Token 模式三客户端通过 HTTP 与认证中心通信（校验 ticket / 单点登出），
 * 但默认的 {@code SaHttpTemplateDefaultImpl} 只是一个占位桩（会抛 NotImplException），
 * 因此这里用 RestTemplate 提供真正的 HTTP 能力。</p>
 */
public class RestTemplateSaHttpTemplate implements SaHttpTemplate {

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
