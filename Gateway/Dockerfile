# Etapa base: usar JDK 21
FROM eclipse-temurin:21-jdk-alpine

# Establecer el directorio de trabajo dentro del contenedor
WORKDIR /app

# Copiar el pom.xml y descargar dependencias
COPY pom.xml .
RUN apk add --no-cache maven
RUN mvn dependency:go-offline -B

# Copiar el código fuente
COPY src ./src

# Exponer el puerto del gateway
EXPOSE 8080

# Comando por defecto: ejecutar Spring Boot
CMD ["mvn", "spring-boot:run"]
