# Backend de ChibchaWeb: compila con Maven y corre el .jar de Spring Boot con Java 17
FROM maven:3.9-eclipse-temurin-17 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=compilacion /app/target/chibchaweb-backend-1.0.0.jar app.jar
# Carpeta donde VisitorRegistroDominio deja los XML enviados a los registradores (CLT-09)
RUN mkdir -p /app/registradores
EXPOSE 8080
ENTRYPOINT ["java", "-Dchibchaweb.registradores.dir=/app/registradores", "-jar", "app.jar"]
