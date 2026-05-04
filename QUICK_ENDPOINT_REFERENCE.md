# 🚀 Quick Reference - Help Pet Gateway Endpoints

## ⚡ Resumo Executivo

Este é um **guia rápido** para validar todos os endpoints do Help Pet Gateway. Para detalhes completos, consulte `ENDPOINT_VALIDATION_GUIDE.md`.

---

## 🎯 Endpoints em Uma Página

### 🔓 PÚBLICOS (Sem JWT)

| Método | Endpoint | Descrição | Status Esperado |
|--------|----------|-----------|-----------------|
| `POST` | `/api/v1/users` | Criar usuário | **201** ✅ |
| `POST` | `/api/v1/users/login` | Login e obter token | **200** ✅ |
| `POST` | `/api/v1/users/generate-token` | Gerar token (teste) | **200** ✅ |

### 🔒 PROTEGIDOS (Requerem JWT)

| Método | Endpoint | Descrição | Status Esperado |
|--------|----------|-----------|-----------------|
| `GET` | `/api/v1/users` | Listar usuários | **200** ✅ |
| `GET` | `/api/v1/users/{id}` | Obter usuário | **200** ✅ |
| `PUT` | `/api/v1/users/{id}` | Atualizar usuário | **200** ✅ |
| `DELETE` | `/api/v1/users/{id}` | Deletar usuário | **204** ✅ |
| `POST` | `/api/v1/pets` | Criar pet | **201** ✅ |
| `GET` | `/api/v1/pets` | Listar pets | **200** ✅ |
| `GET` | `/api/v1/pets/{id}` | Obter pet | **200** ✅ |
| `PUT` | `/api/v1/pets/{id}` | Atualizar pet | **200** ✅ |
| `DELETE` | `/api/v1/pets/{id}` | Deletar pet | **204** ✅ |

---

## 🏃 Teste Rápido (5 minutos)

```bash
# 1. Criar usuário
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Test","email":"test@test.com","cpf":"12345678910","password":"Pass123!"}'

# 2. Login e capturar token
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"Pass123!"}' | jq -r '.token')

# 3. Testar endpoint protegido
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/users

# Esperado: 200 OK com lista de usuários
```

---

## 🔑 Headers Necessários

```
Authorization: Bearer {JWT_TOKEN}        ← Endpoints protegidos
Content-Type: application/json           ← POST/PUT requests
Accept: application/json                 ← Recomendado
```

---

## 📊 Códigos de Resposta Comuns

| Código | Significado | Solução |
|--------|-------------|---------|
| **200** | ✅ OK | Tudo funciona normalmente |
| **201** | ✅ Criado | Recurso criado com sucesso |
| **204** | ✅ Sem conteúdo | Deletado com sucesso |
| **400** | ❌ Bad Request | Verifique JSON e campos obrigatórios |
| **401** | ❌ Unauthorized | Token inválido ou expirado |
| **403** | ❌ Forbidden | Sem permissão para acessar |
| **404** | ❌ Not Found | Recurso não existe |
| **409** | ⚠️ Conflict | Email/CPF duplicado |
| **500** | ❌ Server Error | Erro no backend |

---

## ✅ Checklist de Validação

### Pré-Requisitos
- [ ] Gateway rodando em `localhost:8080`
- [ ] Backend rodando em `localhost:8081`
- [ ] MySQL conectado
- [ ] Postman ou curl disponível

### Endpoints Públicos
- [ ] POST `/api/v1/users` → 201
- [ ] POST `/api/v1/users/login` → 200 (retorna token)
- [ ] POST `/api/v1/users/generate-token` → 200

### Autenticação
- [ ] GET `/api/v1/users` sem token → 401
- [ ] GET `/api/v1/users` com token válido → 200
- [ ] GET `/api/v1/users` com token inválido → 401

### CRUD Usuários
- [ ] GET `/api/v1/users` → 200 (lista)
- [ ] GET `/api/v1/users/{id}` → 200 (detalhe)
- [ ] PUT `/api/v1/users/{id}` → 200 (atualizado)
- [ ] DELETE `/api/v1/users/{id}` → 204 (deletado)

### CRUD Pets
- [ ] POST `/api/v1/pets` → 201 (criado)
- [ ] GET `/api/v1/pets` → 200 (lista)
- [ ] GET `/api/v1/pets/{id}` → 200 (detalhe)
- [ ] PUT `/api/v1/pets/{id}` → 200 (atualizado)
- [ ] DELETE `/api/v1/pets/{id}` → 204 (deletado)

### Validações
- [ ] Email vazio → 400
- [ ] Email duplicado → 409
- [ ] CPF inválido → 400
- [ ] Senha fraca → 400

### Performance
- [ ] Requisição < 500ms
- [ ] Logs contêm RequestId
- [ ] Health check `/actuator/health` → 200

---

## 🐛 Problemas Comuns e Soluções

### 401 Unauthorized em Endpoints Protegidos
```bash
# ❌ Problema: Falta "Bearer " no header
Authorization: eyJhbGc...

# ✅ Solução: Incluir prefixo "Bearer "
Authorization: Bearer eyJhbGc...
```

### 404 Not Found
```bash
# ❌ Problema: ID inválido ou não existe
curl http://localhost:8080/api/v1/users/invalid-id

# ✅ Solução: Use UUID válido
curl http://localhost:8080/api/v1/users/123e4567-e89b-12d3-a456-426614174000
```

### 400 Bad Request
```bash
# ❌ Problema: JSON inválido ou campos faltando
{"name": "João"}

# ✅ Solução: Incluir todos os campos obrigatórios
{"name": "João", "email": "joao@example.com", "cpf": "12345678910", "password": "Pass123!"}
```

### 503 Service Unavailable
```bash
# ❌ Problema: Backend offline

# ✅ Solução: Verificar se backend está rodando
curl http://localhost:8081/actuator/health

# Se offline, iniciar backend
java -jar backend-service.jar
```

---

## 📊 Tempo Médio de Respostas

| Endpoint | Tempo Esperado | Observação |
|----------|----------------|-----------|
| POST `/users` | 100-150ms | Criptografia de senha |
| POST `/users/login` | 50-100ms | Validação JWT |
| GET `/users` | 30-50ms | Sem filtros |
| GET `/users/{id}` | 20-30ms | By ID |
| POST `/pets` | 80-120ms | Com validações |
| DELETE `/pets/{id}` | 30-50ms | Simples |

---

## 🔍 Verificação de Saúde

```bash
# Gateway Health
curl http://localhost:8080/actuator/health | jq

# Esperado:
{
  "status": "UP",
  "database": {
    "status": "UP",
    "statusDetails": "conectado",
    "banco": "MySQL",
    "url": "jdbc:mysql://localhost:3306/helppet"
  }
}
```

---

## 📋 Payload de Exemplo

### Criar Usuário
```json
{
  "name": "João Silva",
  "email": "joao@example.com",
  "cpf": "12345678910",
  "password": "SenhaSegura123!"
}
```

### Login
```json
{
  "email": "joao@example.com",
  "password": "SenhaSegura123!"
}
```

### Criar Pet
```json
{
  "name": "Buddy",
  "species": "dog",
  "breed": "Golden Retriever",
  "age": 3,
  "userId": "123e4567-e89b-12d3-a456-426614174000"
}
```

---

## 📞 Referências

| Documento | Descrição |
|-----------|-----------|
| `ENDPOINT_VALIDATION_GUIDE.md` | ⭐ **Guia completo** com todos os detalhes |
| `POSTMAN_TESTING_EXAMPLES.md` | 🧪 Exemplos de testes no Postman |
| `README.md` | 📖 Documentação do projeto |
| `ARCHITECTURE_DIAGRAM.md` | 🏗️ Diagrama da arquitetura |

---

## ⚙️ Configuração Rápida

### Variáveis de Ambiente (.env)
```bash
SERVER_PORT=8080
BACKEND_SERVICE_URL=http://localhost:8081
DB_HOST=localhost
DB_PORT=3306
DB_NAME=helppet
DB_USERNAME=root
DB_PASSWORD=your-password
JWT_SECRET=5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437
JWT_EXPIRATION=86400000
```

### Iniciar Gateway
```bash
# Via IDE
java -jar target/gateway-1.0.0.jar

# Via Maven
./mvnw spring-boot:run

# Via JetBrains IDE
Click "Run" button
```

---

## 🎯 Próximos Passos

1. ✅ Ler este documento (Quick Reference)
2. 📖 Consultar `ENDPOINT_VALIDATION_GUIDE.md` para detalhes
3. 🧪 Usar `POSTMAN_TESTING_EXAMPLES.md` para testes
4. 🚀 Executar teste rápido acima
5. 📊 Verificar health check
6. 📝 Documentar qualquer discrepância

---

**Última atualização**: 2026-05-04  
**Versão**: Gateway v1.0.0  
**Status**: ✅ Documentação Completa

