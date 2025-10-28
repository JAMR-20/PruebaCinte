FROM openjdk:17-jdk-slim

WORKDIR /app

# Copiar el JAR de la aplicación
COPY target/quarkus-app/lib/ /app/lib/
COPY target/quarkus-app/*.jar /app/
COPY target/quarkus-app/app/ /app/app/
COPY target/quarkus-app/quarkus/ /app/quarkus/

EXPOSE 8080

ENV JAVA_OPTS="-Dquarkus.http.host=0.0.0.0 -Dquarkus.http.port=8080"
ENV JAVA_APP_JAR="/app/quarkus-run.jar"

CMD ["java", "-jar", "/app/quarkus-run.jar"]