package com.lunara.oauth.security.login.username;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * @author root
 * @since 2025/12/25 17:31
 */
@Getter
@Setter

public class UsernameAuthentication extends AbstractAuthenticationToken {
    private String username;
    private String password;

    public UsernameAuthentication() {
        super(null);
    }
    public UsernameAuthentication(Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
    }

    @Override
    public Object getCredentials() {
        return isAuthenticated() ? null : password;
    }

    @Override
    public Object getPrincipal() {
        // 认证成功后，返回用户信息
        return isAuthenticated() ? null : username;
    }
}
