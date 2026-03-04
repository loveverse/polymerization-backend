package com.lunara.oauth.security.config;

import com.lunara.oauth.security.exception.CustomAuthenticationException;
import com.lunara.oauth.security.exception.CustomAuthorizationException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

/**
 * @author love
 * @description Spring Security 的过滤器链在 Spring MVC 的 DispatcherServlet 之前执行，在 Spring MVC 配置的跨域无法作用到 Spring Security
 * @since 2025/4/23
 */
@Configuration
@EnableMethodSecurity   // 启用注解机制的安全确认
@RequiredArgsConstructor
public class SecurityConfig {

    // 401
    private final CustomAuthenticationException customAuthenticationException;
    // 403
    private final CustomAuthorizationException customAuthorizationException;


    /**
     * BCryptPasswordEncoder 加密器,可以实现 PasswordEncoder 自定义密码加密校验
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 身份验证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 通配符 Credentials 需设置为 false
        config.setAllowedOrigins(Collections.singletonList("*")); // 允许的前端地址
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS")); // 允许的 HTTP 方法
        config.setAllowedHeaders(Collections.singletonList("*")); // 允许所有请求头
        //config.setAllowCredentials(true); // 需要凭证
        config.setMaxAge(18000L); // 预检请求缓存时间,单位是秒，当前为5小时
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config); // 对所有路径生效
        return source;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);
        //http.getConfigurer(OAuth2AuthorizationServerConfigurer.class)
        //        .oidc(Customizer.withDefaults())
        //        .tokenEndpoint(tokenEndpoint ->
        //                tokenEndpoint.accessTokenRequestConverter()
        //commonHttpSetting(http);
        //http.securityMatcher("/oauth2/**")
        //        .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated());
        //OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);
        //http.getConfigurer(OAuth2AuthorizationServerConfigurer.class).oidc(OidcConfigurer::logoutEndpoint);
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        commonHttpSetting(http);
        http.authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/auth/**", "/oauth2/**")
                .permitAll()
                .anyRequest().authenticated());
        return http.build();
    }


    /**
     * 禁用不必要的默认filter，处理异常响应内容
     */
    private void commonHttpSetting(HttpSecurity http) throws Exception {
        // 禁用SpringSecurity默认filter。这些filter都是非前后端分离项目的产物，用不上.
        // yml配置文件将日志设置DEBUG模式，就能看到加载了哪些filter
        // logging:
        //    level:
        //       org.springframework.security: DEBUG
        // 表单登录/登出、session管理、csrf防护等默认配置，如果不disable。会默认创建默认filter
        http.formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                // requestCache用于重定向，前后端分析项目无需重定向，requestCache也用不上
                .requestCache(cache -> cache
                        .requestCache(new NullRequestCache())
                )
                // 无需给用户一个匿名身份
                .anonymous(AbstractHttpConfigurer::disable);

        // 处理 SpringSecurity 异常响应结果。响应数据的结构，改成业务统一的JSON结构。不要框架默认的响应结构
        http.exceptionHandling(exceptionHandling ->
                exceptionHandling
                        // 认证失败异常
                        .authenticationEntryPoint(customAuthenticationException)
                        // 鉴权失败异常
                        .accessDeniedHandler(customAuthorizationException)
        );
        // 其他未知异常. 尽量提前加载。
        //http.addFilterBefore(globalSpringSecurityExceptionHandler, SecurityContextHolderFilter.class);
    }
}