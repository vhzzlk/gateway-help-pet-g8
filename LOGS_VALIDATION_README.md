# 📚 Validação de Logs Centralizados - Documentação Completa

## 🎯 Visão Geral

Esta documentação fornece um guia completo para validar a implementação de logs centralizados no Help-Pet Gateway via Postman, incluindo integração com microserviços.

---

## 📁 Arquivos de Documentação

### 1. **[POSTMAN_TESTING_GUIDE.md](./POSTMAN_TESTING_GUIDE.md)** ⭐ Comece aqui
   - Guia completo de testes com Postman
   - 10 cenários de teste detalhados
   - Como analisar logs
   - Troubleshooting
   - **Tempo estimado:** 30 minutos de leitura

### 2. **[TESTING_QUICK_START.md](./TESTING_QUICK_START.md)** ⚡ Para pressa
   - Roteiro rápido passo a passo
   - Configuração inicial
   - Testes essenciais
   - Análise detalhada
   - **Tempo estimado:** 15 minutos de leitura + 30 minutos de testes

### 3. **[MICROSERVICE_INTEGRATION.md](./MICROSERVICE_INTEGRATION.md)** 🔗 Para backend
   - Como integrar logs no seu microserviço
   - Exemplos de código prontos
   - Propagação de CorrelationId
   - Configuração de Logback
   - **Tempo estimado:** 20 minutos de leitura + implementação

### 4. **[Help-Pet-Gateway-Logs.postman_collection.json](./Help-Pet-Gateway-Logs.postman_collection.json)** 📦 Collection Pronta
   - Importar direto no Postman
   - 10 requisições pré-configuradas
   - Testes automáticos
   - Variáveis de ambiente

### 5. **[monitor-logs.sh](./monitor-logs.sh)** 🔍 Script Utilitário
   - Menu interativo para monitorar logs
   - Filtrar por RequestId/CorrelationId
   - Análise de erros
   - Exportação de logs
   - Comando: `chmod +x monitor-logs.sh && ./monitor-logs.sh`

---

## 🚀 Quick Start (5 minutos)

### 1️⃣ Importar Collection
```
Postman → File → Import → Help-Pet-Gateway-Logs.postman_collection.json
```

### 2️⃣ Configurar Ambiente
```json
{
  "gateway_url": "http://localhost:8080",
  "backend_url": "http://localhost:8081",
  "jwt_token": ""
}
```

### 3️⃣ Gerar Token
```
Execute: "Setup - Gerar Token"
```

### 4️⃣ Monitorar Logs
```bash
chmod +x monitor-logs.sh
./monitor-logs.sh
```

### 5️⃣ Executar Testes
```
Execute os 10 testes em sequência
```

---

## 📋 Checklist de Implementação

### Gateway (Já Implementado ✅)
- [x] Routing para microserviços
- [x] Interceptação de requisições
- [x] Logging de requisições/respostas
- [x] Mascaramento de dados sensíveis
- [x] Tratamento de erros centralizado
- [x] Geração de RequestId
- [x] Propagação de CorrelationId
- [x] MDC (Mapped Diagnostic Context)

### Backend (Implementar)
- [ ] Receber CorrelationId do gateway
- [ ] Adicionar CorrelationId ao MDC
- [ ] Propagar para chamadas downstream
- [ ] Logs com CorrelationId
- [ ] Mascaramento de dados sensíveis
- [ ] Configurar logback-spring.xml

---

## 🧪 Cenários de Teste

| # | Cenário | Tempo | Status |
|---|---------|-------|--------|
| 1 | GET com Sucesso (200) | 30s | ✅ |
| 2 | POST com Mascaramento | 1m | ✅ |
| 3 | Error 400 - Bad Request | 30s | ✅ |
| 4 | Error 500 - Server Error | 30s | ✅ |
| 5 | Sem Autenticação | 30s | ✅ |
| 6 | CorrelationId Propagado | 1m | ✅ |
| 7 | Mascaramento Múltiplo | 1m | ✅ |
| 8 | Tempo de Execução | 1m | ✅ |
| 9 | PUT - Atualização | 1m | ✅ |
| 10 | DELETE - Remoção | 1m | ✅ |

**Total: ~10 minutos de testes**

---

## 🔍 O Que Validar

### Logs Básicos
```
✓ RequestId único
✓ CorrelationId mantido
✓ Tempo de execução
✓ Método HTTP correto
✓ Path correto
✓ Status HTTP correto
```

### Segurança
```
✓ Senhas mascaradas
✓ Tokens JWT mascarados
✓ API Keys mascaradas
✓ Números de cartão mascarados
✓ SSN mascarado
✓ Dados públicos visíveis
```

### Erro Handling
```
✓ Exceções capturadas
✓ Stack trace em dev
✓ Formato padronizado
✓ RequestId na resposta
```

### Performance
```
✓ Sem vazamento de memória
✓ Resposta em tempo aceitável
✓ Sem erro de concorrência
```

---

## 📊 Estrutura de Logs

### Log de Sucesso
```
2026-04-20 10:30:45.123 [main] INFO com.helppet.gateway.config.RouteConfigWithLogging
- Processing proxy request - ID: 550e8400-e29b-41d4-a716-446655440000, Method: GET, Path: /api/v1/users, Target: http://localhost:8081/api/v1/users
- Proxy response received - ID: 550e8400-e29b-41d4-a716-446655440000, Status: 200, Time: 245ms
```

### Log de Erro
```
2026-04-20 10:30:45.456 [main] ERROR com.helppet.gateway.config.RouteConfigWithLogging
- Proxy request failed - ID: 550e8400-e29b-41d4-a716-446655440001, Method: GET, Path: /api/v1/users/invalid, Time: 1250ms, Error: 404 Not Found
```

### Mascaramento Automático
```
Entrada:  {"password": "senhaSegura123!", "api_key": "sk-1234567890abcdef", "email": "user@example.com"}
Saída:    {"password": "***MASKED***", "api_key": "***MASKED***", "email": "user@example.com"}
```

---

## 🛠️ Ferramentas Utilizadas

### Gateway (Spring Cloud Gateway)
- **Framework:** Spring Cloud Gateway 5.0.0
- **Spring Boot:** 4.0.3
- **Java:** 25

### Logging
- **SLF4J:** 2.0.17
- **Logback:** 1.5.32
- **Log4j:** 2.25.3

### Segurança
- **JWT:** JJWT 0.12.5
- **Spring Security:** 7.0.3
- **Encryption:** Jackson Databind 2.20.2

---

## 📚 Documentação de Referência

### Spring Cloud Gateway
- [Documentação Oficial](https://spring.io/projects/spring-cloud-gateway)
- [Spring Cloud Gateway with Logging](https://spring.io/guides/gs/gateway-logging/)

### SLF4J e Logback
- [SLF4J Documentation](http://www.slf4j.org/)
- [SLF4J MDC](http://www.slf4j.org/manual.html#mdc)
- [Logback Manual](https://logback.qos.ch/manual/configuration.html)

### JWT
- [JJWT Documentation](https://github.com/jwtk/jjwt)

---

## 💾 Arquivos Relacionados no Projeto

```
gateway-help-pet-g8/
├── src/main/java/com/helppet/gateway/
│   ├── config/
│   │   ├── RouteConfigWithLogging.java      ← Routing com logging
│   │   └── SecurityConfig.java              ← Configuração de segurança
│   ├── logging/
│   │   ├── config/
│   │   │   ├── LogbackConfig.java
│   │   │   └── LoggingConfig.java
│   │   ├── exception/
│   │   │   ├── GatewayException.java
│   │   │   └── GlobalExceptionHandler.java  ← Tratamento de erros
│   │   ├── model/
│   │   │   ├── LogEvent.java
│   │   │   ├── RequestLogDTO.java
│   │   │   └── ResponseLogDTO.java
│   │   └── util/
│   │       ├── LoggingUtil.java             ← Utilitários de log
│   │       └── MdcUtil.java                 ← MDC utilities
│   └── security/
│       ├── JwtAuthFilter.java               ← Autenticação JWT
│       └── JwtProvider.java
├── src/main/resources/
│   └── application.yml                      ← Configuração
├── POSTMAN_TESTING_GUIDE.md                 ← Este arquivo
├── TESTING_QUICK_START.md                   ← Início rápido
├── MICROSERVICE_INTEGRATION.md              ← Integração backend
├── Help-Pet-Gateway-Logs.postman_collection.json ← Collection
└── monitor-logs.sh                          ← Script monitor
```

---

## 🎓 Conceitos Importantes

### RequestId
- Identificador único por requisição
- Gerado automaticamente
- Presente em logs e respostas
- Facilita rastreamento de uma requisição individual

### CorrelationId
- Identificador de fluxo
- Opcional (gerado se não fornecido)
- Propaga entre serviços
- Mantém relacionamento entre requisições

### MDC (Mapped Diagnostic Context)
- Contexto local à thread
- Valores adicionados aos logs
- Limpeza automática após requisição
- Essencial para logs distribuídos

### Mascaramento
- Senhas: `***MASKED***`
- Tokens: `***MASKED***`
- Cartões: `****-****-****-****`
- SSN: `***-**-****`

---

## ⚠️ Troubleshooting Comum

### Problema: Logs não aparecem
```bash
# Verificar se aplicação está rodando
curl http://localhost:8080/actuator/health

# Verificar arquivo de logs
ls -la logs/

# Se não existe
mkdir -p logs
```

### Problema: Dados não são mascarados
- Verificar formato JSON
- Validar padrões em LoggingUtil.java
- Conferir se dado é realmente sensível

### Problema: CorrelationId não persiste
- Enviar header `X-Correlation-Id`
- Verificar MdcUtil sendo chamado
- Confirmar filtro MDC ativo

---

## 📞 Suporte

Para dúvidas ou problemas:

1. Verifique os logs com o script `monitor-logs.sh`
2. Consulte a documentação específica do seu caso
3. Analise os testes do Postman
4. Verifique a integração no backend

---

## 📝 Changelog

### v1.0 (2026-04-20)
- Documentação completa criada
- 5 guias diferentes
- Collection Postman pronta
- Script monitor incluído

---

## 📌 Próximos Passos

1. ✅ Entender a arquitetura de logs
2. ✅ Executar os testes Postman
3. ✅ Validar logs em tempo real
4. → Integrar backend com logs
5. → Implementar dashboard de logs
6. → Integrar com ELK Stack (opcional)

---

## 📄 Licença

Este projeto é parte do Help-Pet Gateway - Sistema de Gateway com Logs Centralizados.

---

**Versão:** 1.0  
**Data:** 2026-04-20  
**Mantido por:** Help-Pet Team

