package com.lunara.boot.oauth;

import com.lunara.boot.oauth.config.BootOauthProperties;
import com.lunara.boot.oauth.domain.service.BaseUserService;
import com.lunara.boot.oauth.domain.service.PasswordErrorTimesService;
import com.lunara.boot.oauth.domain.service.UserPasswordService;
import com.lunara.boot.oauth.domain.service.impl.BaseUserServiceImpl;
import com.lunara.boot.oauth.domain.service.impl.PasswordErrorTimesServiceImpl;
import com.lunara.boot.oauth.domain.service.impl.UserPasswordServiceImpl;
import com.lunara.boot.oauth.util.CustomBCryptPasswordEncoder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 *
 * @author bojiangzhou 2019/08/07
 */
@ComponentScan(value = {
        "com.lunara.boot.oauth.domain",
        "com.lunara.boot.oauth.infra",
        "com.lunara.boot.oauth.policy",
        "com.lunara.boot.oauth.strategy",
        "com.lunara.boot.oauth.config",
})
@Configuration
@EnableConfigurationProperties(BootOauthProperties.class)
public class BootOauthConfiguration {

    @Bean
    @ConditionalOnMissingBean(BaseUserService.class)
    public BaseUserService baseUserService() {
        return new BaseUserServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean(PasswordErrorTimesService.class)
    public PasswordErrorTimesService passwordErrorTimesService() {
        return new PasswordErrorTimesServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean(UserPasswordService.class)
    public UserPasswordService userPasswordService() {
        return new UserPasswordServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean(PasswordEncoder.class)
    public PasswordEncoder passwordEncoder() {
        return new CustomBCryptPasswordEncoder();
    }

}
