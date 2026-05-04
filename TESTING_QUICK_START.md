# 🧪 Guia Prático de Testes - Logs Centralizados

## Resumo Rápido

Este guia fornece instruções passo a passo para validar os logs centralizados do Help-Pet Gateway via Postman.

---

## ✅ Pré-requisitos

- [ ] Gateway rodando em `http://localhost:8080`
- [ ] Microserviço backend rodando em `http://localhost:8081`
- [ ] Postman instalado
- [ ] Terminal/Console aberto
- [ ] JWT Token válido (ou criar um via login)

---

## 🚀 Iniciar o Processo de Teste

### Passo 1: Importar Collection no Postman

1. Abra Postman
2. Clique em **File** → **Import**
3. Selecione `Help-Pet-Gateway-Logs.postman_collection.json`
4. Clique em **Import**

### Passo 2: Configurar Variáveis de Ambiente

1. Crie um novo Environment chamado "Local"
2. Adicione as variáveis:
   ```json
   {
     "gateway_url": "http://localhost:8080",
     "backend_url": "http://localhost:8081",
     "jwt_token": ""
   }
   ```

### Passo 3: Gerar Token JWT

1. Na Collection, execute: **Setup - Gerar Token**
2. Observe a resposta com o token
3. A variável `jwt_token` é preenchida automaticamente

### Passo 4: Monitorar Logs em Tempo Real

**Opção 1 - Com Script (Recomendado):**
```bash
chmod +x monitor-logs.sh
./monitor-logs.sh
# Escolha opção 1 para monitorar em tempo real
```

**Opção 2 - Manual:**
```bash
tail -f logs/application.log
```

---

## 🧪 Roteiro de Testes

### Teste 1: GET com Sucesso
**Tempo Estimado:** 30 segundos

```http
GET {{gateway_url}}/api/v1/users
Authorization: Bearer {{jwt_token}}
```

**O que procurar nos logs:**
```
✓ Processing proxy request - ID: <uuid>, Method: GET
✓ Proxy response received - ID: <uuid>, Status: 200
✓ Response time em ms
```

---

### Teste 2: Validar Mascaramento
**Tempo Estimado:** 1 minuto

```http
POST {{gateway_url}}/api/v1/auth/register
Content-Type: application/json

{
  "email": "teste@example.com",
  "password": "SenhaSegura@123",
  "name": "Teste User"
}
```

**O que procurar nos logs:**
```
✓ Request body com "password": "***MASKED***"
✓ Dados públicos (email, name) visíveis
```

---

### Teste 3: Error Handling
**Tempo Estimado:** 30 segundos

```http
GET {{gateway_url}}/api/v1/users/invalid-user-id
Authorization: Bearer {{jwt_token}}
```

**O que procurar nos logs:**
```
✓ ERROR level log
✓ Stack trace (se em dev)
✓ Mensagem de erro clara
```

---

### Teste 4: CorrelationId
**Tempo Estimado:** 1 minuto

Execute a mesma requisição 3 vezes com o MESMO CorrelationId:

```http
POST {{gateway_url}}/api/v1/test
Authorization: Bearer {{jwt_token}}
X-Correlation-Id: teste-correlacao-001
Content-Type: application/json

{"test": "data"}
```

**O que procurar nos logs:**
```
✓ Mesmo correlationId em todos os 3 logs
✓ RequestIds DIFERENTES (um para cada requisição)
✓ Permite rastreamento de fluxo
```

---

### Teste 5: Performance
**Tempo Estimado:** 2 minutos

1. Execute 10 requisições em paralelo
2. Observe os tempos de execução

```bash
for i in {1..10}; do
  curl -H "Authorization: Bearer {{jwt_token}}" \
       http://localhost:8080/api/v1/users &
done
wait
```

**O que procurar nos logs:**
```
✓ Todos os RequestIds capturados
✓ Tempos realistas
✓ Sem erro de concorrência
```

---

## 📊 Checklist de Validação

Marque conforme completar cada teste:

### Básico
- [ ] GET retorna 200 com logs corretos
- [ ] POST com body funciona
- [ ] PUT com atualização funciona
- [ ] DELETE funciona

### Segurança
- [ ] Senhas mascaradas
- [ ] Tokens mascarados
- [ ] Números de cartão mascarados
- [ ] Dados públicos visíveis

### Identificação
- [ ] RequestId gerado para cada requisição
- [ ] RequestId é único
- [ ] CorrelationId mantido
- [ ] UserId capturado (se disponível)

### Performance
- [ ] Tempo de execução registrado
- [ ] Sem vazamento de memória
- [ ] Responde em tempo aceitável

### Erro
- [ ] Erros 4xx capturados
- [ ] Erros 5xx capturados
- [ ] Stack trace em dev
- [ ] Formato de erro padronizado

---

## 🔍 Análise Detalhada

### Filtrar por RequestId
```bash
grep "ID: <seu-request-id>" logs/application.log
```

### Filtrar por CorrelationId
```bash
grep "custom-correlation-001" logs/application.log
```

### Ver apenas erros
```bash
grep "ERROR" logs/application.log | tail -20
```

### Ver últimos 50 logs
```bash
tail -50 logs/application.log
```

### Contar por tipo de log
```bash
echo "ERROR: $(grep -c 'ERROR' logs/application.log)"
echo "WARN:  $(grep -c 'WARN'  logs/application.log)"
echo "INFO:  $(grep -c 'INFO'  logs/application.log)"
```

---

## 🎯 Exemplos de Cenários Completos

### Cenário 1: Fluxo de Login
```bash
# 1. Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"pass123"}'

# 2. Usar token retornado
TOKEN=$(response.token)

# 3. Fazer requisição autenticada
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/users

# Verificar logs: todos devem ter correlationId
```

### Cenário 2: Múltiplas Requisições com Correlação
```bash
CORR_ID="fluxo-$(date +%s)"

# Requisição 1
curl -H "X-Correlation-Id: $CORR_ID" \
  http://localhost:8080/api/v1/users

# Requisição 2
curl -H "X-Correlation-Id: $CORR_ID" \
  http://localhost:8080/api/v1/posts

# Verificar: ambas têm mesmo correlationId
grep "$CORR_ID" logs/application.log
```

---

## ⚙️ Configurações Importantes

### application.yml
Verificar estas configurações:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/helppet
  
server:
  port: 8080
```

### Logback (logback-spring.xml)
Deve estar em `src/main/resources/logback-spring.xml`

---

## 🐛 Resolução de Problemas

### Problema: Nenhum log aparece
**Solução:**
```bash
# 1. Verifique se o gateway está rodando
curl http://localhost:8080/actuator/health

# 2. Verifique arquivo de logs
ls -la logs/

# 3. Se não existe, criar diretório
mkdir -p logs

# 4. Reiniciar aplicação
```

### Problema: Dados não são mascarados
**Solução:**
1. Verifique o formato do JSON
2. Verifique `LoggingUtil.java` tem os padrões corretos
3. Verifique se o dado é realmente sensível

### Problema: CorrelationId não persiste
**Solução:**
1. Verifique se header `X-Correlation-Id` está sendo enviado
2. Verifique se `MdcUtil` está sendo chamado
3. Verifique se o filtro MDC está configurado

---

## 📈 Métricas e Análise

### Script para Gerar Relatório
```bash
#!/bin/bash
LOG_FILE="logs/application.log"

echo "=== Relatório de Logs ==="
echo "Total de requisições: $(grep -c "Processing proxy" $LOG_FILE)"
echo "Erros: $(grep -c "ERROR" $LOG_FILE)"
echo "Avisos: $(grep -c "WARN" $LOG_FILE)"
echo ""
echo "Métodos mais usados:"
grep -o "Method: [A-Z]*" $LOG_FILE | sort | uniq -c | sort -rn
echo ""
echo "Status HTTP mais comuns:"
grep -o "Status: [0-9]*" $LOG_FILE | sort | uniq -c | sort -rn
```

---

## 🎓 Conceitos Importantes

### RequestId
- Único para cada requisição
- Gerado automaticamente
- Permite rastreamento de uma requisição
- Presente na resposta de erro

### CorrelationId
- Opcional, pode ser enviado via header
- Mantém relacionamento entre múltiplas requisições
- Útil para rastreamento de fluxos complexos
- Gerado se não fornecido

### MDC (Mapped Diagnostic Context)
- Permite adicionar contexto aos logs
- Útil para rastreamento distribuído
- Limpado após cada requisição

### Mascaramento
- Senhas sempre mascaradas
- Tokens JWT mascarados
- Números de cartão mascarados
- SSN mascarado

---

## 📚 Recursos Adicionais

- [POSTMAN_TESTING_GUIDE.md](./POSTMAN_TESTING_GUIDE.md) - Guia completo com todos os testes
- [Help-Pet-Gateway-Logs.postman_collection.json](./Help-Pet-Gateway-Logs.postman_collection.json) - Collection pronta
- `monitor-logs.sh` - Script para monitorar logs

---

## 💡 Dicas Finais

1. **Use screen ou tmux** para manter o monitor de logs rodando
2. **Exporte os logs** periodicamente para análise
3. **Teste com carga** para validar performance
4. **Documente desvios** do comportamento esperado
5. **Integre com ELK/Kibana** para análise centralizada

---

**Data:** 2026-04-20  
**Versão:** 1.0

