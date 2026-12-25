FROM eclipse-temurin:21-jdk AS runtime
WORKDIR /app
COPY . /src
RUN apt-get update && apt-get install -y maven && cd /src && mvn -B -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=runtime /src/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
