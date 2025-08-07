# Використовуємо офіційний образ Java з JDK 21 (або той, що використовуєш)
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY build/libs/server-0.0.0.jar server-0.0.0.jar

# Виставляємо порт (опціонально, тільки для довідки)
EXPOSE 8081

ENV SPRING_PROFILES_ACTIVE=docker
ENTRYPOINT ["java", "-jar", "server-0.0.0.jar"]
