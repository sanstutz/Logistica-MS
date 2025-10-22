# logistics-system-microservices

## Ejecucion de microservicios

- Asegúrate de tener Docker y Docker Compose instalados en tu máquina.
- Navega al directorio raíz del proyecto donde se encuentra el archivo `docker-compose.yml`.
- Ejecuta el siguiente comando para iniciar todos los microservicios definidos en el archivo `docker-compose.yml`:
```bash
    mvn clean package -DskipTests
    docker-compose build
```

## para detener los microservicios
- Para detener los microservicios, ejecuta el siguiente comando en el mismo directorio:
```bash
    docker-compose down
```