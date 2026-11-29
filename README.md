# URL Shortener & Real-Time Analytics API

API REST de alto rendimiento para acortar enlaces con redirección en milisegundos mediante caché distribuida y registro asíncrono de métricas.

High-performance REST API for URL shortening featuring sub-millisecond redirects via distributed caching and asynchronous click analytics.

---

## Stack Tecnológico / Tech Stack
* **Lenguaje / Language:** Java 21 (Records, Pattern Matching)
* **Framework:** Spring Boot 3+ (Web, Data JPA, Data Redis, Async)
* **Base de Datos / Database:** PostgreSQL 16
* **Caché / Caching:** Redis 7 (Cache-Aside Pattern con TTL de 24h)
* **Infraestructura / Infrastructure:** Docker & Docker Compose
* **Herramientas / Build Tools:** Maven, Lombok

---

## Arquitectura / Architecture
1. **Codificación Base62:** Convierte los IDs secuenciales de PostgreSQL en códigos cortos únicos (`0-9`, `a-z`, `A-Z`) sin colisiones, soportando también alias personalizados (`customAlias`) y fechas de expiración (`expiresInDays`).
2. **Cache-Aside con Redis:** Al consultar un código corto, la API verifica primero en Redis para responder la redirección (`302 Found`) sin tocar la base de datos relacional.
3. **Analíticas Asíncronas (`@Async`):** El conteo de clics, `User-Agent` e IP se persisten en PostgreSQL en un hilo separado para no penalizar la latencia de redirección del usuario.

---

## Cómo ejecutarlo localmente / Quick Start

### 1. Levantar PostgreSQL y Redis con Docker
```bash
docker compose up -d