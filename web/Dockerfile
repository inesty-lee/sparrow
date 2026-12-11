# ---------- 构建阶段 ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# 先复制 POM 以复用依赖缓存
COPY pom.xml .
COPY common/pom.xml common/pom.xml
COPY modules/system/pom.xml modules/system/pom.xml
COPY modules/cms/pom.xml modules/cms/pom.xml
COPY modules/crm/pom.xml modules/crm/pom.xml
COPY modules/wms/pom.xml modules/wms/pom.xml
COPY modules/mes/pom.xml modules/mes/pom.xml
COPY web/pom.xml web/pom.xml

# 复制源码并打包（跳过测试，测试在 CI 中执行）
COPY common/src common/src
COPY modules modules
COPY web/src web/src
RUN mvn -B -DskipTests package

# ---------- 运行阶段 ----------
FROM eclipse-temurin:17-jre

# curl 供容器健康检查使用
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=build /build/web/target/web.jar app.jar

EXPOSE 20008
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms128m -Xmx256m -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
