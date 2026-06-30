# Inventory Management API

Spring Boot REST API for product inventory with stock-in, stock-out, current stock, and stock movement history.

## Stack

- Java 25
- Gradle
- Spring Boot 4.1.0
- Spring Data JPA
- Spring Data Redis Cache
- Swagger/OpenAPI
- Oracle Database 19c
- Oracle JDBC `ojdbc17`

## Database Configuration

The default Oracle connection is configured in `src/main/resources/application.yml`:

```yml
spring:
  datasource:
    url: jdbc:oracle:thin:@//localhost:1521/librarypdb
    username: lms
    password: lms
```

Override when needed:

```powershell
$env:DB_URL="jdbc:oracle:thin:@//localhost:1521/librarypdb"
$env:DB_USERNAME="lms"
$env:DB_PASSWORD="lms"
```

## Redis Cache Configuration

Redis is used only for API response caching. Oracle remains the persistent database.

Default Redis settings:

```yml
spring:
  data:
    redis:
      host: localhost
      port: 6379
  cache:
    type: redis
    redis:
      time-to-live: 10m
```

Override when needed:

```powershell
$env:REDIS_HOST="localhost"
$env:REDIS_PORT="6379"
$env:CACHE_TTL="10m"
```

Start Redis with Docker:

```powershell
docker compose -f docker-compose.redis.yml up -d
```

Cached endpoints:

- `GET /api/products`
- `GET /api/products/{id}`
- `GET /api/products/{id}/stock`
- `GET /api/products/{id}/stock-movements`

Cache is cleared after product creation, stock-in, and stock-out operations.

## Run

```powershell
gradle bootRun
```

The API runs on `http://localhost:8080`.

## Swagger UI

Open Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/api-docs
```

## Endpoints

| Method | URL | Description |
| --- | --- | --- |
| `POST` | `/api/products` | Create product |
| `GET` | `/api/products` | View all products |
| `GET` | `/api/products/{id}` | View single product |
| `GET` | `/api/products/{id}/stock` | View current stock |
| `POST` | `/api/products/{id}/stock-in` | Add quantity |
| `POST` | `/api/products/{id}/stock-out` | Remove quantity |
| `GET` | `/api/products/{id}/stock-movements` | View stock change history |

## Example Requests

Create a product:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"sku":"PEN-001","name":"Ball Pen","description":"Blue ink pen"}'
```

Stock in:

```bash
curl -X POST http://localhost:8080/api/products/1/stock-in \
  -H "Content-Type: application/json" \
  -d '{"quantity":100,"remarks":"Opening purchase"}'
```

Stock out:

```bash
curl -X POST http://localhost:8080/api/products/1/stock-out \
  -H "Content-Type: application/json" \
  -d '{"quantity":5,"remarks":"Sold to customer"}'
```

Current stock:

```bash
curl http://localhost:8080/api/products/1/stock
```

History:

```bash
curl http://localhost:8080/api/products/1/stock-movements
```

## Validation and Consistency

- Product SKU and name are required.
- Stock movement quantity is required and must be greater than zero.
- Stock out cannot make product stock negative.
- Stock updates are transactional.
- Product rows are locked during stock changes to keep stock consistent under concurrent requests.
- Every successful stock-in or stock-out operation creates a `stock_movements` history row.
