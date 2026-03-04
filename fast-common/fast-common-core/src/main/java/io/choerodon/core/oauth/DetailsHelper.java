package io.choerodon.core.oauth;

import com.lunara.core.base.BaseConstants;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.TimeZone;

/**
 * 根据请求解析出userDetail和clientDetail对象
 *
 * @author wuguokai
 */
public class DetailsHelper {

    private DetailsHelper() {
    }

    private static final CustomUserDetails ANONYMOUS;

    static {
        ANONYMOUS = new CustomUserDetails(BaseConstants.ANONYMOUS_USER_NAME, "unknown", Collections.emptyList());
        ANONYMOUS.setUserId(BaseConstants.ANONYMOUS_USER_ID);
        ANONYMOUS.setOrganizationId(BaseConstants.DEFAULT_TENANT_ID);
        ANONYMOUS.setTenantId(BaseConstants.DEFAULT_TENANT_ID);
        ANONYMOUS.setTenantIds(Collections.singletonList(BaseConstants.DEFAULT_TENANT_ID));
        ANONYMOUS.setLanguage(BaseConstants.DEFAULT_LOCALE_STR);
        // 匿名用户默认取服务器时区
        ANONYMOUS.setTimeZone(TimeZone.getDefault().getID());
    }

    /**
     * 返回匿名用户
     */
    public static CustomUserDetails getAnonymousDetails() {
        return ANONYMOUS;
    }

    /**
     * 获取访问用户的 CustomUserDetails 对象
     * <p>
     * 取值优先级：
     * 1. UsernamePasswordAuthenticationToken（setCustomUserDetails 内部注入场景）
     * → principal 直接是 CustomUserDetails
     * 2. CustomJwtAuthenticationToken（JWT 网关入口场景）
     * → CustomJwtAuthenticationConverter 已解析并存入 principal，直接取，零重复解析
     *
     * @return CustomUserDetails，未登录或客户端令牌时返回 null
     */
    public static CustomUserDetails getUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        // 场景1：内部注入（setCustomUserDetails）
        if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails;
        }

        // 场景2：JWT 认证，CustomJwtAuthenticationToken 的 principal 已持有完整业务对象
        if (authentication instanceof CustomJwtAuthenticationToken customAuth
                && customAuth.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails;
        }
        return null;
    }

    /**
     * 获取访问的 CustomClientDetails 对象（客户端凭证模式）
     * <p>
     * 取值优先级：
     * 1. principal 直接是 CustomClientDetails（内部注入场景）
     * 2. CustomJwtAuthenticationToken（JWT 客户端令牌场景）
     *
     * @return CustomClientDetails，非客户端令牌时返回 null
     */
    public static CustomClientDetails getClientDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        // 场景1：Principal 直接是 CustomClientDetails
        if (authentication.getPrincipal() instanceof CustomClientDetails clientDetails) {
            return clientDetails;
        }


        // 场景2：JWT 客户端令牌
        if (authentication instanceof CustomJwtAuthenticationToken customAuth
                && customAuth.getPrincipal() instanceof CustomClientDetails clientDetails) {
            return clientDetails;
        }

        return null;
    }

    /**
     * 将 CustomUserDetails 注入当前 SecurityContext
     * 用于内部服务调用、批处理、定时任务等无 JWT 场景
     */
    public static void setCustomUserDetails(CustomUserDetails customUserDetails) {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        if (securityContext == null) {
            return;
        }
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(customUserDetails, customUserDetails.getPassword());
        securityContext.setAuthentication(usernamePasswordAuthenticationToken);
    }

    public static void setCustomUserDetails(Long userId, String language) {
        CustomUserDetails customUserDetails = new CustomUserDetails("default", "default");
        customUserDetails.setUserId(userId);
        customUserDetails.setLanguage(language);
        setCustomUserDetails(customUserDetails);
    }
}
