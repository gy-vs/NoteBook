# 构建阶段
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

# 复制 Maven 配置（使用阿里云镜像加速）
COPY settings.xml /root/.m2/settings.xml

COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# 运行阶段
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# 创建数据目录
RUN mkdir -p /app/data

# 复制构建产物
COPY --from=builder /build/target/*.jar app.jar

# 暴露端口
EXPOSE 9999

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
