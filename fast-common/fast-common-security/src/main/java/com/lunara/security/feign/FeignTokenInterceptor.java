package com.lunara.security.feign;

import com.lunara.security.constant.SecurityConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.util.CollectionUtils;

import java.util.Collection;

/**
 * @author root
 * @since 2026/1/7 10:48
 */
public class FeignTokenInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        Collection<String> fromHeader = requestTemplate.headers().get(SecurityConstants.FROM);
        // 带from 请求直接跳过
        if (!CollectionUtils.isEmpty(fromHeader) && fromHeader.contains(SecurityConstants.FROM_IN)) {
            return;
        }

        // 非web 请求直接跳过
        //if (!WebUtils.getRequest().isPresent()) {
        //    return;
        //}
        //HttpServletRequest request = WebUtils.getRequest().get();
        //// 避免请求参数的 query token 无法传递
        //String token = tokenResolver.resolve(request);
        //if (StrUtil.isBlank(token)) {
        //    return;
        //}
        //template.header(HttpHeaders.AUTHORIZATION,
        //        String.format("%s %s", OAuth2AccessToken.TokenType.BEARER.getValue(), token));
    }
}
