# THREAD – Docker Setup & Operations

## 1. Environment Variables (`.env`)

Copy `.env.example` to `.env` in the root folder and set real values (never commit `.env`):

| Variable | Description | Example / Default |
| :--- | :--- | :--- |
| `MYSQL_ROOT_PASSWORD` | MySQL root password | *(required)* |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password for services | *(required)* |
| `JWT_SECRET` | Base64-encoded 256-bit HMAC secret | *(required)* |
| `JWT_EXPIRATION_MS` | Access token lifetime (ms) | `86400000` |
| `CLOUDINARY_CLOUD_NAME` | Cloudinary cloud name | *(required for image upload)* |
| `CLOUDINARY_API_KEY` | Cloudinary API key | *(required for image upload)* |
| `CLOUDINARY_API_SECRET` | Cloudinary API secret | *(required for image upload)* |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka broker inside Docker | `kafka:9092` |
| `EUREKA_SERVER_URL` | Eureka URL inside Docker | `http://eureka-server:8761/eureka/` |
| `VITE_API_BASE_URL` | Browser-facing Gateway URL | `http://localhost:8080` |

> **MySQL Port Note:** Host port `3307` maps to container port `3306` (`3307:3306`) to avoid conflicting with a local Windows MySQL service on `3306`. Microservices inside Docker still connect to `mysql:3306`.

---

## 2. Build & Run Commands

```bash
# Validate docker-compose.yml
docker compose config --quiet

# Build all 11 images and start all 13 containers
docker compose up --build -d

# Check container health and status
docker compose ps

# Follow logs for any service
docker compose logs -f api-gateway auth-service
```

---

## 3. Versioned Docker Images

| Image Tag | Service |
| :--- | :--- |
| `thread-eureka:1.0` | Eureka Server |
| `thread-gateway:1.0` | API Gateway |
| `thread-auth:1.0` | Auth Service |
| `thread-user:1.0` | User Service |
| `thread-post:1.0` | Post Service |
| `thread-follow:1.0` | Follow Service |
| `thread-interaction:1.0` | Interaction Service |
| `thread-feed:1.0` | Feed Service |
| `thread-notification:1.0` | Notification Service |
| `thread-search:1.0` | Search Service |
| `thread-frontend:1.0` | React + Nginx Frontend |
