package com.lunara.oauth.security.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import jakarta.servlet.http.HttpServletRequest;

import java.io.Serial;

/**
 * 登录成功事件
 *
 * @author bojiangzhou 2020/08/24
 */
@Getter
public class LoginEvent extends ApplicationEvent {
    @Serial
    private static final long serialVersionUID = -4864790878637685278L;

    private final HttpServletRequest servletRequest;

    public LoginEvent(HttpServletRequest servletRequest) {
        super(servletRequest);
        this.servletRequest = servletRequest;
    }

}
