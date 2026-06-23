Microservicio Aeropuerto

Sistema de microservicios para la gestión de un aeropuerto, desarrollado con Spring Boot y orquestado con Docker Compose.

## Requisitos

- [Docker](https://www.docker.com/) y Docker Compose instalados
- Puerto 3306, 8081–8084, 8086, 8089, 8090 disponibles

## Levantar el proyecto

```bash
docker-compose up --build
```

> La primera vez puede tardar varios minutos mientras se compilan todas las imágenes.

Para detener:

```bash
docker-compose down
```

---

## Microservicios

| Servicio       | Contenedor              | Puerto |
|----------------|-------------------------|--------|
| Gateway        | aeropuerto-gateway      | 8090   |
| Tienda         | aeropuerto-tienda       | 8081   |
| Personal       | aeropuerto-personal     | 8082   |
| Envío          | aeropuerto-envio        | 8083   |
| Aviones        | aeropuerto-aviones      | 8084   |
| Pasajes        | aeropuerto-pasajes      | 8086   |
| Torre Control  | aeropuerto-torrecontrol | 8089   |
| MySQL          | aeropuerto-mysql        | 3306   |

---

## Swagger / Documentación API

### Gateway (acceso unificado a todos los servicios)

```
http://localhost:8090/swagger-ui/index.html
```

Desde el Swagger del gateway podés cambiar entre microservicios usando el selector desplegable.

### Swagger por microservicio (acceso directo)

| Servicio      | URL                                        |
|---------------|--------------------------------------------|
| Tienda        | http://localhost:8081/docs                 |
| Personal      | http://localhost:8082/swagger-ui/index.html|
| Envío         | http://localhost:8083/docs                 |
| Aviones       | http://localhost:8084/swagger-ui.html      |
| Pasajes       | http://localhost:8086/swagger-ui.html      |
| Torre Control | http://localhost:8089/swagger-ui.html      |

---

## Rutas principales (vía Gateway)

Todas las peticiones pueden hacerse a través del gateway en el puerto `8090`:

| Servicio      | Ruta base                    |
|---------------|------------------------------|
| Tienda        | `http://localhost:8090/api/v0/tiendas/**`    |
| Personal      | `http://localhost:8090/api/v0/personales/**` |
| Envío         | `http://localhost:8090/api/v0/envios/**`     |
| Aviones       | `http://localhost:8090/api/v0/aviones/**`    |
| Pasajes       | `http://localhost:8090/api/v0/pasajes/**`    |
| Torre Control | `http://localhost:8090/api/v0/torrecontrol/**` |

---

## Base de datos

MySQL se inicializa automáticamente con las migraciones de Flyway al levantar cada servicio.

- **Host:** `localhost:3306`
- **Base de datos:** `aeropuerto`
- **Usuario:** `root`
- **Contraseña:** `root`
