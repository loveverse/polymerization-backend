package com.lunara.oauth.security.sso;

import com.lunara.oauth.security.event.LogoutEvent;
import com.lunara.sso.core.common.SsoClientLogoutHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.core.annotation.Order;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author bojiangzhou 2020/08/26
 */
@Order(0)
public class SsoClientLogoutListener implements ApplicationListener<LogoutEvent> {

    @Autowired(required = false)
    private final List<SsoClientLogoutHandler> clientLogoutHandlerList = new ArrayList<>();

    @Override
    public void onApplicationEvent(@Nonnull LogoutEvent event) {
        for (SsoClientLogoutHandler handler : clientLogoutHandlerList) {
            handler.onLogoutSuccess(event.getServletRequest(), event.getServletResponse(), event.getAuthentication());
        }
    }
}
