package com.uiam.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uiam.admin.common.R;
import com.uiam.admin.entity.SysSsoClient;
import com.uiam.admin.mapper.SysSsoClientMapper;
import lombok.Data;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * SSO 客户端注册管理接口
 */
@RestController
@RequestMapping("/system/sso-client")
@SaCheckLogin
public class SysSsoClientController {

    private final SysSsoClientMapper ssoClientMapper;

    public SysSsoClientController(SysSsoClientMapper ssoClientMapper) {
        this.ssoClientMapper = ssoClientMapper;
    }

    @GetMapping("/page")
    @SaCheckPermission("system:client:list")
    public R<Page<SysSsoClient>> page(ClientPageQuery query) {
        Page<SysSsoClient> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysSsoClient> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getClientId())) {
            wrapper.like(SysSsoClient::getClientId, query.getClientId());
        }
        if (StringUtils.hasText(query.getClientName())) {
            wrapper.like(SysSsoClient::getClientName, query.getClientName());
        }
        wrapper.orderByDesc(SysSsoClient::getCreateTime);
        Page<SysSsoClient> result = ssoClientMapper.selectPage(page, wrapper);
        result.getRecords().forEach(c -> c.setClientSecret(null));
        return R.ok(result);
    }

    @GetMapping("/{id}")
    @SaCheckPermission("system:client:query")
    public R<SysSsoClient> getById(@PathVariable Long id) {
        SysSsoClient client = ssoClientMapper.selectById(id);
        if (client != null) {
            client.setClientSecret(null);
        }
        return R.ok(client);
    }

    @PostMapping
    @SaCheckPermission("system:client:add")
    public R<Void> add(@RequestBody SysSsoClient client) {
        Long count = ssoClientMapper.selectCount(
                new LambdaQueryWrapper<SysSsoClient>().eq(SysSsoClient::getClientId, client.getClientId()));
        if (count != null && count > 0) {
            return R.fail("客户端标识已存在");
        }
        client.setIsEnabled(1);
        client.setCreateTime(LocalDateTime.now());
        ssoClientMapper.insert(client);
        return R.ok();
    }

    @PutMapping("/{id}")
    @SaCheckPermission("system:client:edit")
    public R<Void> update(@PathVariable Long id, @RequestBody SysSsoClient client) {
        client.setId(id);
        client.setUpdateTime(LocalDateTime.now());
        ssoClientMapper.updateById(client);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission("system:client:del")
    public R<Void> delete(@PathVariable Long id) {
        ssoClientMapper.deleteById(id);
        return R.ok();
    }

    @Data
    public static class ClientPageQuery {
        private Integer pageNum = 1;
        private Integer pageSize = 10;
        private String clientId;
        private String clientName;
    }
}
