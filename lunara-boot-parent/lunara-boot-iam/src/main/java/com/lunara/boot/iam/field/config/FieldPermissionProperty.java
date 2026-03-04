package com.lunara.boot.iam.field.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author qingsheng.chen@hand-china.com
 */
@Getter
@ConfigurationProperties(prefix = "hzero.field-permission")
public class FieldPermissionProperty {
    /**
     * 是否启用
     */
    private boolean enable = false;

    /**
     * 缓存数据过期时间，单位秒，建议设置与 access_token 过期时间保持一致，默认1天
     */
    private long expire = 86400;

    public FieldPermissionProperty setEnable(boolean enable) {
        this.enable = enable;
        return this;
    }

    public FieldPermissionProperty setExpire(long expire) {
        this.expire = expire;
        return this;
    }
}
