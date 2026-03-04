package io.choerodon.resource.filter;

import com.lunara.core.variable.RequestVariableHolder;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;

import java.util.List;

/**
 * @author dongfan117@gmail.com
 */
public class JwtTokenExtractor implements BearerTokenResolver {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenExtractor.class);

    /**
     * 兜底解析器：如果自定义 Header 取不到，回退到标准 Authorization: Bearer xxx
     */
    private final DefaultBearerTokenResolver defaultResolver = new DefaultBearerTokenResolver();

    // ----------------------------------------------------------------
    //  BearerTokenResolver 实现（Servlet，Resource Server 自动调用）
    // ----------------------------------------------------------------

    @Override
    public String resolve(HttpServletRequest request) {
        // 优先从自定义 Header 取（hzero 约定）
        String token = extractHeaderToken(request);
        if (StringUtils.isNotBlank(token)) {
            return token;
        }

        // 兜底：标准 Authorization Header
        LOGGER.debug("Token not found in {}, fallback to Authorization header.", RequestVariableHolder.HEADER_JWT);
        return defaultResolver.resolve(request);
    }

    /**
     * 静态方法，供外部（如 Filter）直接调用
     */
    public static String extractToken(HttpServletRequest request) {
        return extractHeaderToken(request);
    }

    private static String extractHeaderToken(HttpServletRequest request) {
        var headers = request.getHeaders(RequestVariableHolder.HEADER_JWT);

        String value = null;
        while (headers.hasMoreElements()) {
            String candidate = (String) headers.nextElement();
            if (candidate.toLowerCase().startsWith(RequestVariableHolder.HEADER_BEARER.toLowerCase())) {
                value = candidate;
                break;
            }
        }

        if (value == null) {
            value = (String) request.getAttribute(RequestVariableHolder.HEADER_JWT);
        }

        return extractBearerValue(value);
    }

    // ----------------------------------------------------------------
    //  Reactive 静态方法（WebFlux / Gateway Filter 手动调用）
    // ----------------------------------------------------------------

    public static String extractToken(ServerHttpRequest request) {
        String token = extractHeaderToken(request);
        if (token == null) {
            LOGGER.debug("Token not found in headers and request parameters.");
        }
        return token;
    }

    private static String extractHeaderToken(ServerHttpRequest request) {
        // 优先从 Header 取
        List<String> values = request.getHeaders().get(RequestVariableHolder.HEADER_JWT);
        if (values != null) {
            for (String value : values) {
                if (value != null && value.toLowerCase().startsWith(RequestVariableHolder.HEADER_BEARER.toLowerCase())) {
                    return extractBearerValue(value);
                }
            }
        }

        // 兜底从 query param 取
        values = request.getQueryParams().get(RequestVariableHolder.HEADER_JWT);
        if (values != null) {
            for (String value : values) {
                if (value != null && value.toLowerCase().startsWith(RequestVariableHolder.HEADER_BEARER.toLowerCase())) {
                    return extractBearerValue(value);
                }
            }
        }

        return null;
    }

    // ----------------------------------------------------------------
    //  公共工具：截取 Bearer 后面的 token 值
    // ----------------------------------------------------------------

    private static String extractBearerValue(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        String tokenValue = value.substring(RequestVariableHolder.HEADER_BEARER.length()).trim();
        // 兼容逗号分隔的多 token 场景，取第一个
        int commaIndex = tokenValue.indexOf(',');
        if (commaIndex > 0) {
            tokenValue = tokenValue.substring(0, commaIndex);
        }
        return StringUtils.trimToNull(tokenValue);
    }
}