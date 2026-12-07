# Imagem para implantação (Render, Railway, Fly.io etc.). Dois estágios: compila e depois roda só o .jar.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x mvnw && ./mvnw -q clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=prod
# A maioria das plataformas define PORT sozinha; o application.properties já lê essa variável.
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
