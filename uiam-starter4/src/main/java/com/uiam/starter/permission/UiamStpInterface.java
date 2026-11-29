package com.uiam.starter.permission;

import cn.dev33.satoken.stp.StpInterface;
import com.uiam.starter.config.UiamProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UiamStpInterface implements StpInterface {

    private final UiamProperties properties;
    private final RestTemplate restTemplate;
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public UiamStpInterface(UiamProperties properties, RestTemplate restTemplate) {
        this.properties = properties;
        this.restTemplate = restTemplate;
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return getRemoteList("permissions", loginId);
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return getRemoteList("roles", loginId);
    }

    private List<String> getRemoteList(String type, Object loginId) {
        String key = type + ":" + loginId;
        if (properties.getPermission().isCacheEnabled()) {
            CacheEntry entry = cache.get(key);
            if (entry != null && !entry.isExpired()) {
                return entry.values;
            }
        }

        String remoteUrl = trimTrailingSlash(properties.getPermission().getRemoteUrl());
        String url = remoteUrl + "/auth/" + type + "?userId=" + loginId;
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {
                    }
            );
            List<String> values = parseListResponse(response.getBody());
            if (properties.getPermission().isCacheEnabled()) {
                cache.put(key, new CacheEntry(values, Instant.now().plusSeconds(properties.getPermission().getCacheTtl())));
            }
            return values;
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> parseListResponse(Map<String, Object> body) {
        if (body == null || !Integer.valueOf(200).equals(body.get("code"))) {
            return Collections.emptyList();
        }
        Object data = body.get("data");
        if (data instanceof List<?>) {
            return ((List<?>) data).stream().map(String::valueOf).toList();
        }
        return Collections.emptyList();
    }

    private String trimTrailingSlash(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private static class CacheEntry {
        private final List<String> values;
        private final Instant expiresAt;

        private CacheEntry(List<String> values, Instant expiresAt) {
            this.values = values;
            this.expiresAt = expiresAt;
        }

        private boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}
