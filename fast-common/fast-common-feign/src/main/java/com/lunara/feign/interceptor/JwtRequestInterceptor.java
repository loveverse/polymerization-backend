package com.lunara.feign.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lunara.core.properties.CoreProperties;
import com.lunara.core.variable.RequestVariableHolder;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import feign.RequestTemplate;
import io.choerodon.core.oauth.DetailsHelper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;


/**
 * 拦截feign请求，为requestTemplate加上oauth token请求头
 *
 * @author bojiangzhou 2019/08/22
 */
@Slf4j
@RequiredArgsConstructor
public class JwtRequestInterceptor implements FeignRequestInterceptor {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String BEARER_PREFIX = "Bearer ";
    private JWSSigner signer;


    private final CoreProperties coreProperties;


    @PostConstruct
    private void init() throws JOSEException {
        // 使用 HMAC-SHA256，密钥至少 32 字节
        byte[] secret = coreProperties.getOauthJwtKey().getBytes();
        this.signer = new MACSigner(secret);
    }

    @Override
    public int getOrder() {
        return -1000;
    }

    @Override
    public void apply(RequestTemplate template) {
        String token = null;
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                // 场景1：JWT 认证（网关转发过来的请求）
                // 直接透传原始 token，无需重新签发，性能最优且避免签名密钥不一致问题
                if (authentication instanceof JwtAuthenticationToken jwtAuth) {
                    Jwt jwt = jwtAuth.getToken();
                    token = BEARER_PREFIX + jwt.getTokenValue();
                } else {
                    // 场景2：UsernamePasswordAuthenticationToken（内部服务注入场景）
                    // principal 是 CustomUserDetails，无原始 JWT，重新签发
                    Object principal = authentication.getPrincipal();
                    token = BEARER_PREFIX + buildJwt(principal);
                }
            }

            // 场景4：无认证上下文（匿名请求），使用匿名用户兜底
            if (token == null) {
                log.debug("Feign request: no authentication found, fallback to AnonymousUser.");
                token = BEARER_PREFIX + buildJwt(DetailsHelper.getAnonymousDetails());
            }
        } catch (Exception e) {
            log.error("generate jwt token failed {}", e.getMessage());
        }
        template.header(RequestVariableHolder.HEADER_JWT, token);
        // 透传路由标签（移除 HystrixRequestContext 依赖，直接读 ThreadLocal）
        String label = RequestVariableHolder.LABEL.get();
        if (label != null) {
            template.header(RequestVariableHolder.HEADER_LABEL, label);
        }
    }

    /**
     * 将对象序列化为 JWT payload 并用本地密钥签名
     * 仅用于无原始 JWT 的内部场景（批处理、定时任务、匿名请求）
     */
    private String buildJwt(Object payload) throws Exception {
        String json = OBJECT_MAPPER.writeValueAsString(payload);
        JWSObject jwsObject = new JWSObject(
                new JWSHeader(JWSAlgorithm.HS256),
                new Payload(json)
        );
        jwsObject.sign(signer);
        return jwsObject.serialize();
    }

}
