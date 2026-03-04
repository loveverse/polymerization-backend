package com.lunara.oauth.security.social;

import com.lunara.oauth.security.config.SecurityProperties;
import com.lunara.oauth.security.util.RequestUtil;
import com.lunara.starter.social.core.configuration.SocialPropertyService;

import jakarta.servlet.http.HttpServletRequest;
import java.util.function.Function;

/**
 *
 * @author bojiangzhou 2020/08/24
 */
public class CustomSocialPropertyService implements SocialPropertyService {

    private final SecurityProperties securityProperties;

    public CustomSocialPropertyService(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    @Override
    public String getBaseUrl() {
        return securityProperties.getBaseUrl();
    }

    @Override
    public Function<HttpServletRequest, String> getDynamicBaseUrlFunction() {
        return RequestUtil::getBaseURL;
    }

    @Override
    public boolean isEnableHttps() {
        return securityProperties.isEnableHttps();
    }

    @Override
    public String getLoginPage() {
        return securityProperties.getLogin().getPage();
    }
}
