FROM eclipse-temurin:21-jdk

WORKDIR /devpulse-API-monitoring

COPY target/devpulse-0.0.1-SNAPSHOT.jar devpulse.jar

EXPOSE 8081

ENTRYPOINT ["java","-jar","devpulse.jar"]