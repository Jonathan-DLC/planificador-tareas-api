# Imagen para publicar la API en Render.
# Etapa 1: compila el proyecto con el Maven wrapper y genera el .jar
FROM eclipse-temurin:25-jdk AS compilacion
WORKDIR /app

# Primero solo el pom, para que Docker reutilice las dependencias descargadas si el código cambia
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline

COPY src src
RUN ./mvnw -q -B package -DskipTests

# Etapa 2: solo el entorno de ejecución y el .jar, sin Maven ni el código fuente
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=compilacion /app/target/escampa-api-*.jar app.jar

# El plan gratis de Render tiene 512 MB: la JVM usa como máximo el 75 %
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
