package com.lunara.boot.imported.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Swagger Api
 *
 * @author shuangfei.zhu@hand-china.com 2018/11/26 9:50
 */
@Configuration
public class ImportClientApiConfig {

    public static final String TEMPLATE_CLIENT = "Template(Client)";
    public static final String LOCAL_TEMPLATE = "Local template(Client)";
    public static final String IMPORT_DATA = "Import Data(Client)";
    public static final String IMPORT_MANAGER = "Import Manager(Client)";

    @Bean
    public OpenAPI importClientOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("通用导入 API")
                        .version("1.0"));
    }

    @Bean
    public GroupedOpenApi templateClientApi() {
        return GroupedOpenApi.builder()
                .group(TEMPLATE_CLIENT)
                .addOpenApiCustomiser(openApi -> openApi.info(new Info().title("通用导入模板(客户端)")))
                .build();
    }

    @Bean
    public GroupedOpenApi localTemplateApi() {
        return GroupedOpenApi.builder()
                .group(LOCAL_TEMPLATE)
                .addOpenApiCustomiser(openApi -> openApi.info(new Info().title("本地模板")))
                .build();
    }

    @Bean
    public GroupedOpenApi importDataApi() {
        return GroupedOpenApi.builder()
                .group(IMPORT_DATA)
                .addOpenApiCustomiser(openApi -> openApi.info(new Info().title("通用导入")))
                .build();
    }

    @Bean
    public GroupedOpenApi importManagerApi() {
        return GroupedOpenApi.builder()
                .group(IMPORT_MANAGER)
                .addOpenApiCustomiser(openApi -> openApi.info(new Info().title("导入管理")))
                .build();
    }
}