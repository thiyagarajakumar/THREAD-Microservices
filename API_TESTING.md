# THREAD – Verified End-to-End API Testing

All requests below were tested against the live Docker stack through API Gateway (`http://localhost:8080`).

---

## 1. Register & Login (CORS + JWT)

```bash
# Register
curl -i -X POST http://localhost:8080/api/auth/register \
  -H "Origin: http://localhost:3000" \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","email":"alice@example.com","password":"Password123!"}'

# Login (returns accessToken, refreshToken, userId, username, email)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Origin: http://localhost:3000" \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","password":"Password123!"}'

# Current User
curl http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

## 2. User Profile

```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"username":"alice","displayName":"Alice","bio":"Hello THREAD"}'

curl "http://localhost:8080/api/users/search?q=alice"
```

## 3. Posts, Likes & Comments (REST + gRPC `post-service:9083`)

```bash
# Create Post (also publishes POST_CREATED to Kafka topic post-events-clean)
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{"authorId":1,"content":"Hello THREAD"}'

# Get All Posts
curl "http://localhost:8080/api/posts?page=0&size=10"

# Like Post (validates post via gRPC CheckPostExists)
curl -X POST http://localhost:8080/api/interactions/likes \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"postId":1}'

# Comment on Post (validates post via gRPC CheckPostExists)
curl -X POST http://localhost:8080/api/interactions/comments \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"postId":1,"content":"Nice thread!"}'
```

## 4. Follow & Feed (JWT + gRPC `follow-service:9084` & `post-service:9083`)

```bash
# Follow User 2 (authenticated via JWT userId)
curl -X POST http://localhost:8080/api/follows/2 \
  -H "Authorization: Bearer <ACCESS_TOKEN>"

# Following Feed (gRPC to follow-service + post-service)
curl "http://localhost:8080/api/feeds/following?userId=1&page=0&size=10"

# Unfollow User 2
curl -X DELETE http://localhost:8080/api/follows/2 \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

## 5. Notifications & Search (MySQL + Kafka)

```bash
# Create & Fetch Notifications
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{"recipientId":2,"senderId":1,"type":"LIKE","message":"User 1 liked your post"}'
curl "http://localhost:8080/api/notifications?recipientId=2"

# Search Posts (JWT protected, full-text indexed from Kafka)
curl "http://localhost:8080/api/search?q=THREAD" \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```
