package com.uiam.starter.sso;

import cn.dev33.satoken.stp.StpUtil;
import com.uiam.starter.config.UiamProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * SSO 登录拦截器。
 *
 * <p>检测到未登录时：
 * <ul>
 *   <li>整页跳转（浏览器直接访问页面）→ 302 重定向到 {@code /sso/login?back=原地址}，
 *       由 Sa-Token 的 {@code SaSsoClientProcessor} 自动跳转认证中心、校验 ticket、回跳原地址。</li>
 *   <li>AJAX / 接口请求（XHR、fetch、Accept: application/json）→ 返回 401 JSON，
 *       由前端识别后主动跳转到 SSO 登录页。</li>
 * </ul>
 * </p>
 */
public class UiamSsoInterceptor implements HandlerInterceptor {

    private final UiamProperties.SsoProperties sso;

    public UiamSsoInterceptor(UiamProperties.SsoProperties sso) {
        this.sso = sso;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 已登录直接放行
        if (StpUtil.isLogin()) {
            return true;
        }

        String back = buildCurrentUrl(request);
        String loginUrl = sso.getLoginPath() + "?back=" + URLEncoder.encode(back, StandardCharsets.UTF_8);

        // AJAX 请求：返回 401，让前端识别后主动跳转 SSO 登录页
        if (isAjaxRequest(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录或会话已失效\"}");
            return false;
        }

        // 整页跳转：302 到 SSO 登录回调
        response.sendRedirect(loginUrl);
        return false;
    }

    /**
     * 判断是否为 AJAX / 接口请求。
     */
    private boolean isAjaxRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        if (requestedWith != null && requestedWith.toLowerCase().contains("xmlhttprequest")) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.toLowerCase().contains("application/json");
    }

    private String buildCurrentUrl(HttpServletRequest request) {
        String url = request.getRequestURL().toString();
        String query = request.getQueryString();
        if (query != null && !query.isEmpty()) {
            url += "?" + query;
        }
        return url;
    }
}
