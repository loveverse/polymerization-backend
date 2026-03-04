package com.lunara.mybatis.config.interceptor;


import com.lunara.mybatis.helper.CrossSchemaHelper;
import com.lunara.mybatis.helper.DataSecurityHelper;
import com.lunara.mybatis.helper.MultiLanguageHelper;
import com.lunara.mybatis.helper.TenantLimitedHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * <p>
 * 线程缓存清空
 * </p>
 *
 * @author qingsheng.chen 2018/11/10 星期六 10:00
 */
public class HelperInitInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        CrossSchemaHelper.clear();
        DataSecurityHelper.clear();
        MultiLanguageHelper.clear();
        TenantLimitedHelper.clear();
        return HandlerInterceptor.super.preHandle(request, response, handler);
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }
}
