package com.lunara.oauth.security.sso;

import com.lunara.oauth.security.config.SecurityProperties;
import com.lunara.oauth.security.service.LoginRecordService;
import com.lunara.oauth.security.service.UserAccountService;
import com.lunara.oauth.security.service.UserDetailsBuilder;
import com.lunara.sso.core.configuration.SsoProperties;
import com.lunara.sso.core.configuration.SsoPropertyService;
import com.lunara.sso.core.service.SsoLogoutUrlRecordService;
import com.lunara.sso.core.service.SsoUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SSO 配置
 *
 * @author bojiangzhou 2020/08/24
 */
@Configuration
public class SsoSecurityConfiguration {

    @Autowired
    private UserAccountService userAccountService;
    @Autowired
    private UserDetailsBuilder userDetailsBuilder;
    @Autowired
    private LoginRecordService loginRecordService;

    @Bean
    @ConditionalOnMissingBean(SsoUserDetailsService.class)
    public SsoUserDetailsService ssoUserDetailsService() {
        return new CustomSsoUserDetailsService(userAccountService, userDetailsBuilder, loginRecordService);
    }

    @Bean
    @ConditionalOnMissingBean(SsoLogoutUrlRecordService.class)
    public SsoLogoutUrlRecordService ssoLogoutUrlRecordService() {
        return new CustomSsoLogoutUrlRecordService(loginRecordService);
    }

    @Bean
    public SsoPropertyService ssoPropertyService(SecurityProperties securityProperties, SsoProperties ssoProperties) {
        return new CustomSsoPropertyService(securityProperties, ssoProperties);
    }

    @Bean
    @ConditionalOnMissingBean(SsoClientLogoutListener.class)
    public SsoClientLogoutListener ssoClientLogoutListener() {
        return new SsoClientLogoutListener();
    }

}
