package com.lunara.core.actuator;

import com.lunara.core.actuator.contributor.ExecutorInfoContributor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 *
 * @author bojiangzhou 2020/03/30
 */
@ComponentScan(value = {
        "com.lunara.core.actuator.strategy",
        "com.lunara.core.actuator.endpoint"
})
@EnableConfigurationProperties(ActuatorProperties.class)
@Configuration
public class ActuatorAutoConfiguration {

    @Bean
    @ConditionalOnProperty(name = "hzero.actuator.show-executor-info", havingValue = "true")
    public ExecutorInfoContributor executorInfoContributor() {
        return new ExecutorInfoContributor();
    }

}
