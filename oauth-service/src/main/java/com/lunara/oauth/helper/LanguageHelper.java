package com.lunara.oauth.helper;

import com.lunara.oauth.security.constant.SecurityAttributes;
import io.choerodon.core.oauth.CustomUserDetails;
import io.choerodon.core.oauth.DetailsHelper;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.LocaleUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.Locale;

/**
 * <p>
 * 获取用户语言工具类
 * </p>
 *
 * @author qingsheng.chen 2018/9/12 星期三 15:40
 */
@Getter
@Setter
public class LanguageHelper {
    private static volatile String defaultLanguage = "zh_CN";


    private LanguageHelper() {
    }

    /**
     * 根据当前登陆用户获取语言信息
     *
     * @return String
     */
    public static String language() {
        CustomUserDetails details = DetailsHelper.getUserDetails();
        String language = null;
        if (details != null) {
            language = details.getLanguage();
        } else {
            RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                language = (String) attributes.getAttribute(SecurityAttributes.FIELD_LANG, RequestAttributes.SCOPE_SESSION);
            }
        }
        if (StringUtils.isBlank(language)) {
            return defaultLanguage;
        }
        return language;
    }

    public static Locale locale() {
        return LocaleUtils.toLocale(LanguageHelper.language());
    }
}
