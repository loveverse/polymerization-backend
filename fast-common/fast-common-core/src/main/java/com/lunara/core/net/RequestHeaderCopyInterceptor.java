package com.lunara.core.net;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Enumeration;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import com.lunara.core.base.TokenConstants;
import com.lunara.core.properties.CoreProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import jakarta.annotation.Nonnull;
import jakarta.servlet.http.HttpServletRequest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import io.choerodon.core.convertor.ApplicationContextHelper;
import io.choerodon.core.oauth.CustomUserDetails;
import io.choerodon.core.oauth.DetailsHelper;


/**
 * RestTemplate自动复制请求头信息
 *
 * @author gaokuo.dai@hand-china.com 2018年9月4日下午7:05:06
 */
public class RequestHeaderCopyInterceptor implements ClientHttpRequestInterceptor {

    private static final String CACHE_CONTROL_NO_CACHE = "no-cache";

    private static final Logger logger = LoggerFactory.getLogger(RequestHeaderCopyInterceptor.class);

    private static final String OAUTH_TOKEN_PREFIX = TokenConstants.HEADER_BEARER + " ";
    private final Set<String> ignoreHeader = new CopyOnWriteArraySet<>();

    @Override
    @Nonnull
    public ClientHttpResponse intercept(@Nonnull HttpRequest request, @Nonnull byte[] body,
                                        @Nonnull ClientHttpRequestExecution execution) throws IOException {
        try {
            ServletRequestAttributes originRequestAttribute = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (originRequestAttribute != null) {
                HttpServletRequest originRequest = originRequestAttribute.getRequest();
                Enumeration<String> originHeaderNames = originRequest.getHeaderNames();
                HttpHeaders aimHttpHeaders = request.getHeaders();
                if (originHeaderNames != null) {
                    while (originHeaderNames.hasMoreElements()) {
                        String key = originHeaderNames.nextElement();
                        if (ignoreHeader.contains(key) || aimHttpHeaders.containsKey(key)) {
                            continue;
                        }
                        aimHttpHeaders.add(key, originRequest.getHeader(key));
                    }
                }
                // 没有token的话，补充token，若没有登录信息，补充匿名用户
                if (!aimHttpHeaders.containsKey(TokenConstants.JWT_TOKEN)) {
                    String token = buildJwtWithUserDetail();
                    aimHttpHeaders.add(TokenConstants.JWT_TOKEN, token);
                }
                if (!aimHttpHeaders.containsKey(HttpHeaders.CACHE_CONTROL)) {
                    aimHttpHeaders.add(HttpHeaders.CACHE_CONTROL, CACHE_CONTROL_NO_CACHE);
                }
            } else {
                // 判断当前线程是否有用户上下文，有的话，组装token
                String token = buildJwtWithUserDetail();
                request.getHeaders().add(TokenConstants.JWT_TOKEN, token);
            }
        } catch (Exception e) {
            logger.warn("can not copy header info automatic", e.getCause());
        }
        return execution.execute(request, body);
    }

    /**
     * 构建JWT Token（适配Spring Security 6.x，替换原JwtHelper+MacSigner）
     */
    // FIXME 升级
    private String buildJwtWithUserDetail() throws JsonProcessingException {
        CustomUserDetails customUserDetails = DetailsHelper.getUserDetails();
        if (customUserDetails == null) {
            // 获取不到使用匿名用户
            customUserDetails = DetailsHelper.getAnonymousDetails();
        }

        // 获取Spring上下文及核心Bean
        ApplicationContext applicationContext = ApplicationContextHelper.getContext();
        ObjectMapper objectMapper = applicationContext.getBean(ObjectMapper.class);
        CoreProperties coreProperties = applicationContext.getBean(CoreProperties.class);

        // 1. 获取JWT签名密钥（与原MacSigner使用的密钥一致）
        String signingKey = coreProperties.getOauthJwtKey();
        if (signingKey == null || signingKey.isBlank()) {
            logger.warn("Oauth JWT signing key is empty, JWT token generation will fail!");
            throw new IllegalArgumentException("Oauth JWT signing key is required");
        }

        // 2. 构建JWK源（替代原MacSigner，Spring Security 6标准方式）
        // 基于对称密钥（HMAC）创建JWK，支持HS256算法（与原MacSigner默认算法一致）
        JWKSource<SecurityContext> jwkSource = new ImmutableSecret<>(signingKey.getBytes());

        // 3. 创建JWT编码器（替代原JwtHelper）
        JwtEncoder jwtEncoder = new NimbusJwtEncoder(jwkSource);

        // 4. 构建JWT的Header和Claims（负载）
        // Header：指定签名算法为HS256（与原MacSigner算法一致）
        JwsHeader jwsHeader = JwsHeader.with(() -> "HS256").build();

        // Claims：将CustomUserDetails序列化为JSON作为负载，补充必要的JWT标准字段
        String userDetailsJson = objectMapper.writeValueAsString(customUserDetails);
        JwtClaimsSet claimsSet = JwtClaimsSet.builder()
                .issuer("lunara-core") // 签发者（可自定义）
                .issuedAt(Instant.now()) // 签发时间
                .expiresAt(Instant.now().plus(Duration.ofHours(1))) // 过期时间（1小时，可自定义）
                .subject("user-" + (customUserDetails.getUserId() != null ? customUserDetails.getUserId() : "anonymous")) // 主题
                .claim("userDetails", userDetailsJson) // 自定义字段：存储用户详情JSON
                .build();

        // 5. 编码生成JWT Token
        String jwtToken = jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claimsSet)).getTokenValue();

        // 6. 添加Bearer前缀（与原逻辑一致）
        return OAUTH_TOKEN_PREFIX + jwtToken;
    }

    public void addIgnoreHeader(String key) {
        ignoreHeader.add(key);
    }
}
