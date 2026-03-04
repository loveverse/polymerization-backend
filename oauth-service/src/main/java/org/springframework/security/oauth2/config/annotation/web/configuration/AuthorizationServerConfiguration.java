package org.springframework.security.oauth2.config.annotation.web.configuration;

import com.lunara.core.properties.CoreProperties;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import io.choerodon.core.oauth.CustomClientDetails;
import io.choerodon.core.oauth.CustomUserDetails;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * @author root
 * @since 2026/3/3 8:34
 */
@Configuration
@RequiredArgsConstructor
public class AuthorizationServerConfiguration {

    @Resource
    private CoreProperties properties;

    /**
     * 授权服务器安全过滤链
     * 替代旧版 AuthorizationEndpoint / TokenEndpoint / CheckTokenEndpoint 等所有端点注册
     * 以下端点自动开启：
     * POST /oauth2/token          （对应旧版 /oauth/token）
     * GET  /oauth2/authorize       （对应旧版 /oauth/authorize）
     * POST /oauth2/introspect      （对应旧版 /oauth/check_token）
     * POST /oauth2/revoke          （对应旧版 /oauth/token/revoke）
     * GET  /oauth2/jwks            （对应旧版 TokenKeyEndpoint）
     */
    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerFilterChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);

        http.getConfigurer(OAuth2AuthorizationServerConfigurer.class)
                // 开启 OIDC（可选）
                .oidc(oidc -> {
                });

        http
                // 未登录时跳转登录页
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login"))
                );

        return http.build();
    }

    /**
     * JWT 编码器（生成 token）
     * 替代旧版 JwtAccessTokenConverter.setSigningKey()
     */
    @Bean
    public JwtEncoder jwtEncoder() {
        byte[] keyBytes = properties.getOauthJwtKey().getBytes(StandardCharsets.UTF_8);
        OctetSequenceKey jwk = new OctetSequenceKey.Builder(keyBytes).build();
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwkSource);
    }

    /**
     * JWT 解码器（验证 token）
     * 替代旧版 JwtTokenStore + JwtAccessTokenConverter 验签部分
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        byte[] keyBytes = properties.getOauthJwtKey().getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(secretKey).build();
    }

    /**
     * Token 自定义器：将业务字段写入 JWT claims
     * 替代旧版 CustomTokenConverter.convertAccessToken()
     * 注意：此处对应之前讨论的"授权服务器侧重查用户"的地方
     */
    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer() {
        return context -> {
            // 用户令牌（授权码 / 密码模式）
            if (context.getPrincipal().getPrincipal() instanceof CustomUserDetails user) {
                JwtClaimsSet.Builder claims = context.getClaims();
                claims.claim("userId", user.getUserId().toString());
                claims.claim("language", user.getLanguage());
                claims.claim("timeZone", user.getTimeZone());
                claims.claim("email", user.getEmail());
                claims.claim("organizationId", user.getOrganizationId().toString());
                claims.claim("admin", user.getIsAdmin());
                claims.claim("realName", user.getRealName());
                claims.claim("roleId", user.getRoleId());
                claims.claim("roleIds", user.getRoleIds());
                claims.claim("siteRoleIds", user.getSiteRoleIds());
                claims.claim("tenantRoleIds", user.getTenantRoleIds());
                claims.claim("roleMergeFlag", user.isRoleMergeFlag());
                claims.claim("tenantId", user.getTenantId());
                claims.claim("tenantNum", user.getTenantNum());
                claims.claim("tenantIds", user.getTenantIds());
                claims.claim("imageUrl", user.getImageUrl());
                claims.claim("roleLabels", user.getRoleLabels());
                claims.claim("userType", user.getUserType());
                if (user.getAdditionInfo() != null) {
                    claims.claim("additionInfo", user.getAdditionInfo());
                }
                if (user.getAdditionInfoMeaning() != null) {
                    claims.claim("additionInfoMeaning", user.getAdditionInfoMeaning());
                }
                if (user.getApiEncryptFlag() != null) {
                    claims.claim("apiEncryptFlag", user.getApiEncryptFlag());
                }
                if (user.getApiReplayFlag() != null) {
                    claims.claim("apiReplayFlag", user.getApiReplayFlag());
                }
                // clientId 信息（用户令牌中可能携带）
                if (user.getClientId() != null) {
                    claims.claim("clientId", user.getClientId());
                    claims.claim("clientName", user.getClientName());
                }
            }

            // 客户端令牌（Client Credentials 模式）
            if (context.getPrincipal().getPrincipal() instanceof CustomClientDetails client) {
                JwtClaimsSet.Builder claims = context.getClaims();
                claims.claim("organizationId", client.getOrganizationId());
                claims.claim("currentRoleId", client.getCurrentRoleId());
                claims.claim("currentTenantId", client.getCurrentTenantId());
                claims.claim("roleIds", client.getRoleIds());
                claims.claim("tenantIds", client.getTenantIds());
                if (client.getApiEncryptFlag() != null) {
                    claims.claim("apiEncryptFlag", client.getApiEncryptFlag());
                }
                if (client.getApiReplayFlag() != null) {
                    claims.claim("apiReplayFlag", client.getApiReplayFlag());
                }
            }
        };
    }

    /**
     * Token 生成器：组装 JwtEncoder + OAuth2TokenCustomizer
     * 替代旧版 AuthorizationServerTokenServices
     */
    @Bean
    public OAuth2TokenGenerator<?> tokenGenerator() {
        JwtGenerator jwtGenerator = new JwtGenerator(jwtEncoder());
        jwtGenerator.setJwtCustomizer(tokenCustomizer());
        return new DelegatingOAuth2TokenGenerator(
                jwtGenerator,
                new OAuth2RefreshTokenGenerator()
        );
    }

    /**
     * 授权服务器基础设置
     * 替代旧版 security.oauth2.authorization.* 配置项
     */
    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
                .tokenEndpoint("/oauth/token")           // 保持旧版路径兼容
                .authorizationEndpoint("/oauth/authorize")
                .tokenIntrospectionEndpoint("/oauth/check_token")
                .tokenRevocationEndpoint("/oauth/token/revoke")
                .jwkSetEndpoint("/oauth/jwks")
                .build();
    }
}
