FROM eclipse-temurin:21-jdk
LABEL authors="aleksandr31"

WORKDIR /app
COPY /target/db-practice-0.0.1-SNAPSHOT.jar /app/test_code.jar
ENTRYPOINT ["java", "-jar", "test_code.jar"]

# ENTRYPOINT ["top", "-b"]