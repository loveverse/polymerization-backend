package com.lunara.oauth.security.login.username;


import com.lunara.oauth.util.JSON;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author root
 * @since 2025/12/25 17:30
 */
@Slf4j
public class UsernameAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    protected UsernameAuthenticationFilter(String defaultFilterProcessesUrl) {
        super(defaultFilterProcessesUrl);
    }

    protected UsernameAuthenticationFilter(RequestMatcher requiresAuthenticationRequestMatcher) {
        super(requiresAuthenticationRequestMatcher);
    }

    protected UsernameAuthenticationFilter(String defaultFilterProcessesUrl, AuthenticationManager authenticationManager) {
        super(defaultFilterProcessesUrl, authenticationManager);
    }

    protected UsernameAuthenticationFilter(RequestMatcher requiresAuthenticationRequestMatcher, AuthenticationManager authenticationManager) {
        super(requiresAuthenticationRequestMatcher, authenticationManager);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException {
        // 读取请求体内容
        String body = request.getReader().lines()
                .collect(Collectors.joining(System.lineSeparator()));
        Map<String, Object> bodyMap = JSON.parseToMap(body);
        String username = bodyMap.get("username").toString();
        String password = bodyMap.get("password").toString();

        // 封装成Spring Security需要的对象
        UsernameAuthentication authentication = new UsernameAuthentication();
        authentication.setUsername(username);
        authentication.setPassword(password);
        authentication.setAuthenticated(false);

        // 开始登录认证。SpringSecurity会利用 Authentication 对象去寻找 AuthenticationProvider 进行登录认证
        return getAuthenticationManager().authenticate(authentication);
    }
}
