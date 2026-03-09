# Help Pet Gateway

API Gateway for Help Pet microservices architecture with JWT authentication.

## 🚀 Tech Stack

- Java 25
- Spring Boot 4.0.3
- Spring Cloud Gateway MVC
- Spring Security
- JWT (jjwt 0.12.5)
- RestClient (HTTP Proxy)

## ⚙️ Configuration

### Prerequisites
- Java 25+ (JDK, not JRE)
- Maven 3.6+ or IDE (IntelliJ/Eclipse)
- Backend service running on port 8081

### Installation

1. Open project in IntelliJ IDEA or Eclipse

2. **Configure environment variables**:
   ```bash
   cp .env.example .env
   # Edit .env with your configuration
   ```

3. Run `GatewayApplication.java`

Gateway will start on **http://localhost:8080**

> ⚠️ **Security Note**: Make sure to configure proper environment variables before running in production.

## Architecture

```
Client → Gateway (8080) → Backend (8081)
           ↓
        JWT Validation
        RestClient Proxy
        Route /api/v1/** → Backend
```

## How It Works

### RouteConfig
Uses `RestClient` to proxy all requests to the backend:
- Copies `Authorization` and `Content-Type` headers
- Forwards GET, POST, PUT, DELETE requests
- Returns backend response to client

### JwtAuthFilter
- Extracts JWT from `Authorization: Bearer TOKEN`
- Validates token signature and expiration
- Authenticates user in Spring Security context

### SecurityConfig
- Public endpoints: POST /api/v1/users, /api/v1/users/login
- Protected: All other /api/v1/** endpoints
- Stateless sessions (JWT only)

##  Endpoints

### Public (No JWT required)
- `POST /api/v1/users` - Create user
- `POST /api/v1/users/login` - Login
- `POST /api/v1/users/generate-token` - Generate token (testing)

### Protected (JWT required)
- `GET /api/v1/users` - List users
- `GET /api/v1/users/{id}` - Get user
- `PUT /api/v1/users/{id}` - Update user
- `DELETE /api/v1/users/{id}` - Delete user
- `POST /api/v1/pets` - Create pet
- `GET /api/v1/pets` - List pets
- `GET /api/v1/pets/{id}` - Get pet
- `PUT /api/v1/pets/{id}` - Update pet
- `DELETE /api/v1/pets/{id}` - Delete pet

##  Testing

### 1. Create User
```bash
POST http://localhost:8080/api/v1/users
Content-Type: application/json

{
  "name": "Fiama Brenda",
  "email": "fiama@email.com",
  "cpf": "56796479810",
  "password": "senha123"
}
```

### 2. Login
```bash
POST http://localhost:8080/api/v1/users/login
Content-Type: application/json

{
  "email": "fiama@email.com",
  "password": "senha123"
}
```

Response:
```json
{
  "token": "eyJhbGc...",
  "email": "fiama@email.com",
  "name": "Fiama Brenda"
}
```

### 3. Use Token
```bash
GET http://localhost:8080/api/v1/users
Authorization: Bearer eyJhbGc...
```

## Project Structure

```
gateway/
├── config/
│   ├── SecurityConfig.java    # Security & JWT configuration
│   └── RouteConfig.java       # Gateway routes (RestClient proxy)
├── security/
│   ├── JwtAuthFilter.java     # JWT authentication filter
│   └── JwtProvider.java       # JWT validation
└── GatewayApplication.java    # Main application
```

## Configuration (application.yml)

```yaml
server:
  port: 8080

jwt:
  secret: 5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437
  expiration: 86400000

services:
  backend:
    url: http://localhost:8081
```

## License

MIT License - Help Pet Team © 2026

