package com.lunara.oauth.config;

import com.lunara.oauth.domain.service.*;
import com.lunara.oauth.domain.service.impl.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 领域服务配置
 *
 * @author bojiangzhou 2018/08/02
 */
@Configuration
public class DomainConfiguration {

    @Bean
    @ConditionalOnMissingBean(AuditLoginService.class)
    public AuditLoginService auditLoginService() {
        return new AuditLoginServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean(ClearResourceService.class)
    public ClearResourceService clearResourceService() {
        return new ClearResourceServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean(LanguageService.class)
    public LanguageService languageService() {
        return new LanguageServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean(OauthPageService.class)
    public OauthPageService oauthPageService() {
        return new OauthPageServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean(PasswordService.class)
    public PasswordService passwordService() {
        return new PasswordServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean(UserLoginService.class)
    public UserLoginService userLoginService() {
        return new UserLoginServiceImpl();
    }


}
