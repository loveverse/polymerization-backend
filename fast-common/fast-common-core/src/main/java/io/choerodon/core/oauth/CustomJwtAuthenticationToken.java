package io.choerodon.core.oauth;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import javax.security.auth.Subject;
import java.util.Collection;

/**
 * @author root
 * @since 2026/3/2 13:47
 */
public class CustomJwtAuthenticationToken  extends JwtAuthenticationToken {

    private final Object customPrincipal;

    /**
     * @param jwt             原始 JWT
     * @param authorities     权限列表（用户令牌来自 roles，客户端令牌来自 scope）
     * @param customPrincipal 业务对象：CustomUserDetails 或 CustomClientDetails
     */
    public CustomJwtAuthenticationToken(Jwt jwt,
                                        Collection<? extends GrantedAuthority> authorities,
                                        Object customPrincipal) {
        super(jwt, authorities, resolveName(customPrincipal));
        this.customPrincipal = customPrincipal;
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    /**
     * 直接返回业务对象，而非父类的 String name
     */
    @Override
    public Object getPrincipal() {
        return customPrincipal;
    }

    /**
     * 从业务对象中解析 name，兼容父类 getName()
     */
    private static String resolveName(Object principal) {
        if (principal instanceof CustomUserDetails u) {
            return u.getUsername();
        }
        if (principal instanceof CustomClientDetails c) {
            return c.getClientId();
        }
        return String.valueOf(principal);
    }

    @Override
    public boolean implies(Subject subject) {
        return super.implies(subject);
    }
}
