package io.choerodon.resource.config;

import com.lunara.core.properties.CoreProperties;
import io.choerodon.core.oauth.CustomJwtAuthenticationConverter;
import io.choerodon.resource.filter.JwtTokenExtractor;
import io.choerodon.resource.filter.JwtTokenFilter;
import io.choerodon.resource.permission.PublicPermissionOperationPlugin;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static jakarta.servlet.DispatcherType.REQUEST;

/**
 * @author dongfan117@gmail.com
 * @updated 迁移至 Spring Security 5.x+，移除 WebSecurityConfigurerAdapter/spring-security-oauth2 依赖
 */
@Configuration
@EnableWebSecurity
public class ChoerodonResourceServerConfiguration {


    private final CoreProperties properties;

    public ChoerodonResourceServerConfiguration(CoreProperties properties) {
        this.properties = properties;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtTokenExtractor jwtTokenExtractor) throws Exception {
        http
                // 对应旧版 configure(WebSecurity) 的 ignoring()
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**", "/prometheus", "/monitor/**").permitAll()
                        .anyRequest().authenticated()
                )
                // 对应旧版 tokenServices + tokenStore + accessTokenConverter 整条链
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(jwtTokenExtractor)
                        .jwt(jwt -> jwt
                                .decoder(jwtDecoder())
                                .jwtAuthenticationConverter(new CustomJwtAuthenticationConverter())
                        )
                        .authenticationEntryPoint((request, response, ex) ->
                                response.sendError(401, "Invalid JWT token.")
                        )
                )
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
                .httpBasic(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }

    /**
     * 替代旧版 JwtTokenStore + JwtAccessTokenConverter + CustomTokenConverter 整条链
     * 只负责验证签名和解析 claims，业务对象转换由 CustomJwtAuthenticationConverter 完成
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        byte[] keyBytes = properties.getOauthJwtKey().getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(secretKey).build();
    }

    @Bean
    public JwtTokenExtractor jwtTokenExtractor() {
        return new JwtTokenExtractor();
    }

    @Bean
    public JwtTokenFilter jwtTokenFilter(PublicPermissionOperationPlugin publicPermissionOperationPlugin) {
        return new JwtTokenFilter(
                publicPermissionOperationPlugin.getPublicPaths(),
                properties.getResource().getSkipPath()
        );
    }

    @Bean
    public FilterRegistrationBean<JwtTokenFilter> jwtTokenFilterRegistration(JwtTokenFilter jwtTokenFilter) {
        String[] patterns = StringUtils.replace(properties.getResource().getPattern(), " ", "").split(",");
        FilterRegistrationBean<JwtTokenFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(jwtTokenFilter);
        registration.addUrlPatterns(patterns);
        registration.setName("jwtTokenFilter");
        registration.setOrder(Ordered.LOWEST_PRECEDENCE - 100);
        registration.setDispatcherTypes(REQUEST);
        return registration;
    }
}