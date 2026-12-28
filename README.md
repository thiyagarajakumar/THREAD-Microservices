# THREAD – Microservices Social Media Application

A Threads-style social media platform built with **Java 21**, **Spring Boot**, **Spring Cloud (Eureka + API Gateway)**, **gRPC**, **Apache Kafka**, **MySQL 8.4**, **React + Vite**, and **Docker**.

---

## Architecture Overview

| Service | REST Port | gRPC Port | Database Schema | Responsibility |
| :--- | :---: | :---: | :--- | :--- |
| `eureka-server` | `8761` | – | – | Service Discovery |
| `api-gateway` | `8080` | – | – | Single Entry Point, Load Balancing & CORS |
| `auth-service` | `8081` | `9081` | `thread_auth` | Registration, Login, JWT & Refresh Tokens |
| `user-service` | `8082` | `9082` | `thread_user` | User Profiles & Profile Search |
| `post-service` | `8083` | `9083` | `thread_post` | Post CRUD, Cloudinary Images & Kafka Events |
| `follow-service` | `8084` | `9084` | `thread_follow` | Follow/Unfollow, Followers & Suggestions |
| `interaction-service` | `8085` | client | `thread_interaction` | Likes, Comments, Replies & Direct Messages |
| `feed-service` | `8086` | client | – | Following, For-You & Recent Feeds (via gRPC) |
| `notification-service` | `8087` | `9087` | `thread_notification` | Notifications & Kafka `post-events-clean` Consumer |
| `search-service` | `8088` | `9088` | `thread_search` | Full-Text Post Search & Kafka Consumer |
| `frontend` | `3000` (Nginx `80`) | – | – | React + Vite UI |

---

## Communication Rules

* **Frontend → Backend:** REST over HTTP via API Gateway (`http://localhost:8080`).
* **Service → Service (Sync):** Plaintext gRPC inside the isolated Docker network (`thread-network`):
  * `interaction-service` → `post-service:9083` (`CheckPostExists`, `GetPostById`)
  * `feed-service` → `follow-service:9084` (`GetFollowingUsers`, `GetFriendsOfFriends`)
  * `feed-service` → `post-service:9083` (`GetPostsByAuthorIds`, `GetRecentPosts`)
* **Service → Service (Async):** Apache Kafka (`kafka:9092`), topic `post-events-clean` (`post-service` producer → `notification-service` & `search-service` consumers).

---

## Quick Start (Docker)

1. Copy `.env.example` to `.env` and fill in your credentials.
2. Start all 13 containers:
   ```bash
   docker compose up --build -d
   ```
3. Open:
   * **Frontend:** http://localhost:3000
   * **API Gateway:** http://localhost:8080
   * **Eureka Dashboard:** http://localhost:8761

See [DOCKER_SETUP.md](./DOCKER_SETUP.md), [API_TESTING.md](./API_TESTING.md), and [TEAM_HANDOVER.md](./TEAM_HANDOVER.md) for detailed instructions.
