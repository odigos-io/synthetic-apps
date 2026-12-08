FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q clean package -DskipTests -Dmaven.test.skip=true -Dmaven.javadoc.skip=true

FROM eclipse-temurin:17.0.15_6-jre
WORKDIR /app
COPY --from=builder /app/target/interrogation-blocks-1.0.0.jar app.jar
EXPOSE 8080
# dontinline keeps every application method a real frame, so the call graph
# interrogation records matches the source.
CMD ["java", "-XX:CompileCommand=quiet", "-XX:CompileCommand=dontinline,com.tidewater.shop.*::*", "-jar", "app.jar"]
