FROM maven:3.9.16-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY Authentication/pom.xml Authentication/pom.xml
COPY Graph/pom.xml Graph/pom.xml
COPY Core/pom.xml Core/pom.xml
COPY Moderation/pom.xml Moderation/pom.xml
COPY Graph/src Graph/src
RUN mvn -pl Graph -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/Graph/target/quarkus-app/lib/ /app/lib/
COPY --from=build /workspace/Graph/target/quarkus-app/*.jar /app/
COPY --from=build /workspace/Graph/target/quarkus-app/app/ /app/app/
COPY --from=build /workspace/Graph/target/quarkus-app/quarkus/ /app/quarkus/
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/quarkus-run.jar"]
