package com.lunara.oauth.security.exception;

import lombok.Getter;
import org.springframework.security.core.AuthenticationException;

import java.io.Serial;

/**
 * @author dongfan117@gmail.com
 */
@Getter
public class CustomAuthenticationException extends AuthenticationException {
    @Serial
    private static final long serialVersionUID = -1790169796807241177L;

    private final transient Object[] parameters;

    public CustomAuthenticationException(String msg, Throwable t, Object... parameters) {
        super(msg, t);
        this.parameters = parameters;
    }

    public CustomAuthenticationException(String msg, Object... parameters) {
        super(msg);
        this.parameters = parameters;
    }

}
