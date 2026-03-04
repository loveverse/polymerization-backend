package com.lunara.iam.domain.service.user.interceptor;

import java.util.List;

import org.springframework.stereotype.Component;

import com.lunara.core.interceptor.AbstractInterceptorChainManager;
import com.lunara.core.interceptor.HandlerInterceptor;
import com.lunara.core.interceptor.InterceptorChainBuilder;
import com.lunara.core.interceptor.InterceptorChainConfigurer;
import com.lunara.iam.domain.entity.User;

/**
 *
 * @author bojiangzhou 2020/06/05
 */
@Component
public class UserInterceptorChainManager extends AbstractInterceptorChainManager<User> {

    public UserInterceptorChainManager(List<HandlerInterceptor<User>> handlerInterceptors,
                                       List<InterceptorChainConfigurer<User, InterceptorChainBuilder<User>>> interceptorChainConfigurers) {
        super(handlerInterceptors, interceptorChainConfigurers);
    }
}
