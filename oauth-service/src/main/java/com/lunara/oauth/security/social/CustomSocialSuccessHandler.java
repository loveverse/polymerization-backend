package com.lunara.oauth.security.social;

import com.lunara.oauth.security.config.SecurityProperties;
import com.lunara.oauth.security.event.LoginEvent;
import com.lunara.starter.social.core.security.SocialSuccessHandler;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.security.core.Authentication;

import javax.annotation.PostConstruct;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录成功处理器
 *
 * @author bojiangzhou 2019/02/25
 */
public class CustomSocialSuccessHandler extends SocialSuccessHandler implements ApplicationContextAware {

    private SecurityProperties securityProperties;
    private ApplicationContext applicationContext;

    public CustomSocialSuccessHandler(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    @PostConstruct
    private void init() {
        this.setDefaultTargetUrl(securityProperties.getLogin().getSuccessUrl());
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        // 发布登录成功事件
        LoginEvent loginEvent = new LoginEvent(request);
        applicationContext.publishEvent(loginEvent);

        super.onAuthenticationSuccess(request, response, authentication);
    }

    protected SecurityProperties getSecurityProperties() {
        return securityProperties;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}


