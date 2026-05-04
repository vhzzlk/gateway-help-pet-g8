# 📋 Guia de Validação de Endpoints - Help Pet Gateway

**Data**: 2026-05-04  
**Versão**: 1.0.0  
**Ambiente**: Development/Production  
**Gateway Port**: 8080  
**Backend Service Port**: 8081

---

## 📚 Índice

1. [Visão Geral da Arquitetura](#visão-geral-da-arquitetura)
2. [Endpoints Públicos](#endpoints-públicos)
3. [Endpoints Protegidos](#endpoints-protegidos)
4. [Fluxo de Autenticação](#fluxo-de-autenticação)
5. [Headers Esperados](#headers-esperados)
6. [Exemplos de Requisições](#exemplos-de-requisições)
7. [Códigos de Status HTTP](#códigos-de-status-http)
8. [Validações e Checklist](#validações-e-checklist)
9. [Troubleshooting](#troubleshooting)
10. [Logs e Monitoramento](#logs-e-monitoramento)

---

## 🏗️ Visão Geral da Arquitetura

### Fluxo de Requisição

```
┌─────────────┐
│   Cliente   │
└──────┬──────┘
       │ HTTP Request
       ↓
┌──────────────────────────────────────────┐
│   GATEWAY (Port 8080)                     │
│  ┌─────────────────────────────────────┐  │
│  │  1. JWT Auth Filter                 │  │
│  │     - Valida token Bearer           │  │
│  │     - Extrai usuário                │  │
│  │                                     │  │
│  │  2. Security Config                 │  │
│  │     - Autoriza endpoint             │  │
│  │     - Permite públicos/autentica    │  │
│  │                                     │  │
│  │  3. Route Config (RestClient)       │  │
│  │     - Proxy /api/v1/** routes       │  │
│  │     - Copia headers                 │  │
│  │     - Forwarda requisição           │  │
│  │                                     │  │
│  │  4. Global Exception Handler        │  │
│  │     - Trata erros                   │  │
│  │     - Retorna resposta padronizada  │  │
│  └─────────────────────────────────────┘  │
└──────┬───────────────────────────────────┘
       │ HTTP Request (Proxied)
       ↓
┌──────────────────────────────┐
│ BACKEND SERVICE (Port 8081)   │
│ - Business Logic              │
│ - Database Operations         │
│ - User Management             │
│ - Pet Management              │
└──────┬───────────────────────┘
       │ HTTP Response
       ↓
┌──────────────────────────────┐
│ GATEWAY Response to Client    │
└──────────────────────────────┘
```

### Componentes Principais

| Componente | Responsabilidade | Arquivo |
|-----------|------------------|---------|
| **JWT Auth Filter** | Validar token Bearer e extrair usuário | `JwtAuthenticationFilter.java` |
| **JWT Provider** | Manipular claims e validação JWT | `JwtProvider.java` |
| **Security Config** | Definir permissões por endpoint | `SecurityConfig.java` |
| **Route Config** | Proxy de requisições para backend | `RouteConfigWithLogging.java` |
| **Global Exception Handler** | Tratamento centralizado de erros | `GlobalExceptionHandler.java` |
| **Health Indicator** | Verificar saúde do banco de dados | `DatabaseHealthIndicator.java` |
| **Logging Util** | Logs estruturados e mascaramento de dados sensíveis | `LoggingUtil.java` |

---

## 🔓 Endpoints Públicos

Endpoints que **NÃO** requerem autenticação JWT.

### 1. Criar Usuário
```http
POST /api/v1/users
Content-Type: application/json

{
  "name": "João Silva",
  "email": "joao@example.com",
  "cpf": "12345678910",
  "password": "senhaSegura123!"
}
```

**Validações Esperadas:**
- ✅ Verificar se email já existe
- ✅ Validar formato de email
- ✅ Validar CPF (11 dígitos)
- ✅ Validar força da senha (mínimo 8 caracteres)
- ✅ Criptografar senha antes de salvar

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **201 Created** | Usuário criado com sucesso |
| **400 Bad Request** | Email já registrado / Dados inválidos |
| **500 Internal Server Error** | Erro no backend |

**Exemplo de Resposta (201):**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "name": "João Silva",
  "email": "joao@example.com",
  "cpf": "12345678910",
  "createdAt": "2026-05-04T10:30:00Z"
}
```

---

### 2. Login de Usuário
```http
POST /api/v1/users/login
Content-Type: application/json

{
  "email": "joao@example.com",
  "password": "senhaSegura123!"
}
```

**Validações Esperadas:**
- ✅ Verificar se usuário existe
- ✅ Validar senha (comparar com hash)
- ✅ Gerar token JWT válido
- ✅ Token deve expirar em 24 horas (86400000ms)

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **200 OK** | Login bem-sucedido com token |
| **401 Unauthorized** | Credenciais inválidas |
| **404 Not Found** | Usuário não encontrado |
| **500 Internal Server Error** | Erro no backend |

**Exemplo de Resposta (200):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2FvQGV4YW1wbGUuY29tIiwiaWF0IjoxNjMxNjI0MzM0LCJleHAiOjE2MzE3MTA3MzR9.signature",
  "email": "joao@example.com",
  "name": "João Silva"
}
```

---

### 3. Gerar Token (Testing)
```http
POST /api/v1/users/generate-token
Content-Type: application/json

{
  "email": "joao@example.com"
}
```

**Validações Esperadas:**
- ✅ Verificar se usuário existe
- ✅ Gerar token JWT válido
- ⚠️ **NOTA**: Esse endpoint é apenas para testes. Não usar em produção!

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **200 OK** | Token gerado |
| **404 Not Found** | Usuário não existe |
| **500 Internal Server Error** | Erro no backend |

---

## 🔒 Endpoints Protegidos

Endpoints que **REQUEREM** autenticação JWT.

### Estrutura do Header
```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

### 👥 Endpoints de Usuários

#### 1. Listar Todos os Usuários
```http
GET /api/v1/users
Authorization: Bearer {TOKEN}
```

**Validações Esperadas:**
- ✅ Token JWT válido e não expirado
- ✅ Usuário autenticado
- ✅ Retornar lista paginada (se implementado)

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **200 OK** | Lista de usuários |
| **401 Unauthorized** | Token inválido/expirado |
| **403 Forbidden** | Usuário não autorizado |
| **500 Internal Server Error** | Erro no backend |

**Exemplo de Resposta (200):**
```json
[
  {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "name": "João Silva",
    "email": "joao@example.com",
    "cpf": "12345678910"
  },
  {
    "id": "223e4567-e89b-12d3-a456-426614174001",
    "name": "Maria Santos",
    "email": "maria@example.com",
    "cpf": "98765432101"
  }
]
```

---

#### 2. Obter Usuário por ID
```http
GET /api/v1/users/{id}
Authorization: Bearer {TOKEN}
```

**Parâmetros:**
- `id`: UUID do usuário (obrigatório)

**Validações Esperadas:**
- ✅ Token JWT válido
- ✅ Verificar se usuário existe
- ✅ Verificar permissão (próprio usuário ou admin)

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **200 OK** | Dados do usuário |
| **401 Unauthorized** | Token inválido |
| **403 Forbidden** | Sem permissão |
| **404 Not Found** | Usuário não existe |
| **500 Internal Server Error** | Erro no backend |

---

#### 3. Atualizar Usuário
```http
PUT /api/v1/users/{id}
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "name": "João Silva Updated",
  "email": "joao.new@example.com",
  "cpf": "12345678910"
}
```

**Parâmetros:**
- `id`: UUID do usuário (obrigatório)

**Validações Esperadas:**
- ✅ Token JWT válido
- ✅ Verificar permissão (próprio usuário ou admin)
- ✅ Validar novo email (não duplicado)
- ✅ Validar CPF se fornecido

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **200 OK** | Usuário atualizado |
| **400 Bad Request** | Dados inválidos |
| **401 Unauthorized** | Token inválido |
| **403 Forbidden** | Sem permissão |
| **404 Not Found** | Usuário não existe |
| **409 Conflict** | Email já registrado |
| **500 Internal Server Error** | Erro no backend |

---

#### 4. Deletar Usuário
```http
DELETE /api/v1/users/{id}
Authorization: Bearer {TOKEN}
```

**Parâmetros:**
- `id`: UUID do usuário (obrigatório)

**Validações Esperadas:**
- ✅ Token JWT válido
- ✅ Verificar permissão (próprio usuário ou admin)
- ✅ Verificar se usuário existe
- ✅ Deletar associações (pets, dados relacionados)

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **204 No Content** | Usuário deletado |
| **401 Unauthorized** | Token inválido |
| **403 Forbidden** | Sem permissão |
| **404 Not Found** | Usuário não existe |
| **500 Internal Server Error** | Erro no backend |

---

### 🐾 Endpoints de Pets

#### 1. Criar Pet
```http
POST /api/v1/pets
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "name": "Buddy",
  "species": "dog",
  "breed": "Golden Retriever",
  "age": 3,
  "userId": "123e4567-e89b-12d3-a456-426614174000"
}
```

**Validações Esperadas:**
- ✅ Token JWT válido
- ✅ Usuário autenticado
- ✅ Verificar se usuário (userId) existe
- ✅ Validar campos obrigatórios
- ✅ Validar espécies/raças válidas

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **201 Created** | Pet criado |
| **400 Bad Request** | Dados inválidos |
| **401 Unauthorized** | Token inválido |
| **404 Not Found** | Usuário não existe |
| **500 Internal Server Error** | Erro no backend |

---

#### 2. Listar Pets
```http
GET /api/v1/pets
Authorization: Bearer {TOKEN}
```

**Query Parameters (opcionais):**
- `userId`: Filtrar por usuário
- `species`: Filtrar por espécie
- `page`: Número da página
- `size`: Tamanho da página

**Exemplo:**
```http
GET /api/v1/pets?userId=123e4567-e89b-12d3-a456-426614174000&page=0&size=10
Authorization: Bearer {TOKEN}
```

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **200 OK** | Lista de pets |
| **401 Unauthorized** | Token inválido |
| **500 Internal Server Error** | Erro no backend |

---

#### 3. Obter Pet por ID
```http
GET /api/v1/pets/{id}
Authorization: Bearer {TOKEN}
```

**Parâmetros:**
- `id`: UUID do pet (obrigatório)

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **200 OK** | Dados do pet |
| **401 Unauthorized** | Token inválido |
| **404 Not Found** | Pet não existe |
| **500 Internal Server Error** | Erro no backend |

---

#### 4. Atualizar Pet
```http
PUT /api/v1/pets/{id}
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "name": "Buddy Updated",
  "species": "dog",
  "breed": "Golden Retriever",
  "age": 4
}
```

**Parâmetros:**
- `id`: UUID do pet (obrigatório)

**Validações Esperadas:**
- ✅ Token JWT válido
- ✅ Verificar permissão (proprietário do pet)
- ✅ Pet existe

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **200 OK** | Pet atualizado |
| **400 Bad Request** | Dados inválidos |
| **401 Unauthorized** | Token inválido |
| **403 Forbidden** | Sem permissão |
| **404 Not Found** | Pet não existe |
| **500 Internal Server Error** | Erro no backend |

---

#### 5. Deletar Pet
```http
DELETE /api/v1/pets/{id}
Authorization: Bearer {TOKEN}
```

**Parâmetros:**
- `id`: UUID do pet (obrigatório)

**Respostas Esperadas:**

| Status | Resposta |
|--------|----------|
| **204 No Content** | Pet deletado |
| **401 Unauthorized** | Token inválido |
| **403 Forbidden** | Sem permissão |
| **404 Not Found** | Pet não existe |
| **500 Internal Server Error** | Erro no backend |

---

## 🔐 Fluxo de Autenticação

### Passo 1: Login (Obter Token)
```http
POST /api/v1/users/login
Content-Type: application/json

{
  "email": "joao@example.com",
  "password": "senhaSegura123!"
}
```

**Resposta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "joao@example.com",
  "name": "João Silva"
}
```

### Passo 2: Usar Token em Requisições Protegidas
```http
GET /api/v1/users
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Passo 3: Fluxo Interno no Gateway

```
1. JwtAuthenticationFilter
   ├─ Extrai header "Authorization"
   ├─ Remove prefixo "Bearer "
   └─ Passa token para JwtUtil.validateToken()

2. JwtUtil (utiliza JwtProvider)
   ├─ Valida assinatura do token
   ├─ Verifica expiração
   ├─ Extrai username (email)
   └─ Retorna válido/inválido

3. SecurityConfig
   ├─ Se válido: cria UsernamePasswordAuthenticationToken
   ├─ Configura SecurityContext
   └─ Permite requisição passar

4. RouteConfigWithLogging
   ├─ Proxy request para backend
   ├─ Copia Authorization header
   ├─ Retorna resposta
   └─ Loga execução

5. GlobalExceptionHandler
   └─ Trata erros e retorna resposta padronizada
```

---

## 📤 Headers Esperados

### Request Headers

| Header | Descrição | Exemplo | Obrigatório |
|--------|-----------|---------|------------|
| `Authorization` | Token JWT | `Bearer eyJhbGc...` | ✅ (protegidos) |
| `Content-Type` | Tipo de conteúdo | `application/json` | ✅ (POST/PUT) |
| `Accept` | Tipo aceito | `application/json` | ❌ |
| `User-Agent` | Cliente HTTP | `Postman/10.0` | ❌ |

### Response Headers

| Header | Descrição | Exemplo |
|--------|-----------|---------|
| `Content-Type` | Tipo da resposta | `application/json; charset=UTF-8` |
| `Date` | Data/hora da resposta | `Sun, 04 May 2026 10:30:00 GMT` |
| `Server` | Servidor | `Apache/2.4.1 (Unix)` |
| `Cache-Control` | Controle de cache | `no-cache, no-store, must-revalidate` |

---

## 📝 Exemplos de Requisições

### Usando cURL

#### 1. Criar Usuário
```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "email": "joao@example.com",
    "cpf": "12345678910",
    "password": "senhaSegura123!"
  }'
```

#### 2. Login
```bash
curl -X POST http://localhost:8080/api/v1/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "joao@example.com",
    "password": "senhaSegura123!"
  }' | jq -r '.token'
```

#### 3. Usar Token
```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

curl -X GET http://localhost:8080/api/v1/users \
  -H "Authorization: Bearer $TOKEN"
```

#### 4. Criar Pet
```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

curl -X POST http://localhost:8080/api/v1/pets \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Buddy",
    "species": "dog",
    "breed": "Golden Retriever",
    "age": 3,
    "userId": "123e4567-e89b-12d3-a456-426614174000"
  }'
```

### Usando Postman

1. **Criar Collection** "Help Pet Gateway"
2. **Criar Folder** "Authentication"
3. **Criar Request** POST `/api/v1/users/login`
4. **Salvar Token em Variável**:
   ```javascript
   pm.environment.set("token", pm.response.json().token);
   ```
5. **Usar em Requests Subsequentes**:
   ```
   Authorization: Bearer {{token}}
   ```

---

## 📊 Códigos de Status HTTP

| Status | Significado | Exemplo |
|--------|-------------|---------|
| **200** | OK | Requisição bem-sucedida |
| **201** | Created | Recurso criado com sucesso |
| **204** | No Content | Deletado com sucesso |
| **400** | Bad Request | Dados inválidos/incompletos |
| **401** | Unauthorized | Token inválido/expirado |
| **403** | Forbidden | Sem permissão para acessar |
| **404** | Not Found | Recurso não encontrado |
| **409** | Conflict | Email/CPF duplicado |
| **500** | Internal Server Error | Erro no servidor |
| **503** | Service Unavailable | Backend offline |

---

## ✅ Validações e Checklist

### Pré-Requisitos
- [ ] Gateway rodando em `http://localhost:8080`
- [ ] Backend rodando em `http://localhost:8081`
- [ ] Banco de dados MySQL conectado
- [ ] Variáveis de ambiente configuradas
- [ ] Postman ou cURL instalado

### Testes Básicos

#### 1. Saúde do Gateway
```bash
curl -i http://localhost:8080/actuator/health
```

**Esperado:**
- [ ] Status 200 OK
- [ ] Response contém `"status":"UP"`
- [ ] Informações do banco de dados disponíveis

---

#### 2. Endpoints Públicos
```bash
# Criar usuário
[ ] POST /api/v1/users → 201 Created
[ ] POST /api/v1/users/login → 200 OK com token
[ ] POST /api/v1/users/generate-token → 200 OK com token
```

---

#### 3. Autenticação JWT
```bash
# Sem token
[ ] GET /api/v1/users → 401 Unauthorized

# Com token inválido
[ ] GET /api/v1/users (Invalid Token) → 401 Unauthorized

# Com token expirado
[ ] GET /api/v1/users (Expired Token) → 401 Unauthorized

# Com token válido
[ ] GET /api/v1/users → 200 OK
```

---

#### 4. Endpoints de Usuários
```bash
[ ] GET /api/v1/users → 200 OK (lista)
[ ] GET /api/v1/users/{id} → 200 OK (detalhes)
[ ] PUT /api/v1/users/{id} → 200 OK (atualizado)
[ ] DELETE /api/v1/users/{id} → 204 No Content
```

---

#### 5. Endpoints de Pets
```bash
[ ] POST /api/v1/pets → 201 Created
[ ] GET /api/v1/pets → 200 OK (lista)
[ ] GET /api/v1/pets/{id} → 200 OK (detalhes)
[ ] PUT /api/v1/pets/{id} → 200 OK (atualizado)
[ ] DELETE /api/v1/pets/{id} → 204 No Content
```

---

#### 6. Validações de Dados
```bash
[ ] Email vazio → 400 Bad Request
[ ] Email formato inválido → 400 Bad Request
[ ] CPF vazio → 400 Bad Request
[ ] CPF formato inválido → 400 Bad Request
[ ] Senha muito fraca → 400 Bad Request
[ ] Email duplicado → 409 Conflict
```

---

#### 7. Permissões e Segurança
```bash
[ ] Usuário A não pode deletar Usuário B → 403 Forbidden
[ ] Usuário A não pode editar Pet de Usuário B → 403 Forbidden
[ ] Admin pode deletar qualquer usuário → 204 No Content
```

---

#### 8. Performance e Logs
```bash
[ ] Requisição completa em < 500ms
[ ] Logs contêm RequestId para rastreamento
[ ] Senhas mascaradas em logs
[ ] Erros registrados com stack trace em dev
```

---

## 🔧 Troubleshooting

### Problema: 401 Unauthorized em Endpoints Protegidos

**Causas Possíveis:**
1. ❌ Token não enviado no header
2. ❌ Formato do header incorreto (falta "Bearer ")
3. ❌ Token expirado
4. ❌ Token inválido/corrompido
5. ❌ Assinatura do token não confere

**Soluções:**
```bash
# ✅ Verificar se token está incluído
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/users

# ✅ Verificar formato correto
Authorization: Bearer eyJhbGc...  ← Correto
Authorization: eyJhbGc...         ← ❌ Falta "Bearer "
Authorization: "Bearer eyJhbGc..."← ❌ Aspas extras

# ✅ Gerar novo token
curl -X POST http://localhost:8080/api/v1/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"joao@example.com","password":"senhaSegura123!"}'
```

---

### Problema: 400 Bad Request

**Causas Possíveis:**
1. ❌ JSON inválido
2. ❌ Campos obrigatórios faltando
3. ❌ Formato de dados inválido

**Soluções:**
```bash
# ✅ Validar JSON
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"name":"João","email":"joao@example.com","cpf":"12345678910","password":"sens123"}'

# ✅ Verificar campos obrigatórios
# Usuário: name, email, cpf, password
# Pet: name, species, breed, age, userId
```

---

### Problema: 404 Not Found

**Causas Possíveis:**
1. ❌ Recurso não existe
2. ❌ ID inválido
3. ❌ Endpoint digitado incorretamente

**Soluções:**
```bash
# ✅ Verificar ID correto
curl http://localhost:8080/api/v1/users/123e4567-e89b-12d3-a456-426614174000 \
  -H "Authorization: Bearer $TOKEN"

# ✅ Listar recursos antes de tentar acessar por ID
curl http://localhost:8080/api/v1/users \
  -H "Authorization: Bearer $TOKEN" | jq '.[] | .id'
```

---

### Problema: 503 Service Unavailable

**Causas Possíveis:**
1. ❌ Backend offline
2. ❌ Banco de dados desconectado
3. ❌ Gateway em manutenção

**Soluções:**
```bash
# ✅ Verificar saúde do gateway
curl http://localhost:8080/actuator/health

# ✅ Verificar se backend está rodando
curl http://localhost:8081/actuator/health

# ✅ Verificar conexão com banco
# Logs do gateway devem mostrar erro de conexão
```

---

### Problema: Requisição Lenta (> 500ms)

**Causas Possíveis:**
1. ❌ Banco de dados lento
2. ❌ Backend lento
3. ❌ Rede congestionada

**Soluções:**
```bash
# ✅ Habilitar logs específicos
# Adicionar em application.yml:
logging:
  level:
    com.helppet.gateway: DEBUG

# ✅ Verificar tempo de execução nos logs
# Procure por "execution time" ou "Proxy response received"

# ✅ Verificar índices do banco de dados
SELECT * FROM information_schema.statistics WHERE table_schema = 'helppet';
```

---

## 📊 Logs e Monitoramento

### Localizações de Logs
- **Arquivo**: `logs/application.log` (se configurado)
- **Console**: Output do IntelliJ/Spring Boot
- **Estruturados**: JSON format com RequestId, timestamp, level

### Exemplo de Log Bem-Estruturado
```json
{
  "timestamp": "2026-05-04T10:30:45.123Z",
  "level": "INFO",
  "component": "RouteConfigWithLogging",
  "requestId": "req-123e4567-e89b-12d3",
  "correlationId": "corr-223e4567-e89b-12d3",
  "method": "POST",
  "path": "/api/v1/users/login",
  "status": 200,
  "executionTime": 145,
  "message": "Proxy response received"
}
```

### Monitoramento de Saúde
```bash
# Endpoint de Health
curl http://localhost:8080/actuator/health

# Resposta Esperada:
{
  "status": "UP",
  "database": {
    "status": "UP",
    "statusDetails": "conectado",
    "banco": "MySQL",
    "url": "jdbc:mysql://localhost:3306/helppet",
    "versao": "8.0.23"
  }
}
```

### Métricas Importantes para Monitorar
- [ ] Taxa de requisições por segundo (RPS)
- [ ] Tempo médio de resposta
- [ ] Erros autenticação (401s)
- [ ] Erros servidor (5xx)
- [ ] Uso de memória
- [ ] Conexões com banco de dados
- [ ] Taxa de expiração de tokens

---

## 📞 Documentação Adicional

### Referências Importantes
- **JWT Claims**: Username/Email, Expiração
- **Token Expiration**: 24 horas (86400000 ms)
- **CORS Origins**: localhost:3000, localhost:4200
- **Database**: MySQL 8.0+
- **JDK Mínimo**: Java 17+

### Microserviço Backend
Para informações sobre endpoints específicos do backend, consulte:
- Documentação do Backend Service (porta 8081)
- Controllers de Usuários e Pets
- DTOs e Validações

### Suporte Necessário
Para informações complementares sobre:
1. **DTOs de requisição/resposta** - Consulte backend
2. **Regras de negócio** - Consulte backend
3. **Validações customizadas** - Consulte backend
4. **Permissões por role** - Consulte documentação de segurança

---

## 🔄 Versionamento da Documentação

| Versão | Data | Alterações |
|--------|------|-----------|
| 1.0.0 | 2026-05-04 | Documento inicial |

---

**Última atualização**: 2026-05-04  
**Mantido por**: Help Pet Development Team

