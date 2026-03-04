package com.lunara.oauth.security.secheck;

import com.lunara.oauth.security.config.SecurityProperties;
import com.lunara.oauth.security.custom.BaseAuthenticationSuccessHandler;
import org.springframework.security.core.Authentication;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 二次校验认证成功处理器
 *
 * @author bergturing 2021/06/18
 */
public class SecCheckAuthenticationSuccessHandler extends BaseAuthenticationSuccessHandler {
    public SecCheckAuthenticationSuccessHandler(SecurityProperties securityProperties) {
        super(securityProperties);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
