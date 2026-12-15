# ---------- Etapa 1: compilar el proyecto con Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# -B = modo batch (logs completos y legibles en Render). Sin -q, para ver cualquier error.
RUN mvn -B -DskipTests package

# ---------- Etapa 2: imagen liviana solo con Java para ejecutar ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Plan gratuito de Render: 512 MB y poca CPU.
# Java usa como máximo el 70 % de la memoria del contenedor y un recolector de basura liviano.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xss512k"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
