package io.choerodon.resource.filter;

import io.choerodon.resource.permission.PublicPermission;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Set;

/**
 * @author dongfan117@gmail.com
 */
public class JwtTokenFilter implements Filter {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenFilter.class);
    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    private final Set<PublicPermission> publicPermissions;
    private final String[] skipPaths;

    public JwtTokenFilter(Set<PublicPermission> publicPermissions, String skipPath) {
        this.publicPermissions = publicPermissions;
        this.skipPaths = StringUtils.tokenizeToStringArray(skipPath, ",");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String uri = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();

        // skipPath 精确匹配放行
        for (String path : skipPaths) {
            if (path.equals(uri)) {
                LOGGER.debug("Skip path matched: {}, passing through.", uri);
                chain.doFilter(request, response);
                return;
            }
        }

        // publicPermission 通配符匹配放行
        for (PublicPermission permission : publicPermissions) {
            if (MATCHER.match(permission.path, uri) && permission.method.matches(method)) {
                LOGGER.debug("Public permission matched: {} {}, passing through.", method, uri);
                chain.doFilter(request, response);
                return;
            }
        }

        // 其余请求直接放行，由 Spring Security Resource Server 接管鉴权
        // 未携带有效 token 的请求会被 BearerTokenAuthenticationFilter 拦截并返回 401
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Do nothing
    }
}
