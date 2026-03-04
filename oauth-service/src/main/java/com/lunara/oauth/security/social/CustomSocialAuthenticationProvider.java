package com.lunara.oauth.security.social;

import com.lunara.core.user.UserType;
import com.lunara.oauth.domain.entity.User;
import com.lunara.oauth.security.service.LoginRecordService;
import com.lunara.oauth.security.service.UserAccountService;
import com.lunara.oauth.security.util.RequestUtil;
import com.lunara.starter.social.core.exception.SocialErrorCode;
import com.lunara.starter.social.core.provider.SocialUserProviderRepository;
import com.lunara.starter.social.core.security.SocialAuthenticationProvider;
import com.lunara.starter.social.core.security.SocialUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.social.security.SocialAuthenticationToken;

/**
 *
 * @author bojiangzhou 2019/09/01
 */
public class CustomSocialAuthenticationProvider extends SocialAuthenticationProvider {

    @Autowired
    private UserAccountService userAccountService;
    @Autowired
    private LoginRecordService loginRecordService;

    public CustomSocialAuthenticationProvider(SocialUserProviderRepository userProviderRepository,
                                              SocialUserDetailsService userDetailsService) {
        super(userProviderRepository, userDetailsService);
    }

    @Override
    protected UserDetails retrieveUser(String username, SocialAuthenticationToken authentication) throws AuthenticationException {
        String userType = RequestUtil.getParameterValueFromRequestOrSavedRequest(UserType.PARAM_NAME, UserType.DEFAULT_USER_TYPE);
        User user = userAccountService.findLoginUser(username, UserType.ofDefault(userType));
        if (user == null) {
            throw new UsernameNotFoundException(SocialErrorCode.USER_NOT_FOUND);
        }
        // 校验用户账户有效性
        userAccountService.checkLoginUser(user);

        // 缓存登录用户信息
        loginRecordService.saveLocalLoginUser(user);

        return getUserDetailsService().loadUserByUsername(username);
    }
}
