package com.lunara.oauth.security.sms;

import org.springframework.security.authentication.AuthenticationDetailsSource;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 自定义获取 AuthenticationDetails 用于封装传进来的短信验证码
 *
 * @author bojiangzhou 2019/02/25
 */
public class SmsAuthenticationDetailsSource implements AuthenticationDetailsSource<HttpServletRequest, WebAuthenticationDetails> {

    @Override
    public WebAuthenticationDetails buildDetails(HttpServletRequest request) {
        return new SmsAuthenticationDetails(request);
    }


}
