# LinkedIn-Like Backend

A complete, beginner-friendly, production-quality mini LinkedIn backend built with **Spring Boot 3.x** and **Java 17**.

Users can register, log in, create posts, edit/delete their own posts, view a global feed, like/unlike posts (one like per user per post), and comment on any post.

---

## Tech Stack

- Java 17
- Spring Boot 3.3.x
- Spring Web
- Spring Data JPA
- MySQL 8 / MariaDB
- Maven
- Lombok
- Bean Validation

No Spring Security, no JWT, no OAuth — the frontend manages login state.

---

## Project Structure

```
src/main/java/com/linkedin/backend/
├── controller/          # Thin REST controllers
├── service/             # Service interfaces
│   └── impl/            # Service implementations
├── repository/          # Spring Data JPA repositories
├── entity/              # User, Post, PostLike, Comment
├── dto/
│   ├── request/         # Request DTOs (validated)
│   └── response/        # Response DTOs + ApiResponse<T>
├── config/              # Global CORS
├── exception/           # GlobalExceptionHandler
└── util/                # Message constants
```

---

## Prerequisites

- JDK 17+
- Maven 3.6+
- MySQL running on `localhost:3306`

## Database Setup

The application expects database `linkedin_db` and user `root` / password `root`.

```sql
CREATE DATABASE IF NOT EXISTS linkedin_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'root'@'localhost' IDENTIFIED BY 'root';
GRANT ALL PRIVILEGES ON *.* TO 'root'@'localhost' WITH GRANT OPTION;
FLUSH PRIVILEGES;
```

`spring.jpa.hibernate.ddl-auto=update` creates all tables automatically on startup.

## Run

```bash
mvn spring-boot:run
```

Server starts on `http://localhost:8080`.

---

## Common API Response Wrapper

Every endpoint returns:

```json
{
  "success": true,
  "message": "Operation Successful",
  "data": {}
}
```

Errors:

```json
{
  "success": false,
  "message": "Something went wrong"
}
```

---

## API Endpoints

### 1. USER APIs

**POST /api/users/register** — Register user

```json
{
  "name": "John Smith",
  "email": "john@example.com",
  "password": "secret123",
  "headline": "Software Engineer at TechCorp",
  "bio": "I build stuff.",
  "profileImage": "https://example.com/john.jpg"
}
```

**POST /api/users/login** — Login user

```json
{
  "email": "john@example.com",
  "password": "secret123"
}
```

Invalid credentials → `"Invalid Credentials"`.

**GET /api/users** — Return all users

**GET /api/users/{id}** — Return user profile

**PUT /api/users/{id}** — Update profile

```json
{
  "name": "John Smith",
  "email": "john@example.com",
  "password": "newsecret123",
  "headline": "Senior Software Engineer",
  "bio": "I build even more stuff.",
  "profileImage": "https://example.com/john-v2.jpg"
}
```

---

### 2. POST APIs

**POST /api/posts** — Create post

```json
{
  "userId": 1,
  "content": "Hello LinkedIn! This is my first post.",
  "imageUrl": "https://example.com/photo.png"
}
```

**GET /api/posts** — Return all posts, newest first. Each post includes:

```json
{
  "success": true,
  "message": "Operation Successful",
  "data": [
    {
      "postId": 2,
      "content": "Second post content",
      "imageUrl": "https://example.com/photo.png",
      "createdAt": "2026-08-05T00:00:00",
      "authorId": 1,
      "authorName": "John Smith",
      "authorHeadline": "Software Engineer at TechCorp",
      "authorProfileImage": "https://example.com/john.jpg",
      "totalLikes": 3,
      "totalComments": 1,
      "likedUsers": [
        {
          "id": 2,
          "name": "Jane Doe",
          "email": "jane@example.com",
          "headline": "Product Manager",
          "bio": null,
          "profileImage": null,
          "createdAt": "2026-08-05T00:00:00"
        }
      ],
      "comments": [
        {
          "commentId": 1,
          "content": "Great post!",
          "createdAt": "2026-08-05T01:00:00",
          "userId": 2,
          "userName": "Jane Doe",
          "userProfileImage": null
        }
      ]
    }
  ]
}
```

**GET /api/posts/user/{userId}** — Return all posts by a user

**PUT /api/posts/{postId}** — Update own post

```json
{
  "userId": 1,
  "content": "Updated post content",
  "imageUrl": "https://example.com/photo-v2.png"
}
```

**DELETE /api/posts/{postId}** — Delete own post

```json
{
  "userId": 1
}
```

---

### 3. LIKE APIs

**POST /api/posts/{postId}/like** — Like / Unlike (toggles, one like per user)

```json
{
  "userId": 2
}
```

Response:

```json
{
  "success": true,
  "message": "Operation Successful",
  "data": {
    "liked": true,
    "likes": 5
  }
}
```

**GET /api/posts/{postId}/likes** — Total likes

**GET /api/posts/{postId}/liked-users** — Users who liked the post

---

### 4. COMMENT APIs

**POST /api/posts/{postId}/comments** — Create comment

```json
{
  "userId": 2,
  "content": "Great post, thanks for sharing!"
}
```

**GET /api/posts/{postId}/comments** — All comments on a post

---

### 5. FEED API

**GET /api/feed** — Newest posts first (same shape as **GET /api/posts**)

---

## Validation

- Name, Email, Password, Content, Comment are required — violations return field-level messages:

```json
{
  "success": false,
  "message": "Validation Failed",
  "data": {
    "email": "Email is required",
    "name": "Name is required"
  }
}
```

## CORS

Global CORS is enabled for all frontends:

- Origins: `*`
- Methods: `GET, POST, PUT, DELETE, PATCH, OPTIONS`
- Headers: `*`
- Credentials: `false`

Works out of the box with any HTML/JS/React/Vue/Angular/Next.js frontend.

---

## License

MIT