# 🚀 Quick Start Guide

## ⚙️ Initial Setup

Verify that the `src/main/resources/application.yml` file exists and contains:

```yaml
spring:
  application:
    name: help-pet-gateway

server:
  port: 8080

jwt:
  secret: 5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437
  expiration: 86400000

services:
  backend:
    url: http://localhost:8081
```

---

## ⚠️ Problem: "No compiler is provided"

You are using **JRE** instead of **JDK**. Quick Solution: Use your IDE

IntelliJ IDEA:
1. Open the `gateway` project in IntelliJ
2. Right-click on `GatewayApplication.java`
3. Click on **Run 'GatewayApplication'**

Eclipse:

1. Open the `gateway` project in Eclipse
2. Right-click on `GatewayApplication.java`
3. Click on **Run As → Java Application**

---

## How to Test

### 1. Start Backend (port 8081)
```bash
cd help-pet-back-g8
./mvnw spring-boot:run
```

### 2. Iniciar Gateway (porta 8080)
In IntelliJ/Eclipse, run `GatewayApplication.java`

You will see:
```
Starting GatewayApplication...
Tomcat started on port 8080
Started GatewayApplication in X seconds
```

### 3. Test in Postman

#### Create User (Public)
```
POST http://localhost:8080/api/v1/users

Body (JSON):
{
  "name": "João Silva",
  "email": "joao@test.com",
  "cpf": "12345678900",
  "password": "senha123"
}
```

#### Login
```
POST http://localhost:8080/api/v1/users/login

Body (JSON):
{
  "email": "joao@test.com",
  "password": "senha123"
}
```

**Copy the token From the response!**

#### List Users (Protected)
```
GET http://localhost:8080/api/v1/users

Headers:
Authorization: Bearer SEU_TOKEN_AQUI
```

---

## Final Structure
```
gateway/
├── pom.xml
├── src/main/resources/application.yml  ← IMPORTANTE!
├── GatewayApplication.java
├── config/
│   ├── SecurityConfig.java
│   └── RouteConfig.java
└── security/
    ├── JwtAuthFilter.java
    └── JwtProvider.java
```

**Total: 6 Java files + 1 configuration file** - Clean & Simple!

---

##  What the Gateway does

1. **Receives request** from the client (port 8080)
2. **Validates JWT** (if necessary)
3. **Routes** to the backend (port 8081) using RestClient
4. **Returns** a response to the client

**Public Endpoints:**
- POST /api/v1/users (create user)
- POST /api/v1/users/login (login)

**Protected Endpoints:**
- All others (require JWT token)

---

##  Troubleshooting

### Error: "Could not resolve placeholder 'jwt.secret'"
**Cause:** Empty or missing `application.yml` file
**Solution:** Verify that the file contains the JWT settings (see section "Initial Configuration"

### Gateway does not start
- Check if port 8080 is free
- Check if JDK 25 is installed
- Check if `application.yml` is configured

### 401 Unauthorized
- Check if the token is correct
- Check if the header is: `Authorization: Bearer TOKEN`

### Connection refused
- Check if the backend is running on port 8081



