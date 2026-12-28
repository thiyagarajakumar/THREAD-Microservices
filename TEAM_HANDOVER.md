# THREAD – Beginner-Friendly Team Handover Guide

This guide helps any teammate run the **entire THREAD social media application** on their own laptop using pre-built Docker images—**without needing Java, Maven, Node.js, or the full source code**.

---

## 1. What You Need From the Team Lead

Create a folder on your laptop (for example, `thread-run/`) and place these **4 items** inside it:

```text
thread-run/
├── thread-images-1.0.tar       (828.86 MB – exported Docker images)
├── docker-compose.yml          (runs all 13 containers)
├── .env.example                (template for passwords & keys)
└── mysql-init/
    └── init-databases.sql      (creates the 8 MySQL databases automatically)
```

> **Prerequisite:** Install **Docker Desktop** (Windows/Mac) or **Docker Engine + Compose** (Linux), and make sure Docker Desktop is **running** before you start.

---

## 2. Step-by-Step Setup on Your Laptop

### Step 1: Open a Terminal in `thread-run/`
* **Windows:** Open PowerShell and run `cd path\to\thread-run`
* **Mac/Linux:** Open Terminal and run `cd path/to/thread-run`

### Step 2: Load the Docker Images
Run this command once to import all 11 application images into your local Docker:

```bash
docker load -i thread-images-1.0.tar
```

Verify the images loaded:
```bash
docker images | findstr thread-     # Windows PowerShell
docker images | grep thread-        # Mac / Linux
```
You should see all 11 `thread-*:1.0` images (`thread-eureka`, `thread-gateway`, `thread-auth`, `thread-user`, `thread-post`, `thread-follow`, `thread-interaction`, `thread-feed`, `thread-notification`, `thread-search`, `thread-frontend`).

### Step 3: Create Your `.env` File
Copy `.env.example` to `.env`:
* **Windows PowerShell:** `copy .env.example .env`
* **Mac/Linux:** `cp .env.example .env`

Open `.env` in any text editor and fill in:
1. `MYSQL_ROOT_PASSWORD` and `DB_PASSWORD` (use the same strong password for both, e.g. a password you choose).
2. `JWT_SECRET` — a Base64-encoded 256-bit key. You can generate one in PowerShell:
   ```powershell
   [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))
   ```
   Or on Mac/Linux:
   ```bash
   openssl rand -base64 32
   ```
3. `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` — ask your team lead or use your own free Cloudinary account (only needed for uploading post images).

> **Never commit `.env` to Git or share it publicly.**

### Step 4: Start the Complete Application
```bash
docker compose up -d --no-build
```
*(The `--no-build` flag tells Docker to use the images you just loaded instead of looking for source code.)*

### Step 5: Wait ~45 Seconds & Verify Everything Is Running
```bash
docker compose ps
```
Check these URLs in your browser:
* **THREAD Web App (Frontend):** http://localhost:3000
* **Eureka Service Registry:** http://localhost:8761 (all 9 Spring services should appear as `UP`)
* **API Gateway Health:** http://localhost:8080/actuator/health

---

## 3. Stopping & Restarting

* **Stop containers (keeps your MySQL data):** `docker compose stop` or `docker compose down`
* **Start again later:** `docker compose up -d --no-build`
* **View logs if something looks wrong:** `docker compose logs -f <service-name>` (e.g., `docker compose logs -f auth-service`)

---

## 4. Common Troubleshooting

* **Port `3307`, `8080`, `8761`, or `3000` already in use:** Stop whatever local program is using that port, or change the left-hand host port in `docker-compose.yml` (MySQL is already mapped to `3307:3306` so it won't clash with a local MySQL on `3306`).
* **Services show `STARTING` in Eureka:** Wait 30–60 seconds on the first boot while MySQL initializes all 8 schemas and Kafka starts.
* **Docker says `daemon is not running`:** Open **Docker Desktop** and wait until the bottom-left indicator says **Engine running**.
