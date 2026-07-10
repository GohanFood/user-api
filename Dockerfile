FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests -q

FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S userapi && adduser -S userapi -G userapi

WORKDIR /app

COPY --from=builder /build/target/user-api-*.jar app.jar

RUN chown -R userapi:userapi /app

USER userapi

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
