package com.lunara.oauth.security.event;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;

import java.io.Serial;

/**
 * 认证成功事件
 *
 * @author bojiangzhou 2020/08/24
 */
@Getter
public class AuthorizeEvent extends ApplicationEvent {
    @Serial
    private static final long serialVersionUID = 3306977780488580184L;

    private final HttpServletRequest servletRequest;
    private final OAuth2Authorization authorization;
    private final OAuth2AccessTokenResponse accessTokenResponse;

    public AuthorizeEvent(HttpServletRequest servletRequest, OAuth2Authorization authorization, OAuth2AccessTokenResponse accessTokenResponse) {
        super(accessTokenResponse);
        this.servletRequest = servletRequest;
        this.authorization = authorization;
        this.accessTokenResponse = accessTokenResponse;
    }

}
