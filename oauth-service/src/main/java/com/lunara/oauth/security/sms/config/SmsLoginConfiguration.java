package com.lunara.oauth.security.sms.config;

import com.lunara.core.captcha.CaptchaMessageHelper;
import com.lunara.oauth.domain.service.AuditLoginService;
import com.lunara.oauth.security.config.SecurityProperties;
import com.lunara.oauth.security.service.LoginRecordService;
import com.lunara.oauth.security.service.UserAccountService;
import com.lunara.oauth.security.sms.SmsAuthenticationDetailsSource;
import com.lunara.oauth.security.sms.SmsAuthenticationFailureHandler;
import com.lunara.oauth.security.sms.SmsAuthenticationProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * 短信登录配置
 *
 * @author bojiangzhou 2019/02/25
 */
@Configuration
public class SmsLoginConfiguration {

    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private CaptchaMessageHelper captchaMessageHelper;
    @Autowired
    private UserAccountService userAccountService;
    @Autowired
    private LoginRecordService loginRecordService;
    @Autowired
    private SecurityProperties securityProperties;
    @Autowired
    private AuditLoginService auditLoginService;

    @Bean
    public SmsAuthenticationFailureHandler smsAuthenticationFailureHandler() {
        return new SmsAuthenticationFailureHandler(loginRecordService, securityProperties, auditLoginService);
    }

    @Bean
    public SmsAuthenticationDetailsSource smsAuthenticationDetailsSource() {
        return new SmsAuthenticationDetailsSource();
    }

    @Bean
    public SmsAuthenticationProvider smsAuthenticationProvider() {
        return new SmsAuthenticationProvider(userDetailsService, captchaMessageHelper,
                userAccountService, loginRecordService);
    }

}
