    # 📋 Guia de Testes - Logs Centralizados via Postman

## 📌 Visão Geral

Este guia fornece exemplos de requisições Postman para validar a implementação de logs centralizados no Gateway Help-Pet. O gateway intercepta todas as requisições para `/api/v1/**` e as roteia para o microserviço backend, registrando detalhes de cada operação.

---

## 🚀 Setup Inicial no Postman

### 1. **Criar uma Collection**
```
Collection Name: Help-Pet Gateway Tests
```

### 2. **Configurar Variáveis de Ambiente**
Vá para **Environments** → **Create New**

```json
{
  "gateway_url": "http://localhost:8080",
  "backend_url": "http://localhost:8081",
  "api_base": "/api/v1",
  "jwt_token": "seu-token-jwt-aqui"
}
```

---

## 🧪 Cenários de Teste

### ✅ **Teste 1: GET com Sucesso (200)**

**Descrição:** Fazer uma requisição GET que retorna sucesso

```http
GET {{gateway_url}}{{api_base}}/users
Authorization: Bearer {{jwt_token}}
```

**Esperado nos Logs:**
```
Processing proxy request - ID: <uuid>, Method: GET, Path: /api/v1/users, Target: http://localhost:8081/api/v1/users
Proxy response received - ID: <uuid>, Status: 200, Time: Xms
```

**O que Validar:**
- ✓ RequestId único gerado
- ✓ CorrelationId presente
- ✓ Tempo de execução registrado
- ✓ Métodos HTTP corretos

---

### ✅ **Teste 2: POST com Body (Mascaramento de Dados)**

**Descrição:** Enviar dados sensíveis e validar mascaramento

```http
POST {{gateway_url}}{{api_base}}/auth/login
Content-Type: application/json

{
  "email": "usuario@example.com",
  "password": "senhaSegura123!",
  "api_key": "sk-1234567890abcdef"
}
```

**Esperado nos Logs:**
```
Request body: {
  "email": "usuario@example.com",
  "password": "***MASKED***",
  "api_key": "***MASKED***"
}
```

**O que Validar:**
- ✓ Senha mascarada
- ✓ API Key mascarada
- ✓ Outros dados preservados
- ✓ Body recebido em texto mascarado

---

### ✅ **Teste 3: Error 400 - Bad Request**

**Descrição:** Enviar dados inválidos

```http
POST {{gateway_url}}{{api_base}}/users
Content-Type: application/json

{
  "invalid_field": "value"
}
```

**Esperado nos Logs:**
```
Proxy response received - ID: <uuid>, Status: 400, Time: Xms
Response body (masked if applicable)
```

**Resposta Esperada:**
```json
{
  "timestamp": "2026-04-20T10:30:00",
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Invalid request data",
  "requestId": "uuid-here",
  "correlationId": "correlation-uuid",
  "path": "/api/v1/users"
}
```

---

### ✅ **Teste 4: Error 500 - Internal Server Error**

**Descrição:** Simular erro no microserviço

```http
GET {{gateway_url}}{{api_base}}/users/invalid-id
Authorization: Bearer {{jwt_token}}
```

**Esperado nos Logs:**
```
ERROR level
Proxy request failed - ID: <uuid>, Method: GET, Path: /api/v1/users/invalid-id, Time: Xms, Error: <mensagem-erro>
```

**Resposta Esperada:**
```json
{
  "timestamp": "2026-04-20T10:30:00",
  "status": 500,
  "error": "PROXY_ERROR",
  "message": "Failed to proxy request to backend: <details>",
  "requestId": "uuid-here",
  "correlationId": "correlation-uuid",
  "path": "/api/v1/users/invalid-id",
  "stackTrace": "..." // Apenas em ambiente dev
}
```

---

### ✅ **Teste 5: Sem Autenticação (Authorization Header)**

**Descrição:** Requisição sem Bearer Token

```http
GET {{gateway_url}}{{api_base}}/users
```

**O que Validar:**
- ✓ Requisição chega ao backend sem o header Authorization
- ✓ Backend retorna 401 Unauthorized
- ✓ Logs registram o erro corretamente

---

### ✅ **Teste 6: CorrelationId Propagado**

**Descrição:** Enviar um CorrelationId customizado

```http
POST {{gateway_url}}{{api_base}}/users
Authorization: Bearer {{jwt_token}}
Content-Type: application/json
X-Correlation-Id: custom-correlation-123

{
  "name": "João Silva",
  "email": "joao@example.com"
}
```

**Esperado nos Logs:**
```
"correlationId": "custom-correlation-123"
```

**O que Validar:**
- ✓ CorrelationId customizado mantido
- ✓ Correlação entre logs de diferentes chamadas

---

### ✅ **Teste 7: Mascaramento de Dados Sensíveis**

**Descrição:** Validar mascaramento de múltiplos tipos de dados

```http
POST {{gateway_url}}{{api_base}}/payment/process
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "card_number": "4532-1234-5678-9010",
  "ssn": "123-45-6789",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "password": "MySecurePass123!",
  "amount": 99.99
}
```

**Esperado nos Logs:**
```
Request body: {
  "card_number": "****-****-****-****",
  "ssn": "***-**-****",
  "token": "***MASKED***",
  "password": "***MASKED***",
  "amount": 99.99
}
```

---

### ✅ **Teste 8: Tempo de Execução**

**Descrição:** Validar que o tempo de execução está sendo registrado

```http
GET {{gateway_url}}{{api_base}}/reports/heavy-processing
Authorization: Bearer {{jwt_token}}
```

**Esperado nos Logs:**
```
Proxy response received - ID: <uuid>, Status: 200, Time: 2500ms
```

**O que Validar:**
- ✓ Tempo em milissegundos registrado
- ✓ Tempo é realista para a operação

---

### ✅ **Teste 9: PUT - Atualização de Recurso**

**Descrição:** Testar método PUT

```http
PUT {{gateway_url}}{{api_base}}/users/123
Authorization: Bearer {{jwt_token}}
Content-Type: application/json

{
  "name": "João Silva Atualizado",
  "email": "joao.novo@example.com",
  "password": "NovaSenh@123"
}
```

**Esperado nos Logs:**
```
Processing proxy request - ID: <uuid>, Method: PUT, Path: /api/v1/users/123
Request body: { "name": "...", "email": "...", "password": "***MASKED***" }
Proxy response received - ID: <uuid>, Status: 200, Time: Xms
```

---

### ✅ **Teste 10: DELETE - Remover Recurso**

**Descrição:** Testar método DELETE

```http
DELETE {{gateway_url}}{{api_base}}/users/123
Authorization: Bearer {{jwt_token}}
```

**Esperado nos Logs:**
```
Processing proxy request - ID: <uuid>, Method: DELETE, Path: /api/v1/users/123
Proxy response received - ID: <uuid>, Status: 204, Time: Xms
```

---

## 📊 Checklist de Validação

### Logs Básicos
- [ ] RequestId único é gerado para cada requisição
- [ ] CorrelationId é mantido entre chamadas
- [ ] Tempo de execução é registrado em ms
- [ ] Método HTTP correto é registrado
- [ ] Path correto é registrado
- [ ] Status HTTP correto é registrado

### Segurança
- [ ] Senhas são mascaradas nos logs
- [ ] Tokens JWT são mascarados
- [ ] API Keys são mascaradas
- [ ] Números de cartão são mascarados (****-****-****-****)
- [ ] SSN é mascarado (***-**-****)

### Erro Handling
- [ ] Exceções são capturadas e logadas
- [ ] Stack trace disponível em ambiente dev
- [ ] Resposta de erro tem formato padronizado
- [ ] RequestId está na resposta de erro

### Performance
- [ ] Logs não afetam significativamente a performance
- [ ] Tempo de execução realista
- [ ] Sem vazamento de memória

---

## 🔍 Como Analisar os Logs

### 1. **Localizar Logs (padrão Spring Boot)**
```bash
# Terminal onde a aplicação está rodando
# Ou arquivo de log se configurado
tail -f logs/application.log
```

### 2. **Filtrar por RequestId**
```bash
grep "ID: 12345678-1234-1234-1234-123456789012" logs/application.log
```

### 3. **Filtrar por CorrelationId**
```bash
grep "correlationId.*custom-correlation-123" logs/application.log
```

### 4. **Ver apenas erros**
```bash
grep "ERROR" logs/application.log
```

### 5. **Acompanhar em tempo real**
```bash
tail -f logs/application.log | grep "custom-correlation-123"
```

---

## 🎯 Exemplo Completo de Fluxo

### Passo 1: Gerar Token JWT
```http
POST {{gateway_url}}/api/v1/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "senha123"
}
```

**Resposta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "requestId": "uuid-1"
}
```

### Passo 2: Usar Token em Requisições Subsequentes
```http
GET {{gateway_url}}/api/v1/users
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
X-Correlation-Id: fluxo-completo-001
```

### Passo 3: Validar Logs
```bash
# Deve aparecer:
# - RequestId (gerado automaticamente)
# - CorrelationId: fluxo-completo-001
# - Método: GET
# - Path: /api/v1/users
# - Status: 200
# - Time: Xms
```

---

## 🐛 Troubleshooting

### Problema: Logs não aparecem
- [ ] Verifique se o microserviço backend está rodando
- [ ] Confirme a configuração de logging em `logback-spring.xml`
- [ ] Valide as URLs em `application.yml`

### Problema: Dados não são mascarados
- [ ] Verifique os padrões regex em `LoggingUtil.java`
- [ ] Confirme que os dados estão no formato esperado (JSON)

### Problema: RequestId não é propagado
- [ ] Verifique se `MdcUtil` está sendo chamado corretamente
- [ ] Confirme que o filtro MDC está configurado

---

## 📚 Recursos Adicionais

### Arquivos Relevantes
- Gateway Routes: `config/RouteConfigWithLogging.java`
- Logging Util: `logging/util/LoggingUtil.java`
- MDC Util: `logging/util/MdcUtil.java`
- Exception Handler: `logging/exception/GlobalExceptionHandler.java`
- Configuração: `application.yml`

### Links Úteis
- [Spring Boot Logging](https://spring.io/guides/gs/logging-log4j2/)
- [SLF4J MDC](http://www.slf4j.org/manual.html#mdc)
- [Logback Configuration](https://logback.qos.ch/manual/configuration.html)

---

## ✨ Dicas Finais

1. **Use Postman Collections**: Crie scripts de pré-requisição para gerar dados dinâmicos
2. **Teste em Paralelo**: Crie múltiplas requisições para validar correlação
3. **Monitore em Tempo Real**: Use `tail -f` enquanto executa testes
4. **Documente Desvios**: Qualquer comportamento inesperado deve ser registrado
5. **Teste com Carga**: Verifique performance sob múltiplas requisições

---

**Última Atualização:** 2026-04-20  
**Versão:** 1.0

