FROM openjdk:21-jdk-slim
VOLUME /tmp
COPY target/cloud-storage-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]