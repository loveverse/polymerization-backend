package com.lunara.oauth.security.sms;

import com.lunara.core.message.MessageAccessor;
import com.lunara.oauth.domain.entity.User;
import com.lunara.oauth.domain.service.AuditLoginService;
import com.lunara.oauth.security.config.SecurityProperties;
import com.lunara.oauth.security.constant.LoginType;
import com.lunara.oauth.security.constant.SecurityAttributes;
import com.lunara.oauth.security.exception.CustomAuthenticationException;
import com.lunara.oauth.security.service.LoginRecordService;
import com.lunara.oauth.security.util.LoginUtil;
import com.lunara.oauth.security.util.RequestUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录失败处理器
 *
 * @author bojiangzhou 2019/02/25
 */
public class SmsAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(SmsAuthenticationFailureHandler.class);

    private final LoginRecordService loginRecordService;
    private final SecurityProperties securityProperties;
    private final AuditLoginService auditLoginService;

    private final String mobileParameter;
    private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

    public SmsAuthenticationFailureHandler(LoginRecordService loginRecordService,
                                           SecurityProperties securityProperties, AuditLoginService auditLoginService) {
        this.loginRecordService = loginRecordService;
        this.securityProperties = securityProperties;
        this.auditLoginService = auditLoginService;

        this.mobileParameter = securityProperties.getLogin().getMobileParameter();
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String mobile = request.getParameter(mobileParameter);
        String message = exception.getMessage();

        HttpSession session = request.getSession();
        User loginUser = loginRecordService.getLocalLoginUser();
        session.setAttribute(SecurityAttributes.SECURITY_LOGIN_USERNAME, mobile);

        if (loginUser != null) {
            session.setAttribute(SecurityAttributes.SECURITY_LOGIN_USER, loginUser);
        }

        LOGGER.debug("user login failed(sms), username={}, exMsg={}", mobile, message);

        if (loginUser == null) {
            loginUser = new User();
            loginUser.setPhone(mobile);
        }
        Object[] parameters = null;
        if (exception instanceof CustomAuthenticationException) {
            CustomAuthenticationException ex = (CustomAuthenticationException) exception;
            parameters = ex.getParameters();
        }

        // 捕获异常，异步记录登录失败日志
        auditLoginService.addLogFailureRecord(request, loginUser,
                MessageAccessor.getMessage(exception.getMessage(), parameters, LoginUtil.getLanguageLocale()).desc());
        session.setAttribute(SecurityAttributes.SECURITY_LAST_EXCEPTION, MessageAccessor.getMessage(exception.getMessage(), parameters, LoginUtil.getLanguageLocale()).desc());

        String URL = RequestUtil.getBaseURL(request) + securityProperties.getLogin().getPage();
        redirectStrategy.sendRedirect(request, response, URL + "?type=" + LoginType.SMS.code() + "&" + SecurityAttributes.SECURITY_LOGIN_USERNAME + "=" + mobile);
    }
}
