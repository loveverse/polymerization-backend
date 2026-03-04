//package io.choerodon.swagger.swagger;
//
//import io.choerodon.swagger.annotation.CustomPageRequest;
//import io.swagger.v3.oas.annotations.Parameter;
//import io.swagger.v3.oas.models.Operation;
//import org.springdoc.core.SpringDocUtils;
//import org.springdoc.core.customizers.OperationCustomizer;
//import org.springframework.core.Ordered;
//import org.springframework.core.annotation.Order;
//import org.springframework.stereotype.Component;
//import org.springframework.web.method.HandlerMethod;
//
//import java.util.Arrays;
//import java.util.List;
//import java.util.stream.Collectors;
//
///**
// * 自定义分页参数增强器 - 适配SpringDoc3.0
// * 解析@CustomPageRequest注解，将原生@Parameter参数动态添加到Swagger文档
// * JDK17+SpringDoc3.0 原生实现，无冗余依赖
// */
//@Component
//// 低优先级执行，确保原生参数解析完成后再添加自定义分页参数，避免被覆盖
//@Order(Ordered.LOWEST_PRECEDENCE + 1000)
//public class OperationCustomPageRequestReader implements OperationCustomizer {
//
//  // 初始化SpringDoc类型映射，确保分页参数的基础类型解析正确（JDK17兼容）
//  static {
//    SpringDocUtils.getConfig()
//            .addPrimitiveTypeMapping(Integer.class, "integer")
//            .addPrimitiveTypeMapping(Long.class, "long")
//            .addPrimitiveTypeMapping(Boolean.class, "boolean");
//  }
//
//  /**
//   * 核心方法：自定义Operation，动态添加分页参数
//   * @param operation SpringDoc已构建完成的OpenAPI3.0操作模型
//   * @param handlerMethod Spring原生方法元数据，用于获取注解
//   * @return 增强后的Operation模型
//   */
//  @Override
//  public Operation customize(Operation operation, HandlerMethod handlerMethod) {
//    // 1. 从方法上获取@CustomPageRequest注解，无注解则直接返回原模型
//    CustomPageRequest customPageRequest = handlerMethod.getMethodAnnotation(CustomPageRequest.class);
//    if (customPageRequest == null) {
//      return operation;
//    }
//
//    // 2. 解析注解中的原生@Parameter数组（包含默认/自定义的分页参数）
//    Parameter[] annotationParams = customPageRequest.parameters().value();
//    if (annotationParams.length == 0) {
//      return operation;
//    }
//
//    // 3. 将SpringDoc原生@Parameter注解转换为OpenAPI3.0的Parameter模型（复用SpringDoc原生解析能力）
//    List<io.swagger.v3.oas.models.parameters.Parameter> openApiParams = Arrays.stream(annotationParams)
//            .map(this::convertToOpenApiParameter)
//            .collect(Collectors.toList());
//
//    // 4. 将分页参数添加到Operation模型中（无则初始化，有则追加）
//    if (operation.getParameters() == null) {
//      operation.setParameters(openApiParams);
//    } else {
//      operation.getParameters().addAll(openApiParams);
//    }
//
//    // 5. 返回增强后的模型
//    return operation;
//  }
//
//  /**
//   * 复用SpringDoc原生逻辑，将@Parameter注解转换为OpenAPI3.0标准Parameter模型
//   * 支持@Parameter的所有原生属性：in（参数位置）、required（必传）、example（示例）、schema（类型）等
//   * @param annotation SpringDoc原生@Parameter注解
//   * @return OpenAPI3.0标准Parameter模型
//   */
//  private io.swagger.v3.oas.models.parameters.Parameter convertToOpenApiParameter(Parameter annotation) {
//    // 1. 根据@Parameter的in属性，创建对应位置的参数模型（默认query，分页参数主流位置）
//    io.swagger.v3.oas.models.parameters.Parameter param = switch (annotation.in()) {
//      case PATH -> new io.swagger.v3.oas.models.parameters.PathParameter();
//      case HEADER -> new io.swagger.v3.oas.models.parameters.HeaderParameter();
//      case COOKIE -> new io.swagger.v3.oas.models.parameters.CookieParameter();
//      default -> new io.swagger.v3.oas.models.parameters.QueryParameter();
//    };
//
//    // 2. 赋值核心属性（复用@Parameter注解的所有配置）
//    param.name(annotation.name())
//            .description(annotation.description())
//            .required(annotation.required())
//            .example(annotation.example());
//
//    // 3. 处理参数schema（类型），SpringDoc原生注解已指定，直接复用
//    if (annotation.schema() != null && !annotation.schema().implementation().equals(Void.class)) {
//      param.schema(new io.swagger.v3.oas.models.media.Schema<>()
//              .implementation(annotation.schema().implementation()));
//    }
//
//    // 4. 处理参数允许的取值（枚举），复用@Parameter的allowableValues
//    if (annotation.allowableValues() != null && !annotation.allowableValues().isEmpty()) {
//      ((ParameterBase) param).allowableValues(annotation.allowableValues());
//    }
//
//    return param;
//  }
//}