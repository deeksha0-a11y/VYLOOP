FROM maven:3.10.3-eclipse-temurin-27

WORKDIR /app

COPY . .

RUN mvn clean package -DskipTests

EXPOSE 8094

CMD ["java", "-jar", "target/backend-0.0.1-SNAPSHOT.jar"]
