package com.lunara.boot.admin.transport;

import com.lunara.common.HZeroService;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author XCXCXCXCX
 * @date 2020/6/11 11:15 上午
 */
@Data
@ConfigurationProperties(prefix = AdminClientProperties.PREFIX)
public class AdminClientProperties {

    public static final String PREFIX = "hzero.admin.client";

    private String[] serverList;

    private long retryInternal = 3000;

    private int connectTimeout = 5000;

    private int readTimeout = 8000;

    private Discovery discovery = new Discovery();

    @Data
    public static class Discovery {
        private boolean enabled = true;
        private String serviceId = HZeroService.Admin.NAME;

        public String getServiceId() {
            return HZeroService.getRealName(serviceId);
        }

    }

}
