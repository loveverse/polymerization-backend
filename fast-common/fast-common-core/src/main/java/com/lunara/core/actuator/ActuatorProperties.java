package com.lunara.core.actuator;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;

/**
 * 核心通用配置
 *
 * @author bojiangzhou 2019/08/23
 */
@Setter
@Getter
@RefreshScope
@ConfigurationProperties(prefix = ActuatorProperties.PREFIX)
public class ActuatorProperties {

    public static final String PREFIX = "lunara.actuator";

    /**
     * 是否暴露线程池状态，设置为 true 将通过 {@link com.lunara.core.actuator.contributor.ExecutorInfoContributor} 展示线程池状态
     */
    private boolean showExecutorInfo = false;

}
