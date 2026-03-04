package com.lunara.oauth.domain.service.impl;

import com.lunara.oauth.domain.service.ClearResourceService;
import com.lunara.oauth.security.custom.CustomClientDetailsService;
import com.lunara.oauth.security.custom.CustomUserDetailsService;
import com.lunara.oauth.security.service.LoginRecordService;
import com.lunara.oauth.security.sso.CustomSsoUserDetailsService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author bojiangzhou 2020/05/25
 */
public class ClearResourceServiceImpl implements ClearResourceService {

    @Resource
    private LoginRecordService loginRecordService;

    @Override
    public void cleaningResource() {
        // 清理登录用户
        loginRecordService.clearLocalLoginUser();

        // 清理 UserDetails
        CustomUserDetailsService.clearLocalResource();

        // 清理 ClientDetails
        CustomClientDetailsService.clearLocalResource();

        // 清理 SSO UserDetails
        CustomSsoUserDetailsService.clearLocalResource();
    }
}
