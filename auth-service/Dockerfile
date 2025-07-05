# 源镜像：docker.io/openjdk:8-jdk-slim
FROM swr.cn-north-4.myhuaweicloud.com/ddn-k8s/docker.io/openjdk:8-jdk-slim
WORKDIR /javaserver
RUN mkdir -p conf && mkdir -p target
# 复制构建结果（使用通配符匹配版本号）
COPY auth-service/target/auth-service-*.jar ./target/
COPY auth-service/target/conf/application*.yaml ./conf/
EXPOSE 30012

ENV TZ=Asia/Shanghai
# 启动命令（带JVM参数）
CMD sh -c "java -jar /javaserver/target/$(ls /javaserver/target | grep '.jar$' | head -n 1) --spring.config.additional-location=file:/javaserver/conf/"