# Fáze 4 (nasazení): podle tohoto souboru Railway sestaví a spustí aplikaci.
# 1. fáze: sestavení JARu (testy pouštějte lokálně před pushem: ./gradlew test).
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null
COPY src src
RUN ./gradlew --no-daemon bootJar

# 2. fáze: jen JRE a JAR (menší obraz).
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar
# Railway pošle port v proměnné PORT (application.properties: server.port=${PORT:8080}).
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
