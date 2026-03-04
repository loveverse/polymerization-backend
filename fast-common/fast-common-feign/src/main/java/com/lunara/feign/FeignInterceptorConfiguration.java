package com.lunara.feign;

import feign.RequestInterceptor;
import com.lunara.core.properties.CoreProperties;
import com.lunara.feign.aspect.FeignClientAspect;
import com.lunara.feign.interceptor.AccessTokenInterceptor;
import com.lunara.feign.interceptor.CompositeRequestInterceptor;
import com.lunara.feign.interceptor.FeignRequestInterceptor;
import com.lunara.feign.interceptor.JwtRequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 拦截feign 配置类
 * @author XCXCXCXCX
 */
@Configuration
public class FeignInterceptorConfiguration {

    @Bean
    public FeignClientAspect feignClientAspect(){
        return new FeignClientAspect();
    }

    @Bean
    public JwtRequestInterceptor jwtRequestInterceptor(CoreProperties coreProperties){
        return new JwtRequestInterceptor(coreProperties);
    }

    @Bean
    public AccessTokenInterceptor accessTokenInterceptor() {
        return new AccessTokenInterceptor();
    }

    @Bean
    public RequestInterceptor requestInterceptor(List<FeignRequestInterceptor> interceptors){
        return new CompositeRequestInterceptor(interceptors);
    }

}
