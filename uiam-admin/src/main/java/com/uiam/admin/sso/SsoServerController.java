package com.uiam.admin.sso;

import cn.dev33.satoken.sso.processor.SaSsoServerProcessor;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.uiam.admin.entity.SysUser;
import com.uiam.admin.service.ISysUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RestController
public class SsoServerController {

    private final ISysUserService userService;
    private final String authUrl;

    public SsoServerController(ISysUserService userService,
                               @Value("${uiam.sso.auth-url:http://localhost:3000/login-sso}") String authUrl) {
        this.userService = userService;
        this.authUrl = authUrl;
    }

    @GetMapping("/sso/auth")
    public Object ssoAuth(HttpServletRequest request, HttpServletResponse response) throws Exception {
        if (!StpUtil.isLogin()) {
            String currentUrl = request.getRequestURL().toString();
            String query = request.getQueryString();
            if (query != null) { currentUrl += "?" + query; }
            String redirectParam = URLEncoder.encode(currentUrl, StandardCharsets.UTF_8);
            response.sendRedirect(authUrl + "?redirect=" + redirectParam);
        return null;
        }
        return SaSsoServerProcessor.instance.dister();
    }

    @RequestMapping("/sso/*")
    public Object ssoRequest() {
        return SaSsoServerProcessor.instance.dister();
    }

    @RequestMapping("/sso/userinfo")
    public SaResult userinfo(@RequestParam(required = false) String loginId) {
        if (loginId == null) {
            loginId = String.valueOf(StpUtil.getLoginIdDefaultNull());
        }
        if (loginId == null || "null".equals(loginId)) {
            return SaResult.error("not login");
        }
        Long userId = Long.valueOf(loginId);
        SysUser user = userService.getById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return SaResult.error("user unavailable");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("avatar", user.getAvatar());
        data.put("permissions", userService.getPermissionCodes(userId));
        data.put("roles", userService.getRoleKeys(userId));
        return SaResult.data(data);
    }
}