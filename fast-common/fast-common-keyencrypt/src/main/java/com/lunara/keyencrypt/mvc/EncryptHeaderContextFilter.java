package com.lunara.keyencrypt.mvc;

import com.lunara.keyencrypt.core.EncryptContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;

import java.io.IOException;

/**
 * @author : peng.yu01@hand-china.com 2019/10/21 11:48
 */
public class EncryptHeaderContextFilter implements Filter, PriorityOrdered {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // do nothing
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        try {
            HttpServletRequest servletRequest = (HttpServletRequest) request;
            String encrypt = servletRequest.getHeader(EncryptContext.HEADER_ENCRYPT);
            if (EncryptContext.isAllowedEncrypt() && StringUtils.isNotEmpty(encrypt)) {
                EncryptContext.setEncryptType(encrypt);
            }
            chain.doFilter(request, response);
        } finally {
            EncryptContext.clear();
        }
    }

    @Override
    public void destroy() {
        // do nothing
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 50;
    }
}
