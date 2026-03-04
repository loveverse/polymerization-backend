package com.lunara.oauth.security.sso;

import com.lunara.oauth.security.config.SecurityProperties;
import com.lunara.oauth.security.util.RequestUtil;
import com.lunara.sso.core.configuration.SsoProperties;
import com.lunara.sso.core.configuration.SsoPropertyService;
import com.lunara.sso.core.standard.StandardSsoPropertyService;

import jakarta.servlet.http.HttpServletRequest;
import java.util.function.Function;

/**
 *
 * @author bojiangzhou 2020/08/24
 */
public class CustomSsoPropertyService extends StandardSsoPropertyService implements SsoPropertyService {

    private final SecurityProperties securityProperties;

    public CustomSsoPropertyService(SecurityProperties securityProperties, SsoProperties ssoProperties) {
        super(ssoProperties);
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
