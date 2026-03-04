package com.lunara.boot.oauth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;

/**
 * @author bojiangzhou 2019/08/07
 */
@Setter
@Getter
@RefreshScope
@ConfigurationProperties(prefix = BootOauthProperties.PREFIX)
public class BootOauthProperties {

    public static final String PREFIX = "hzero";

    private Captcha captcha = new Captcha();

    private User user = new User();

    @Setter
    @Getter
    public static class Captcha {
        /**
         * enable image captcha first
         */
        private boolean alwaysEnable = false;

    }


    @Setter
    @Getter
    public static class User {
        /**
         * 是否启用 Root 用户功能，启用 Root 用户功能后，超级用户可以切换到任意租户下
         */
        private boolean enableRoot = false;

    }


}
