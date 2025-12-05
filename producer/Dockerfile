FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/*shaded.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
