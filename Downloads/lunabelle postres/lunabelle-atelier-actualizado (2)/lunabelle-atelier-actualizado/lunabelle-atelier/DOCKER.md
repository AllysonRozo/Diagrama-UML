# Docker - Lunabelle Atelier

## Servicios incluidos

- **backend:** API Spring Boot con Java 21.
- **postgres:** PostgreSQL 16.
- **persistencia:** volumen Docker `postgres_data`.
- **red interna:** `lunabelle-network`.
- **inicio ordenado:** el backend espera a que PostgreSQL supere su healthcheck.

El proyecto entregado contiene el backend y un prototipo de interfaz en Figma, pero no una aplicación frontend implementada. Por eso, este Compose levanta únicamente backend y base de datos.

## Preparación local

1. Copia `.env.example` y llama a la copia `.env`.
2. Abre `.env` y cambia `POSTGRES_PASSWORD` por una contraseña local.
3. No compartas ni subas `.env`. Está excluido mediante `.gitignore` y `.dockerignore`.

## Construir e iniciar

Desde la carpeta raíz del proyecto:

```bash
docker compose up --build -d
```

Comprobar el estado:

```bash
docker compose ps
```

Consultar los registros:

```bash
docker compose logs -f backend
```

La API queda publicada en el puerto `8080` del equipo. Los datos de PostgreSQL se conservan en el volumen `postgres_data`.

Detener los servicios:

```bash
docker compose down
```

Detener y borrar también los datos persistidos:

```bash
docker compose down -v
```

**Advertencia:** `docker compose down -v` elimina los datos almacenados en el volumen de PostgreSQL.

## Notas técnicas

- El Dockerfile usa dos etapas: Maven/JDK 21 para compilar y JRE 21 Alpine para ejecutar.
- La aplicación se ejecuta con un usuario no privilegiado (`spring`).
- La imagen de PostgreSQL incluye un healthcheck con `pg_isready`.
- `depends_on` espera a que la base de datos esté saludable antes de iniciar el backend.
- La configuración de conexión se inyecta mediante variables de entorno de Spring Boot.
