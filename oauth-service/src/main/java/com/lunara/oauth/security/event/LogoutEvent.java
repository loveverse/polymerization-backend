package com.lunara.oauth.security.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import org.springframework.security.core.Authentication;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.Serial;

/**
 * 登出成功事件
 *
 * @author bojiangzhou 2020/08/24
 */
@Getter
public class LogoutEvent extends ApplicationEvent {
    @Serial
    private static final long serialVersionUID = 7477787184984693637L;

    private final HttpServletRequest servletRequest;
    private final HttpServletResponse servletResponse;
    private final Authentication authentication;

    public LogoutEvent(HttpServletRequest servletRequest, HttpServletResponse servletResponse, Authentication authentication) {
        super(servletRequest);
        this.servletRequest = servletRequest;
        this.servletResponse = servletResponse;
        this.authentication = authentication;
    }

}
