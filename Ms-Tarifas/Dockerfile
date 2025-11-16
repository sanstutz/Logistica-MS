FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

ENV JAVA_TOOL_OPTIONS="-Xms512m -Xmx800m"

# Copiamos pom.xml y descargamos dependencias
COPY pom.xml .
RUN apk add --no-cache maven
RUN mvn dependency:go-offline -B

# Montamos el código fuente en el contenedor
COPY src ./src

# Puerto expuesto
EXPOSE 8085

# Ejecutar Spring Boot en modo desarrollo
CMD ["mvn", "spring-boot:run"]