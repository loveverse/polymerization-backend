package com.lunara.core.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;

/**
 * 核心通用配置
 *
 * @author bojiangzhou 2019/08/23
 */
@Getter
@Setter
@RefreshScope
@ConfigurationProperties(prefix = CoreProperties.PREFIX)
public class CoreProperties {

    public static final String PREFIX = "lunara.core";

    /**
     * jwt key
     */
    private String oauthJwtKey = "lunara";

    private Resource resource = new Resource();

    /**
     * Actuator配置信息
     */
    private Actuator actuator = new Actuator();

    private Regex regex = new Regex();

    @Getter
    @Setter
    public static class Resource {

        private String pattern = "/v1/*";

        private String skipPath = "/v2/choerodon/api-docs";
        /**
         * 认证头名称
         */
        private String authHeaderName = "Authorization";
    }

    /**
     * Actuator配置信息
     *
     * @author bo.he02@hand-chian.com 2020/07/31 14:00:00
     */
    @Setter
    @Getter
    public static class Actuator {
        /**
         * 权限信息配置
         */
        private Permission permission = new Permission();

        /**
         * 权限信息扫描配置信息
         *
         * @author bo.he02@hand-chian.com 2020/07/31 14:00:00
         */
        @Setter
        @Getter
        public static class Permission {
            /**
             * 是否开启权限码重复检测，默认开启
             * 配置全路径： hzero.actuator.permission.duplicatedCodeCheck
             * true     开启      如果发现权限码重复，会抛出异常，应用不能启动成功
             * false    不开启     如果发现权限码重复，会忽略重复的权限数据，并打印错误日志
             */
            private Boolean duplicatedCodeCheck = true;

        }
    }

    /**
     * 正则表达式
     */
    @Setter
    @Getter
    public static class Regex {

        /**
         * 手机正则表达式
         */
        private String phone = "^\\d{11}$";

    }
}
