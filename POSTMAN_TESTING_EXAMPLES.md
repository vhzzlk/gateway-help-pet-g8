# 🧪 Postman Collection - Help Pet Gateway Testing

## 📥 Como Importar

1. Abra Postman
2. Clique em **File** → **Import**
3. Copie o conteúdo abaixo como "JSON" ou use como referência para criar manualmente
4. Configure as variáveis de ambiente:
   - `base_url`: http://localhost:8080
   - `token`: (será preenchido automaticamente após login)
   - `user_id`: (UUID de um usuário válido)
   - `pet_id`: (UUID de um pet válido)

---

## 🔑 Variáveis de Ambiente

| Variável | Valor Padrão | Descrição |
|----------|-------------|-----------|
| `base_url` | http://localhost:8080 | URL base do Gateway |
| `backend_url` | http://localhost:8081 | URL do serviço backend |
| `token` | (vazio - preenchido após login) | Token JWT para autenticação |
| `user_id` | (vazio - preenchido após criar usuário) | UUID do usuário mockado |
| `pet_id` | (vazio - preenchido após criar pet) | UUID do pet mockado |

```json
{
  "environment": {
    "name": "Help Pet Gateway - Dev",
    "values": [
      {"key": "base_url", "value": "http://localhost:8080", "enabled": true},
      {"key": "backend_url", "value": "http://localhost:8081", "enabled": true},
      {"key": "token", "value": "", "enabled": true},
      {"key": "user_id", "value": "", "enabled": true},
      {"key": "pet_id", "value": "", "enabled": true}
    ]
  }
}
```

---

## 📋 Requests do Postman

### 🔓 PÚBLICOS - SEM AUTENTICAÇÃO

### 1️⃣ CRIAR USUÁRIO

**Request:**
```http
POST {{base_url}}/api/v1/users
Content-Type: application/json

{
  "name": "João Silva",
  "email": "joao@example.com",
  "cpf": "12345678910",
  "password": "SenhaSegura123!"
}
```

**Headers:**
- `Content-Type: application/json`

**Test Script (Pós-requisição):**
```javascript
if (pm.response.code === 201) {
    const responseData = pm.response.json();
    pm.environment.set("user_id", responseData.id);
    pm.test("✅ Usuário criado com sucesso", function () {
        pm.expect(pm.response.code).to.equal(201);
        pm.expect(responseData.email).to.equal("joao@example.com");
    });
}
```

**Respostas Esperadas:**
- ✅ 201 Created
- ❌ 400 Bad Request (email duplicado ou formato inválido)
- ❌ 500 Internal Server Error

---

### 2️⃣ LOGIN

**Request:**
```http
POST {{base_url}}/api/v1/users/login
Content-Type: application/json

{
  "email": "joao@example.com",
  "password": "SenhaSegura123!"
}
```

**Headers:**
- `Content-Type: application/json`

**Test Script (Pós-requisição):**
```javascript
if (pm.response.code === 200) {
    const responseData = pm.response.json();
    pm.environment.set("token", responseData.token);
    pm.test("✅ Login bem-sucedido", function () {
        pm.expect(pm.response.code).to.equal(200);
        pm.expect(responseData.token).to.exist;
        pm.expect(responseData.email).to.equal("joao@example.com");
    });
} else {
    pm.test("❌ Login falhou", function () {
        pm.expect(pm.response.code).to.equal(400);
    });
}
```

**Respostas Esperadas:**
- ✅ 200 OK (com token)
- ❌ 401 Unauthorized (credenciais inválidas)
- ❌ 404 Not Found (usuário não existe)

---

### 3️⃣ GERAR TOKEN (TESTING)

**Request:**
```http
POST {{base_url}}/api/v1/users/generate-token
Content-Type: application/json

{
  "email": "joao@example.com"
}
```

**Test Script (Pós-requisição):**
```javascript
if (pm.response.code === 200) {
    const responseData = pm.response.json();
    pm.environment.set("token", responseData.token);
    pm.test("✅ Token gerado com sucesso", function () {
        pm.expect(responseData.token).to.exist;
    });
}
```

---

---

## 🔒 PROTEGIDOS - COM AUTENTICAÇÃO

### ⚠️ IMPORTANTES
Todos os requests abaixo requerem:
```
Authorization: Bearer {{token}}
```

---

### 👥 ENDPOINTS DE USUÁRIOS

### 4️⃣ LISTAR TODOS OS USUÁRIOS

**Request:**
```http
GET {{base_url}}/api/v1/users
Authorization: Bearer {{token}}
```

**Test Script:**
```javascript
pm.test("✅ Lista de usuários obtida", function () {
    pm.expect(pm.response.code).to.equal(200);
    pm.expect(pm.response.json()).to.be.an('array');
});

pm.test("❌ Sem token retorna 401", function () {
    // Este teste é para documentação
    // Execute GET sem header Authorization
});
```

**Respostas Esperadas:**
- ✅ 200 OK (array de usuários)
- ❌ 401 Unauthorized (sem token)
- ❌ 500 Internal Server Error

---

### 5️⃣ OBTER USUÁRIO POR ID

**Request:**
```http
GET {{base_url}}/api/v1/users/{{user_id}}
Authorization: Bearer {{token}}
```

**Test Script:**
```javascript
pm.test("✅ Usuário obtido por ID", function () {
    pm.expect(pm.response.code).to.equal(200);
    const responseData = pm.response.json();
    pm.expect(responseData.id).to.exist;
    pm.expect(responseData.email).to.exist;
});
```

---

### 6️⃣ ATUALIZAR USUÁRIO

**Request:**
```http
PUT {{base_url}}/api/v1/users/{{user_id}}
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "name": "João Silva Updated",
  "email": "joao.updated@example.com",
  "cpf": "12345678910"
}
```

**Test Script:**
```javascript
pm.test("✅ Usuário atualizado com sucesso", function () {
    pm.expect(pm.response.code).to.equal(200);
    const responseData = pm.response.json();
    pm.expect(responseData.name).to.equal("João Silva Updated");
});
```

---

### 7️⃣ DELETAR USUÁRIO

**Request:**
```http
DELETE {{base_url}}/api/v1/users/{{user_id}}
Authorization: Bearer {{token}}
```

**Test Script:**
```javascript
pm.test("✅ Usuário deletado com sucesso", function () {
    pm.expect(pm.response.code).to.equal(204);
});
```

---

### 🐾 ENDPOINTS DE PETS

### 8️⃣ CRIAR PET

**Request:**
```http
POST {{base_url}}/api/v1/pets
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "name": "Buddy",
  "species": "dog",
  "breed": "Golden Retriever",
  "age": 3,
  "userId": "{{user_id}}"
}
```

**Test Script:**
```javascript
if (pm.response.code === 201) {
    const responseData = pm.response.json();
    pm.environment.set("pet_id", responseData.id);
    pm.test("✅ Pet criado com sucesso", function () {
        pm.expect(responseData.name).to.equal("Buddy");
        pm.expect(responseData.species).to.equal("dog");
    });
}
```

---

### 9️⃣ LISTAR PETS

**Request:**
```http
GET {{base_url}}/api/v1/pets
Authorization: Bearer {{token}}
```

**Request com Filtros:**
```http
GET {{base_url}}/api/v1/pets?userId={{user_id}}&species=dog&page=0&size=10
Authorization: Bearer {{token}}
```

**Test Script:**
```javascript
pm.test("✅ Lista de pets obtida", function () {
    pm.expect(pm.response.code).to.equal(200);
    pm.expect(pm.response.json()).to.be.an('array');
});
```

---

### 🔟 OBTER PET POR ID

**Request:**
```http
GET {{base_url}}/api/v1/pets/{{pet_id}}
Authorization: Bearer {{token}}
```

**Test Script:**
```javascript
pm.test("✅ Pet obtido por ID", function () {
    pm.expect(pm.response.code).to.equal(200);
    const responseData = pm.response.json();
    pm.expect(responseData.id).to.equal(pm.environment.get("pet_id"));
});
```

---

### 1️⃣1️⃣ ATUALIZAR PET

**Request:**
```http
PUT {{base_url}}/api/v1/pets/{{pet_id}}
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "name": "Buddy Updated",
  "species": "dog",
  "breed": "Golden Retriever",
  "age": 4
}
```

**Test Script:**
```javascript
pm.test("✅ Pet atualizado com sucesso", function () {
    pm.expect(pm.response.code).to.equal(200);
    const responseData = pm.response.json();
    pm.expect(responseData.name).to.equal("Buddy Updated");
    pm.expect(responseData.age).to.equal(4);
});
```

---

### 1️⃣2️⃣ DELETAR PET

**Request:**
```http
DELETE {{base_url}}/api/v1/pets/{{pet_id}}
Authorization: Bearer {{token}}
```

**Test Script:**
```javascript
pm.test("✅ Pet deletado com sucesso", function () {
    pm.expect(pm.response.code).to.equal(204);
});
```

---

---

## 🧪 TESTES DE VALIDAÇÃO

### ❌ 1️⃣3️⃣ TESTE: Sem Token

**Request:**
```http
GET {{base_url}}/api/v1/users
```

**Esperado:**
```json
{
  "status": 401,
  "error": "UNAUTHORIZED",
  "message": "Unauthorized"
}
```

**Test Script:**
```javascript
pm.test("❌ Sem token retorna 401", function () {
    pm.expect(pm.response.code).to.equal(401);
});
```

---

### ❌ 1️⃣4️⃣ TESTE: Token Inválido

**Request:**
```http
GET {{base_url}}/api/v1/users
Authorization: Bearer invalid_token_xyz
```

**Esperado:**
```
401 Unauthorized
```

**Test Script:**
```javascript
pm.test("❌ Token inválido retorna 401", function () {
    pm.expect(pm.response.code).to.equal(401);
});
```

---

### ❌ 1️⃣5️⃣ TESTE: Recurso Não Encontrado

**Request:**
```http
GET {{base_url}}/api/v1/users/00000000-0000-0000-0000-000000000000
Authorization: Bearer {{token}}
```

**Esperado:**
```json
{
  "status": 404,
  "error": "NOT_FOUND",
  "message": "User not found"
}
```

**Test Script:**
```javascript
pm.test("❌ ID inválido retorna 404", function () {
    pm.expect(pm.response.code).to.equal(404);
});
```

---

### ❌ 1️⃣6️⃣ TESTE: Dados Inválidos

**Request:**
```http
POST {{base_url}}/api/v1/users
Content-Type: application/json

{
  "name": "João",
  "email": "email_invalido",
  "cpf": "123",
  "password": "123"
}
```

**Esperado:**
```json
{
  "status": 400,
  "error": "INVALID_INPUT",
  "message": "Email format invalid"
}
```

**Test Script:**
```javascript
pm.test("❌ Dados inválidos retornam 400", function () {
    pm.expect(pm.response.code).to.equal(400);
});
```

---

### ❌ 1️⃣7️⃣ TESTE: Email Duplicado

**Request:**
```http
POST {{base_url}}/api/v1/users
Content-Type: application/json

{
  "name": "Outro Usuário",
  "email": "joao@example.com",
  "cpf": "98765432101",
  "password": "OutraSenha123!"
}
```

**Esperado:**
```json
{
  "status": 409,
  "error": "CONFLICT",
  "message": "Email already registered"
}
```

**Test Script:**
```javascript
pm.test("❌ Email duplicado retorna 409", function () {
    pm.expect(pm.response.code).to.equal(409);
});
```

---

## 📊 TESTES DE PERFORMANCE

### 1️⃣8️⃣ TESTE: Response Time

**Request:**
```http
GET {{base_url}}/api/v1/users
Authorization: Bearer {{token}}
```

**Test Script:**
```javascript
pm.test("⏱️ Response time < 500ms", function () {
    pm.expect(pm.response.responseTime).to.be.below(500);
});

pm.test("⏱️ Response time < 1000ms", function () {
    pm.expect(pm.response.responseTime).to.be.below(1000);
});
```

---

### 1️⃣9️⃣ TESTE: Headers da Resposta

**Request:**
```http
GET {{base_url}}/api/v1/users
Authorization: Bearer {{token}}
```

**Test Script:**
```javascript
pm.test("✅ Content-Type é JSON", function () {
    pm.expect(pm.response.headers.get('Content-Type')).to.include('application/json');
});

pm.test("✅ Date header presente", function () {
    pm.expect(pm.response.headers.has('Date')).to.be.true;
});
```

---

## 🔄 FLUXO COMPLETO DE TESTE

Este é o fluxo recomendado para testar a aplicação integralmente:

```
1. POST /api/v1/users                    → Criar usuário
                                           ↓ (salvar user_id)
2. POST /api/v1/users/login              → Login
                                           ↓ (salvar token)
3. GET /api/v1/users                     → Listar usuários
4. GET /api/v1/users/{user_id}           → Obter usuário
5. PUT /api/v1/users/{user_id}           → Atualizar usuário
6. POST /api/v1/pets                     → Criar pet
                                           ↓ (salvar pet_id)
7. GET /api/v1/pets                      → Listar pets
8. GET /api/v1/pets/{pet_id}             → Obter pet
9. PUT /api/v1/pets/{pet_id}             → Atualizar pet
10. DELETE /api/v1/pets/{pet_id}         → Deletar pet
11. DELETE /api/v1/users/{user_id}       → Deletar usuário
```

---

## 📝 Collection JSON (Importar no Postman)

<details>
<summary>Clique para expandir Collection JSON completa</summary>

```json
{
  "info": {
    "name": "Help Pet Gateway",
    "description": "Collection para testar endpoints do Help Pet Gateway",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "1️⃣ Criar Usuário",
      "request": {
        "method": "POST",
        "header": [
          {"key": "Content-Type", "value": "application/json"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"name\": \"João Silva\", \"email\": \"joao@example.com\", \"cpf\": \"12345678910\", \"password\": \"SenhaSegura123!\"}"
        },
        "url": {"raw": "{{base_url}}/api/v1/users", "host": ["{{base_url}}"], "path": ["api", "v1", "users"]}
      }
    },
    {
      "name": "2️⃣ Login",
      "request": {
        "method": "POST",
        "header": [
          {"key": "Content-Type", "value": "application/json"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"email\": \"joao@example.com\", \"password\": \"SenhaSegura123!\"}"
        },
        "url": {"raw": "{{base_url}}/api/v1/users/login", "host": ["{{base_url}}"], "path": ["api", "v1", "users", "login"]}
      }
    },
    {
      "name": "3️⃣ Listar Usuários",
      "request": {
        "method": "GET",
        "header": [
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "url": {"raw": "{{base_url}}/api/v1/users", "host": ["{{base_url}}"], "path": ["api", "v1", "users"]}
      }
    },
    {
      "name": "4️⃣ Obter Usuário",
      "request": {
        "method": "GET",
        "header": [
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "url": {"raw": "{{base_url}}/api/v1/users/{{user_id}}", "host": ["{{base_url}}"], "path": ["api", "v1", "users", "{{user_id}}"]}
      }
    },
    {
      "name": "5️⃣ Atualizar Usuário",
      "request": {
        "method": "PUT",
        "header": [
          {"key": "Content-Type", "value": "application/json"},
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"name\": \"João Silva Updated\", \"email\": \"joao.updated@example.com\", \"cpf\": \"12345678910\"}"
        },
        "url": {"raw": "{{base_url}}/api/v1/users/{{user_id}}", "host": ["{{base_url}}"], "path": ["api", "v1", "users", "{{user_id}}"]}
      }
    },
    {
      "name": "6️⃣ Deletar Usuário",
      "request": {
        "method": "DELETE",
        "header": [
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "url": {"raw": "{{base_url}}/api/v1/users/{{user_id}}", "host": ["{{base_url}}"], "path": ["api", "v1", "users", "{{user_id}}"]}
      }
    },
    {
      "name": "7️⃣ Criar Pet",
      "request": {
        "method": "POST",
        "header": [
          {"key": "Content-Type", "value": "application/json"},
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"name\": \"Buddy\", \"species\": \"dog\", \"breed\": \"Golden Retriever\", \"age\": 3, \"userId\": \"{{user_id}}\"}"
        },
        "url": {"raw": "{{base_url}}/api/v1/pets", "host": ["{{base_url}}"], "path": ["api", "v1", "pets"]}
      }
    },
    {
      "name": "8️⃣ Listar Pets",
      "request": {
        "method": "GET",
        "header": [
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "url": {"raw": "{{base_url}}/api/v1/pets", "host": ["{{base_url}}"], "path": ["api", "v1", "pets"]}
      }
    },
    {
      "name": "9️⃣ Obter Pet",
      "request": {
        "method": "GET",
        "header": [
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "url": {"raw": "{{base_url}}/api/v1/pets/{{pet_id}}", "host": ["{{base_url}}"], "path": ["api", "v1", "pets", "{{pet_id}}"]}
      }
    },
    {
      "name": "🔟 Atualizar Pet",
      "request": {
        "method": "PUT",
        "header": [
          {"key": "Content-Type", "value": "application/json"},
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"name\": \"Buddy Updated\", \"species\": \"dog\", \"breed\": \"Golden Retriever\", \"age\": 4}"
        },
        "url": {"raw": "{{base_url}}/api/v1/pets/{{pet_id}}", "host": ["{{base_url}}"], "path": ["api", "v1", "pets", "{{pet_id}}"]}
      }
    },
    {
      "name": "1️⃣1️⃣ Deletar Pet",
      "request": {
        "method": "DELETE",
        "header": [
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "url": {"raw": "{{base_url}}/api/v1/pets/{{pet_id}}", "host": ["{{base_url}}"], "path": ["api", "v1", "pets", "{{pet_id}}"]}
      }
    }
  ]
}
```

</details>

---

## 🎯 Checklist Final de Testes

- [ ] ✅ Todos os endpoints públicos funcionam sem token
- [ ] ✅ Todos os endpoints protegidos retornam 401 sem token
- [ ] ✅ Login retorna token válido
- [ ] ✅ Token é aceito em requests subsequentes
- [ ] ✅ CRUD de usuários funciona completamente
- [ ] ✅ CRUD de pets funciona completamente
- [ ] ✅ Validações de dados funcionam
- [ ] ✅ Erros retornam formato padronizado
- [ ] ✅ Response times < 500ms
- [ ] ✅ Headers HTTP corretos
- [ ] ✅ Logs contêm informações úteis

---

**Última atualização**: 2026-05-04

