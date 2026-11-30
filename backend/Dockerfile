FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /proyecto
COPY gradlew build.gradle settings.gradle ./
COPY gradle/ gradle/
COPY src/ src/
RUN chmod +x gradlew && ./gradlew --no-daemon bootJar

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /proyecto/build/libs/*.jar app.jar
EXPOSE 8080
CMD ["sh", "-ec", "export DB_PASSWORD=\"$(cat /claves/DB_PASSWORD)\" JWT_SECRET_BASE64=\"$(cat /claves/JWT_SECRET_BASE64)\"; exec java -jar app.jar"]
