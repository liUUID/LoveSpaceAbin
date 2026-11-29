package com.uiam.starter.sso;

import cn.dev33.satoken.sso.processor.SaSsoClientProcessor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SSO 客户端统一入口（由 Starter 自动提供，接入方零代码）。
 *
 * <ul>
 *   <li>{@code /sso/login}      —— 登录回调（校验 ticket 并登录后跳转 back）</li>
 *   <li>{@code /sso/logout}     —— 单点登出</li>
 *   <li>{@code /sso/logoutCall} —— 接收认证中心登出回调</li>
 * </ul>
 */
@RestController
public class SsoClientController {

    @RequestMapping("/sso/*")
    public Object ssoRequest() {
        return SaSsoClientProcessor.instance.dister();
    }
}
