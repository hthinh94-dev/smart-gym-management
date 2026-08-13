FROM eclipse-temurin:21-jdk AS build

WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -DskipTests dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system smartgym \
    && useradd --system --gid smartgym --home-dir /app smartgym

COPY --from=build --chown=smartgym:smartgym /workspace/target/*.jar app.jar

USER smartgym
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
