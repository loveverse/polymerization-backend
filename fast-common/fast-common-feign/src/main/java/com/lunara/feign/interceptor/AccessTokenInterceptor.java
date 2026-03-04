package com.lunara.feign.interceptor;

import com.lunara.core.base.TokenConstants;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;



/**
 * @author qingsheng.chen@hand-china.com
 */
public class AccessTokenInterceptor implements FeignRequestInterceptor {
    @Override
    public void apply(RequestTemplate template) {
        if (RequestContextHolder.getRequestAttributes() != null) {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes) {
                HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
                String authorization = request.getHeader(TokenConstants.HEADER_AUTH);
                if (StringUtils.isNotBlank(authorization)) {
                    template.header(TokenConstants.HEADER_AUTH, authorization);
                }
            }
        }
    }
}
