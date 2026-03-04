package com.lunara.oauth.security.exception;

import cn.hutool.json.JSONUtil;
import com.lunara.core.http.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author love
 * @description 认证成功(Authentication), 但无权访问时。会执行这个方法 403
 * @since 2025/5/30 8:35
 */
@Component
@Slf4j
public class CustomAuthorizationException implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException {
        log.warn("无权限访问: {}", accessDeniedException.getMessage());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSONUtil.toJsonStr(ResponseCode.FORBIDDEN.getResponse(accessDeniedException.getMessage())));
    }
}
