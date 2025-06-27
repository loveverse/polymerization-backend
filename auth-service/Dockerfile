# 源镜像：docker.io/openjdk:8-jdk-slim
FROM swr.cn-north-4.myhuaweicloud.com/ddn-k8s/docker.io/openjdk:8-jdk-slim-linuxarm64
WORKDIR /javaserver
RUN mkdir -p config && mkdir -p jar
# 复制构建结果（使用通配符匹配版本号）
COPY --from=builder /javaserver/auth-service/target/auth-service-*.jar jar/
COPY auth-service/src/main/resources/application-*.yaml ./config/
EXPOSE 30200
# 启动命令（带JVM参数）
CMD sh -c "java -jar /javaserver/jar/$(ls /javaserver/jar | grep '.jar$' | head -n 1) --spring.config.additional-location=file:/javaserver/config/"