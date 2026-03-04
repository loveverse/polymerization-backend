package com.lunara.oauth.security.secheck;

import com.lunara.core.message.MessageAccessor;
import com.lunara.oauth.domain.entity.User;
import com.lunara.oauth.domain.service.AuditLoginService;
import com.lunara.oauth.security.config.SecurityProperties;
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
 * @author bergturing 2020/08/25
 */
public class SecCheckAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(SecCheckAuthenticationFailureHandler.class);

    private final LoginRecordService loginRecordService;
    private final SecurityProperties securityProperties;
    private final AuditLoginService auditLoginService;

    private final String secCheckTypeParameter;
    private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

    public SecCheckAuthenticationFailureHandler(LoginRecordService loginRecordService,
                                                SecurityProperties securityProperties, AuditLoginService auditLoginService) {
        this.loginRecordService = loginRecordService;
        this.securityProperties = securityProperties;
        this.auditLoginService = auditLoginService;

        this.secCheckTypeParameter = securityProperties.getLogin().getSecCheckTypeParameter();
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String secCheckType = request.getParameter(this.secCheckTypeParameter);
        String message = exception.getMessage();

        HttpSession session = request.getSession();
        User loginUser = this.loginRecordService.getLocalLoginUser();
        session.setAttribute(SecurityAttributes.SECURITY_LOGIN_USERNAME, secCheckType);

        if (loginUser != null) {
            session.setAttribute(SecurityAttributes.SECURITY_LOGIN_USER, loginUser);
        }

        LOGGER.debug("Secondary Check Login Failed(SEC), Secondary Check Type={}, exMsg={}", secCheckType, message);

        if (loginUser == null) {
            loginUser = new User();
            Object attribute = session.getAttribute(SecCheckVO.SEC_CHECK_KEY);
            if (attribute instanceof SecCheckVO) {
                SecCheckVO secCheckVO = (SecCheckVO) attribute;
                loginUser.setPhone(secCheckVO.getPhone());
                loginUser.setEmail(secCheckVO.getEmail());
            }
        }
        Object[] parameters = null;
        if (exception instanceof CustomAuthenticationException) {
            CustomAuthenticationException ex = (CustomAuthenticationException) exception;
            parameters = ex.getParameters();
        }

        // 捕获异常，异步记录登录失败日志
        this.auditLoginService.addLogFailureRecord(request, loginUser,
                MessageAccessor.getMessage(exception.getMessage(), parameters, LoginUtil.getLanguageLocale()).desc());
        session.setAttribute(SecurityAttributes.SECURITY_LAST_EXCEPTION, MessageAccessor.getMessage(exception.getMessage(), parameters, LoginUtil.getLanguageLocale()).desc());

        // 重定向
        this.redirectStrategy.sendRedirect(request, response, RequestUtil.getBaseURL(request) +
                this.securityProperties.getLogin().getPassSecondaryCheckPage() + "?"
                + SecCheckVO.PARAMETER_SEC_CHECK_TYPE + "=" + secCheckType);
    }
}
