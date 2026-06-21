FROM maven:3.9.16-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY Authentication/pom.xml Authentication/pom.xml
COPY Graph/pom.xml Graph/pom.xml
COPY Core/pom.xml Core/pom.xml
COPY Moderation/pom.xml Moderation/pom.xml
COPY Authentication/src Authentication/src
RUN mvn -pl Authentication -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/Authentication/target/quarkus-app/lib/ /app/lib/
COPY --from=build /workspace/Authentication/target/quarkus-app/*.jar /app/
COPY --from=build /workspace/Authentication/target/quarkus-app/app/ /app/app/
COPY --from=build /workspace/Authentication/target/quarkus-app/quarkus/ /app/quarkus/
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/quarkus-run.jar"]
