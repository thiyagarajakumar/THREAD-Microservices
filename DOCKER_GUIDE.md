# THREAD Project – Docker Guide

This guide explains how to build, run, tag, push, pull, and share Docker images for every microservice in the **THREAD** project.

---

## 1. Prerequisites

1. **Docker Desktop** installed and running.
2. Copy `.env.example` to `.env` in the project root and fill in real values:
   ```bash
   cp .env.example .env
   ```
   > **Never commit `.env` to Git.** Dockerfiles never contain real secrets.

---

## 2. Run the Complete Stack with Docker Compose

```bash
# Build all 11 images and start MySQL, Kafka, Eureka, Gateway, 8 microservices, and Frontend
docker compose up --build -d

# Check container status & health
docker compose ps

# View logs for a specific service
docker compose logs -f api-gateway
```

* **Frontend UI:** http://localhost:3000
* **API Gateway:** http://localhost:8080
* **Eureka Dashboard:** http://localhost:8761

To stop everything:
```bash
docker compose down
```

---

## 3. Building Individual Service Images

Run from the root `thread-prototype` folder:

| Service | Image Name | Build Command |
| :--- | :--- | :--- |
| Eureka Server | `thread-eureka:1.0` | `docker build -t thread-eureka:1.0 ./eureka-server` |
| API Gateway | `thread-gateway:1.0` | `docker build -t thread-gateway:1.0 ./api-gateway` |
| Auth Service | `thread-auth:1.0` | `docker build -t thread-auth:1.0 ./auth-service` |
| User Service | `thread-user:1.0` | `docker build -t thread-user:1.0 ./user-service` |
| Post Service | `thread-post:1.0` | `docker build -t thread-post:1.0 ./post-service` |
| Follow Service | `thread-follow:1.0` | `docker build -t thread-follow:1.0 ./follow-service` |
| Interaction Service | `thread-interaction:1.0` | `docker build -t thread-interaction:1.0 ./interaction-service` |
| Feed Service | `thread-feed:1.0` | `docker build -t thread-feed:1.0 ./feed-service` |
| Notification Service | `thread-notification:1.0` | `docker build -t thread-notification:1.0 ./notification-service` |
| Search Service | `thread-search:1.0` | `docker build -t thread-search:1.0 ./search-service` |
| React Frontend | `thread-frontend:1.0` | `docker build --build-arg VITE_API_BASE_URL=http://localhost:8080 -t thread-frontend:1.0 ./frontend` |

---

## 4. Running an Individual Image Locally

Example for `post-service` (connected to the `thread-network` Docker network):

```bash
docker run -d --name thread-post --network thread-prototype_thread-network \
  -p 8083:8083 -p 9083:9083 \
  -e DB_HOST=mysql -e DB_PORT=3306 -e DB_USERNAME=root -e DB_PASSWORD=your_db_password \
  -e CLOUDINARY_CLOUD_NAME=your_cloud -e CLOUDINARY_API_KEY=your_key -e CLOUDINARY_API_SECRET=your_secret \
  -e KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
  -e EUREKA_SERVER_URL=http://eureka-server:8761/eureka/ \
  thread-post:1.0
```

---

## 5. Sharing Images via Docker Hub

Replace `<dockerhub-username>` with your Docker Hub username:

```bash
# 1. Login to Docker Hub
docker login

# 2. Tag images
docker tag thread-eureka:1.0 <dockerhub-username>/thread-eureka:1.0
docker tag thread-gateway:1.0 <dockerhub-username>/thread-gateway:1.0
docker tag thread-auth:1.0 <dockerhub-username>/thread-auth:1.0
docker tag thread-user:1.0 <dockerhub-username>/thread-user:1.0
docker tag thread-post:1.0 <dockerhub-username>/thread-post:1.0
docker tag thread-follow:1.0 <dockerhub-username>/thread-follow:1.0
docker tag thread-interaction:1.0 <dockerhub-username>/thread-interaction:1.0
docker tag thread-feed:1.0 <dockerhub-username>/thread-feed:1.0
docker tag thread-notification:1.0 <dockerhub-username>/thread-notification:1.0
docker tag thread-search:1.0 <dockerhub-username>/thread-search:1.0
docker tag thread-frontend:1.0 <dockerhub-username>/thread-frontend:1.0

# 3. Push images
docker push <dockerhub-username>/thread-post:1.0
# (repeat for each service)
```

### Pulling & Running on Another Developer's Laptop

```bash
docker pull <dockerhub-username>/thread-post:1.0
docker run -d --env-file .env -p 8083:8083 -p 9083:9083 <dockerhub-username>/thread-post:1.0
```

---

## 6. Offline Image Sharing (`docker save` & `docker load`)

If you want to share images via USB/Google Drive without Docker Hub:

```bash
# Export one image (or all images into one tar archive)
docker save -o thread-post-1.0.tar thread-post:1.0

# Export all 11 images together
docker save -o thread-all-1.0.tar \
  thread-eureka:1.0 thread-gateway:1.0 thread-auth:1.0 thread-user:1.0 \
  thread-post:1.0 thread-follow:1.0 thread-interaction:1.0 thread-feed:1.0 \
  thread-notification:1.0 thread-search:1.0 thread-frontend:1.0

# On another developer's laptop, load the images:
docker load -i thread-all-1.0.tar
```
