# 🛒 Product REST API — Zest India IT Pvt Ltd

A production-ready RESTful API built with **Spring Boot 3**, **JWT Authentication + Refresh Token Rotation**, **PostgreSQL**, and **Docker**.

---

## 📁 Complete Project Structure

```
productapi/
├── src/
│   ├── main/java/com/zestindia/productapi/
│   │   ├── ProductapiApplication.java
│   │   ├── config/
│   │   │   ├── AsyncConfig.java           ← Async thread pool
│   │   │   ├── CorsConfig.java            ← CORS configuration
│   │   │   ├── DataInitializer.java       ← Seeds default users on startup
│   │   │   ├── SecurityConfig.java        ← JWT + Role-based auth
│   │   │   └── SwaggerConfig.java         ← OpenAPI/Swagger docs
│   │   ├── controller/
│   │   │   ├── AuthController.java        ← Register/Login/Refresh/Logout
│   │   │   ├── ItemController.java        ← Item CRUD
│   │   │   └── ProductController.java     ← Product CRUD
│   │   ├── dto/
│   │   │   ├── request/  (LoginRequest, RegisterRequest, ProductRequest, ItemRequest, RefreshTokenRequest)
│   │   │   └── response/ (ApiResponse, AuthResponse, ProductResponse, ItemResponse)
│   │   ├── entity/       (Product, Item, User, RefreshToken)
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java  ← @RestControllerAdvice
│   │   │   ├── ResourceNotFoundException.java
│   │   │   └── TokenRefreshException.java
│   │   ├── repository/   (ProductRepository, ItemRepository, UserRepository, RefreshTokenRepository)
│   │   ├── security/     (JwtUtils, JwtAuthFilter, UserDetailsServiceImpl)
│   │   └── service/      (AuthService, ProductService, ItemService, RefreshTokenService)
│   ├── main/resources/application.properties
│   └── test/
│       ├── java/.../
│       │   ├── ProductapiApplicationTests.java
│       │   ├── controller/  (AuthControllerTest, ProductControllerTest, ItemControllerTest)
│       │   ├── security/    (JwtUtilsTest)
│       │   └── service/     (AuthServiceTest, ProductServiceTest, ItemServiceTest, RefreshTokenServiceTest)
│       └── resources/application-test.properties  ← H2 in-memory DB
├── Dockerfile
├── docker-compose.yml
└── README.md
```

---

## ⚙️ Tech Stack

| Technology          | Purpose                         |
|---------------------|---------------------------------|
| Java 17             | Core language                   |
| Spring Boot 3.2     | Application framework           |
| Spring Data JPA     | ORM / database access           |
| Spring Security     | Auth & authorization            |
| PostgreSQL          | Production database             |
| H2                  | In-memory DB for testing        |
| JWT (jjwt 0.11.5)   | Stateless authentication        |
| Refresh Tokens      | Token rotation strategy         |
| Springdoc OpenAPI   | Swagger UI documentation        |
| Docker              | Containerization                |
| JUnit 5 + Mockito   | Unit & integration testing      |
| JaCoCo              | Test coverage reporting         |

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker Desktop

### Option A: Run with Docker Compose (Recommended)

```bash
docker-compose up --build
```

- **App:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui.html

### Option B: Run Locally

```bash
# 1. Start PostgreSQL only
docker-compose up postgres -d

# 2. Run Spring Boot
./mvnw spring-boot:run
# Windows: mvnw.cmd spring-boot:run
```

---

## 🔑 Default Credentials (Auto-seeded on startup)

| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | `admin`  | `admin123`|
| User  | `user`   | `user123` |

---

## 🔐 Authentication Flow

### Step 1 — Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

Response:
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJ...",
    "refreshToken": "uuid-string",
    "tokenType": "Bearer"
  }
}
```

### Step 2 — Use Token
```http
GET /api/v1/products
Authorization: Bearer eyJ...
```

### Step 3 — Refresh Token
```http
POST /api/v1/auth/refresh
Content-Type: application/json

{ "refreshToken": "uuid-string" }
```

---

## 📦 API Endpoints

### Auth  `/api/v1/auth`
| Method | Endpoint   | Description          | Auth |
|--------|------------|----------------------|------|
| POST   | /register  | Register new user    | No   |
| POST   | /login     | Login, get tokens    | No   |
| POST   | /refresh   | Refresh access token | No   |
| POST   | /logout    | Invalidate token     | Yes  |

### Products  `/api/v1/products`
| Method | Endpoint  | Description              | Role     |
|--------|-----------|--------------------------|----------|
| GET    | /         | List all (paginated)     | Any      |
| GET    | /{id}     | Get by ID                | Any      |
| POST   | /         | Create product           | Any      |
| PUT    | /{id}     | Update product           | Any      |
| DELETE | /{id}     | Delete product           | ADMIN    |

### Items  `/api/v1/products/{id}/items`
| Method | Endpoint       | Description   | Auth |
|--------|----------------|---------------|------|
| GET    | /              | Get all items | Yes  |
| POST   | /              | Add item      | Yes  |
| PUT    | /{itemId}      | Update item   | Yes  |
| DELETE | /{itemId}      | Delete item   | Yes  |

---

## 🧪 Running Tests

```bash
# Run all tests (H2 in-memory - no PostgreSQL needed)
./mvnw test

# Run tests + generate coverage report
./mvnw test jacoco:report

# Coverage report is at:
# target/site/jacoco/index.html
```

**Test Classes:**
- `AuthServiceTest` — Unit tests with Mockito
- `ProductServiceTest` — Unit tests with Mockito
- `ItemServiceTest` — Unit tests with Mockito
- `RefreshTokenServiceTest` — Unit tests with Mockito
- `JwtUtilsTest` — Unit tests for JWT
- `AuthControllerTest` — Integration tests with MockMvc + H2
- `ProductControllerTest` — Integration tests with MockMvc + H2
- `ItemControllerTest` — Integration tests with MockMvc + H2

---

## 🗄️ Database Schema

```sql
CREATE TABLE product (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    product_name  VARCHAR(255) NOT NULL,
    created_by    VARCHAR(100) NOT NULL,
    created_on    TIMESTAMP NOT NULL,
    modified_by   VARCHAR(100),
    modified_on   TIMESTAMP
    -- Indexes: idx_product_name, idx_product_created_by
);

CREATE TABLE item (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    quantity   INT NOT NULL,
    FOREIGN KEY (product_id) REFERENCES product(id)
    -- Index: idx_item_product_id
);
```

---

## 🏗️ Architecture

```
HTTP Request
     │
     ▼
┌─────────────────────────────┐
│    JwtAuthFilter             │  Validates Bearer token
│    (OncePerRequestFilter)    │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│    Controller Layer          │  REST endpoints, @Valid, @PreAuthorize
│  ProductController           │
│  ItemController              │
│  AuthController              │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│    Service Layer             │  Business logic, @Transactional, @Async
│  ProductService              │
│  ItemService                 │
│  AuthService                 │
│  RefreshTokenService         │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│    Repository Layer          │  Spring Data JPA
│  (4 repositories)            │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│    PostgreSQL Database       │
└─────────────────────────────┘
```

**Key Design Decisions:**
- Stateless JWT — no server-side sessions
- Refresh Token Rotation — old token deleted on each refresh
- Role-Based Authorization — `ROLE_ADMIN` for DELETE
- Generic `ApiResponse<T>` — consistent JSON envelope
- `GlobalExceptionHandler` — centralized error responses
- DB Indexing on `product_name`, `created_by`, `product_id`
- `@Async` with custom ThreadPoolTaskExecutor
- CORS configured globally via `CorsFilter` bean

---

## 🐳 Docker Commands

```bash
# Build and run everything
docker-compose up --build

# Run in background
docker-compose up -d

# Start DB only
docker-compose up postgres -d

# View logs
docker-compose logs -f app

# Stop everything
docker-compose down

# Stop and wipe DB volumes
docker-compose down -v
```
