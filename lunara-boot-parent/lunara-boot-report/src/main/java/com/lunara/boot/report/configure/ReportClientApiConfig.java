package com.lunara.boot.report.configure;

import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Swagger api
 *
 * @author shuangfei.zhu@hand-china.com 2020/06/23 10:18
 */
@Configuration
public class ReportClientApiConfig {

    public static final String REPORT_EXECUTE = "Report Execute(Client)";

    @Bean
    public GroupedOpenApi reportExecuteApi() {
        return GroupedOpenApi.builder()
                .group(REPORT_EXECUTE)
                .addOpenApiCustomiser(openApi -> openApi.info(new Info().title("报表执行(客户端)")))
                .build();
    }
}