# 🚀 Guia de Início Rápido

## ⚙️ Configuração Inicial

Verifique se o arquivo `src/main/resources/application.yml` existe e contém:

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

## ⚠️ Problema: "No compiler is provided"

Você está usando **JRE** ao invés de **JDK**. 

### Solução Rápida: Use sua IDE

#### IntelliJ IDEA:
1. Abra o projeto `gateway` no IntelliJ
2. Clique com botão direito em `GatewayApplication.java`
3. Clique em **Run 'GatewayApplication'**

#### Eclipse:
1. Abra o projeto `gateway` no Eclipse
2. Clique com botão direito em `GatewayApplication.java`
3. Clique em **Run As → Java Application**

---

## ✅ Como Testar

### 1. Iniciar Backend (porta 8081)
```bash
cd help-pet-back-g8
./mvnw spring-boot:run
```

### 2. Iniciar Gateway (porta 8080)
No IntelliJ/Eclipse, rode `GatewayApplication.java`

Você verá:
```
Starting GatewayApplication...
Tomcat started on port 8080
Started GatewayApplication in X seconds
```

### 3. Testar no Postman

#### Criar Usuário (Público)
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

**Copie o token da resposta!**

#### Listar Usuários (Protegido)
```
GET http://localhost:8080/api/v1/users

Headers:
Authorization: Bearer SEU_TOKEN_AQUI
```

---

## 📁 Estrutura Final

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

**Total: 6 arquivos Java + 1 configuração** - Clean & Simple! ✨

---

## 🎯 O que o Gateway faz

1. **Recebe requisição** do cliente (porta 8080)
2. **Valida JWT** (se necessário)
3. **Roteia** para backend (porta 8081) usando RestClient
4. **Retorna** resposta ao cliente

**Endpoints Públicos:**
- POST /api/v1/users (criar usuário)
- POST /api/v1/users/login (login)

**Endpoints Protegidos:**
- Todos os outros (precisam de token JWT)

---

## 🐛 Troubleshooting

### Erro: "Could not resolve placeholder 'jwt.secret'"
**Causa:** Arquivo `application.yml` vazio ou inexistente
**Solução:** Verifique se o arquivo contém as configurações JWT (veja seção "Configuração Inicial")

### Gateway não inicia
- Verifique se porta 8080 está livre
- Verifique se JDK 25 está instalado
- Verifique se `application.yml` está configurado

### 401 Unauthorized
- Verifique se o token está correto
- Verifique se o header é: `Authorization: Bearer TOKEN`

### Connection refused
- Verifique se o backend está rodando na porta 8081



