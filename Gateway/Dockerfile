# ===============================
#  Etapa 1: Construcción del JAR
# ===============================
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# Copiar los archivos de Maven y descargar dependencias
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar el código fuente completo
COPY src ./src

# Construir el JAR (sin ejecutar tests para agilizar)
RUN mvn clean package -DskipTests

# ===============================
#  Etapa 2: Imagen final
# ===============================
FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

# Copiar el JAR desde la etapa de build
COPY --from=build /app/target/*.jar app.jar

# Exponer el puerto del Gateway
EXPOSE 8080

# Comando de ejecución
ENTRYPOINT ["java", "-jar", "app.jar"]