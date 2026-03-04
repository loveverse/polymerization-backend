package com.lunara.core.helper;

import com.lunara.core.properties.CoreProperties;
import io.choerodon.core.oauth.CustomJwtAuthenticationConverter;
import io.choerodon.core.oauth.CustomUserDetails;
import io.choerodon.resource.filter.JwtTokenExtractor;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 解析 JwtToken，从请求中提取 CustomUserDetails
 * 替代旧版依赖 ResourceServerTokenServices / JwtTokenStore / JwtAccessTokenConverter 的实现
 *
 * @author bojiangzhou 2018/10/09
 * @updated 迁移至 Spring Security 5.x+，移除 spring-security-oauth2 依赖
 */
public class DetailsExtractor {

    private static final Logger LOGGER = LoggerFactory.getLogger(DetailsExtractor.class);

    private final JwtDecoder jwtDecoder;

    public DetailsExtractor(CoreProperties properties) {
        byte[] keyBytes = properties.getOauthJwtKey().getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        this.jwtDecoder = NimbusJwtDecoder.withSecretKey(secretKey).build();
    }

    /**
     * 支持外部传入 JwtDecoder（便于测试 / Spring 托管场景）
     */
    public DetailsExtractor(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    /**
     * 从 Servlet 请求中提取 CustomUserDetails
     */
    public CustomUserDetails extractDetails(HttpServletRequest request) {
        String jwtToken = JwtTokenExtractor.extractToken(request);
        return doExtract(jwtToken);
    }

    /**
     * 从 Reactive 请求中提取 CustomUserDetails
     */
    public CustomUserDetails extractDetails(ServerHttpRequest request) {
        String jwtToken = JwtTokenExtractor.extractToken(request);
        return doExtract(jwtToken);
    }

    /**
     * 核心提取逻辑
     * 旧版：tokenServices.loadAuthentication() → OAuth2Authentication → getDetails()
     * 新版：JwtDecoder.decode() → Jwt → CustomJwtAuthenticationConverter.convertUser()
     */
    private CustomUserDetails doExtract(String jwtToken) {
        if (StringUtils.isBlank(jwtToken)) {
            LOGGER.info("Can't extract jwt_token from request header.");
            return null;
        }

        try {
            // 验签 + 解析 claims（对应旧版 tokenServices.loadAuthentication()）
            Jwt jwt = jwtDecoder.decode(jwtToken);
            Map<String, Object> claims = jwt.getClaims();

            // 客户端令牌不含 userId，无用户信息可提取
            if (!claims.containsKey("userId")) {
                LOGGER.info("JWT is client token, no user details available.");
                return null;
            }

            // 对应旧版 auth.getDetails() instanceof CustomUserDetails
            return CustomJwtAuthenticationConverter.convertUser(jwt, claims);

        } catch (Exception e) {
            LOGGER.warn("Can't load authentication from jwt_token: {}", e.getMessage());
            return null;
        }
    }
}