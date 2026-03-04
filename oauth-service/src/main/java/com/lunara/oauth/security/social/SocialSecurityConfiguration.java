package com.lunara.oauth.security.social;

import com.lunara.oauth.security.config.SecurityProperties;
import com.lunara.oauth.security.service.LoginRecordService;
import com.lunara.oauth.security.service.UserAccountService;
import com.lunara.oauth.security.service.UserDetailsBuilder;
import com.lunara.starter.social.core.configuration.SocialPropertyService;
import com.lunara.starter.social.core.provider.SocialProviderRepository;
import com.lunara.starter.social.core.provider.SocialUserProviderRepository;
import com.lunara.starter.social.core.security.SocialAuthenticationProvider;
import com.lunara.starter.social.core.security.SocialSuccessHandler;
import com.lunara.starter.social.core.security.SocialUserDetailsService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Social 配置
 *
 * @author bojiangzhou 2020/08/24
 */
@Configuration
public class SocialSecurityConfiguration {

    @Bean
    @ConditionalOnMissingBean(SocialProviderRepository.class)
    public SocialProviderRepository socialProviderRepository() {
        return new CustomSocialProviderRepository();
    }

    @Bean
    @ConditionalOnMissingBean(SocialUserProviderRepository.class)
    public SocialUserProviderRepository socialUserProviderRepository() {
        return new CustomSocialUserProviderRepository();
    }

    @Bean
    @ConditionalOnMissingBean(SocialUserDetailsService.class)
    public SocialUserDetailsService socialUserDetailsService(UserAccountService userAccountService,
                                                             UserDetailsBuilder userDetailsBuilder,
                                                             LoginRecordService loginRecordService) {
        return new CustomSocialUserDetailsService(userAccountService, userDetailsBuilder, loginRecordService);
    }

    @Bean
    @ConditionalOnMissingBean(SocialAuthenticationProvider.class)
    public SocialAuthenticationProvider socialAuthenticationProvider(SocialUserProviderRepository socialUserProviderRepository,
                                                                     SocialUserDetailsService socialUserDetailsService) {
        return new CustomSocialAuthenticationProvider(socialUserProviderRepository, socialUserDetailsService);
    }

    @Bean
    @ConditionalOnMissingBean(SocialSuccessHandler.class)
    public SocialSuccessHandler socialSuccessHandler(SecurityProperties securityProperties) {
        return new CustomSocialSuccessHandler(securityProperties);
    }

    @Bean
    @ConditionalOnMissingBean(CustomSocialFailureHandler.class)
    public CustomSocialFailureHandler socialFailureHandler(SecurityProperties securityProperties) {
        return new CustomSocialFailureHandler(securityProperties);
    }

    @Bean
    @ConditionalOnMissingBean(SocialPropertyService.class)
    public SocialPropertyService socialPropertyService(SecurityProperties securityProperties) {
        return new CustomSocialPropertyService(securityProperties);
    }

}
