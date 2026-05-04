# 🔗 Integração do Microserviço com Logs Centralizados

Este documento fornece exemplos de como integrar seu microserviço backend com o sistema de logs centralizados do gateway.

---

## 📋 Índice

1. [Receber e Propagar CorrelationId](#receber-e-propagar-correlationid)
2. [Exemplo de Controller](#exemplo-de-controller)
3. [Exemplo de Service](#exemplo-de-service)
4. [Capturar MDC do Gateway](#capturar-mdc-do-gateway)
5. [Logging Estruturado](#logging-estruturado)

---

## Receber e Propagar CorrelationId

### 1. Filtro para Extrair CorrelationId

```java
package com.helppet.backend.logging;

import org.slf4j.MDC;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {
    
    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    private static final String CORRELATION_ID_LOG_VAR_NAME = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) 
            throws ServletException, IOException {
        
        // Extrair CorrelationId do header ou gerar novo
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        
        // Adicionar ao MDC para logs
        MDC.put(CORRELATION_ID_LOG_VAR_NAME, correlationId);
        
        // Adicionar header na resposta
        response.addHeader(CORRELATION_ID_HEADER, correlationId);
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            // Limpar MDC
            MDC.remove(CORRELATION_ID_LOG_VAR_NAME);
        }
    }
}
```

### 2. Propagação para Serviços Downstream

```java
package com.helppet.backend.client;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.slf4j.MDC;

@Component
public class DownstreamServiceClient {
    
    private final RestTemplate restTemplate;
    private static final String CORRELATION_ID = "correlationId";
    
    public DownstreamServiceClient(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }
    
    public String callDownstreamService(String endpoint) {
        // Extrair CorrelationId atual
        String correlationId = MDC.get(CORRELATION_ID);
        
        // Adicionar header na requisição
        var headers = new org.springframework.http.HttpHeaders();
        headers.set("X-Correlation-Id", correlationId);
        
        var request = new org.springframework.http.HttpEntity<>(headers);
        
        var response = restTemplate.exchange(
            endpoint, 
            org.springframework.http.HttpMethod.GET, 
            request, 
            String.class
        );
        
        return response.getBody();
    }
}
```

---

## Exemplo de Controller

```java
package com.helppet.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable String id) {
        // CorrelationId já está no MDC graças ao filtro
        String correlationId = MDC.get("correlationId");
        
        logger.info("Iniciando busca de usuário - ID: {}, CorrelationId: {}", 
                   id, correlationId);
        
        try {
            var user = userService.findById(id);
            logger.info("Usuário encontrado com sucesso - CorrelationId: {}", 
                       correlationId);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            logger.error("Erro ao buscar usuário - CorrelationId: {}", 
                        correlationId, e);
            throw e;
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserDTO userDTO) {
        String correlationId = MDC.get("correlationId");
        
        logger.info("Criando novo usuário - CorrelationId: {}", correlationId);
        
        try {
            var user = userService.create(userDTO);
            logger.info("Usuário criado com sucesso - ID: {}, CorrelationId: {}", 
                       user.getId(), correlationId);
            return ResponseEntity.status(201).body(user);
        } catch (Exception e) {
            logger.error("Erro ao criar usuário - CorrelationId: {}", 
                        correlationId, e);
            throw e;
        }
    }
}
```

---

## Exemplo de Service

```java
package com.helppet.backend.service;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import com.helppet.backend.model.User;
import com.helppet.backend.repository.UserRepository;

@Service
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    public User findById(String id) {
        String correlationId = MDC.get("correlationId");
        
        logger.debug("Buscando usuário no banco - ID: {}, CorrelationId: {}", 
                    id, correlationId);
        
        long startTime = System.currentTimeMillis();
        
        try {
            var user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
            
            long duration = System.currentTimeMillis() - startTime;
            logger.info("Busca realizada - Tempo: {}ms, CorrelationId: {}", 
                       duration, correlationId);
            
            return user;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("Erro na busca - Tempo: {}ms, CorrelationId: {}", 
                        duration, correlationId, e);
            throw e;
        }
    }
    
    public User create(UserDTO userDTO) {
        String correlationId = MDC.get("correlationId");
        
        logger.info("Iniciando criação de usuário - Email: {}, CorrelationId: {}", 
                   maskEmail(userDTO.getEmail()), correlationId);
        
        try {
            var user = new User();
            user.setEmail(userDTO.getEmail());
            user.setName(userDTO.getName());
            
            var saved = userRepository.save(user);
            
            logger.info("Usuário salvo com sucesso - ID: {}, CorrelationId: {}", 
                       saved.getId(), correlationId);
            
            return saved;
        } catch (Exception e) {
            logger.error("Erro ao salvar usuário - CorrelationId: {}", 
                        correlationId, e);
            throw e;
        }
    }
    
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        String[] parts = email.split("@");
        return parts[0].substring(0, 2) + "***@" + parts[1];
    }
}
```

---

## Capturar MDC do Gateway

### Configuração para Receber Headers do Gateway

```java
package com.helppet.backend.logging;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.HandlerInterceptor;
import org.slf4j.MDC;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class LoggingConfiguration implements WebMvcConfigurer {
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new MdcInterceptor());
    }
    
    public static class MdcInterceptor implements HandlerInterceptor {
        
        @Override
        public boolean preHandle(HttpServletRequest request, 
                               HttpServletResponse response, 
                               Object handler) throws Exception {
            
            // Capturar headers do gateway
            String requestId = request.getHeader("X-Request-Id");
            String correlationId = request.getHeader("X-Correlation-Id");
            String userId = request.getHeader("X-User-Id");
            
            // Adicionar ao MDC para logging
            if (requestId != null) {
                MDC.put("requestId", requestId);
            }
            if (correlationId != null) {
                MDC.put("correlationId", correlationId);
            }
            if (userId != null) {
                MDC.put("userId", userId);
            }
            
            return true;
        }
        
        @Override
        public void afterCompletion(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   Object handler, 
                                   Exception ex) throws Exception {
            // Limpar MDC
            MDC.clear();
        }
    }
}
```

---

## Logging Estruturado

### Exemplo com Dados Estruturados

```java
package com.helppet.backend.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class StructuredLogger {
    
    private static final Logger logger = LoggerFactory.getLogger(StructuredLogger.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    public static void logOperation(String operation, String status, 
                                   long duration, String details) {
        Map<String, Object> logEntry = new HashMap<>();
        logEntry.put("timestamp", LocalDateTime.now());
        logEntry.put("operation", operation);
        logEntry.put("status", status);
        logEntry.put("duration_ms", duration);
        logEntry.put("correlationId", MDC.get("correlationId"));
        logEntry.put("requestId", MDC.get("requestId"));
        logEntry.put("details", details);
        
        try {
            String json = objectMapper.writeValueAsString(logEntry);
            if ("ERROR".equals(status)) {
                logger.error(json);
            } else if ("WARN".equals(status)) {
                logger.warn(json);
            } else {
                logger.info(json);
            }
        } catch (Exception e) {
            logger.error("Erro ao serializar log estruturado", e);
        }
    }
    
    // Exemplo de uso
    public static void main(String[] args) {
        MDC.put("correlationId", "abc-123-def");
        MDC.put("requestId", "req-456-ghi");
        
        long startTime = System.currentTimeMillis();
        
        // ... fazer algo ...
        
        long duration = System.currentTimeMillis() - startTime;
        logOperation("USER_FETCH", "SUCCESS", duration, "User ID: 123");
    }
}
```

---

## Configuração de Logback para Backend

### logback-spring.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- Importar padrão Spring Boot -->
    <include resource="org/springframework/boot/logging/logback/defaults.xml" />
    
    <!-- Define padrão com CorrelationId e RequestId -->
    <property name="LOG_FILE_MAX_SIZE" value="10MB" />
    <property name="LOG_FILE_MAX_HISTORY" value="10" />
    <property name="LOG_PATTERN" value="%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} [%X{correlationId}] [%X{requestId}] - %msg%n" />
    
    <!-- Console Appender -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>${LOG_PATTERN}</pattern>
            <charset>UTF-8</charset>
        </encoder>
    </appender>
    
    <!-- File Appender -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/application.log</file>
        <encoder>
            <pattern>${LOG_PATTERN}</pattern>
            <charset>UTF-8</charset>
        </encoder>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>logs/application-%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <maxFileSize>${LOG_FILE_MAX_SIZE}</maxFileSize>
            <maxHistory>${LOG_FILE_MAX_HISTORY}</maxHistory>
            <totalSizeCap>100MB</totalSizeCap>
        </rollingPolicy>
    </appender>
    
    <!-- Logger Configuration -->
    <logger name="com.helppet" level="DEBUG" />
    <logger name="org.springframework" level="INFO" />
    <logger name="org.hibernate" level="WARN" />
    
    <!-- Root Logger -->
    <root level="INFO">
        <appender-ref ref="CONSOLE" />
        <appender-ref ref="FILE" />
    </root>
</configuration>
```

---

## Testes Unitários

### Test com CorrelationId

```java
package com.helppet.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.slf4j.MDC;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    public void testGetUserWithCorrelationId() throws Exception {
        String correlationId = "test-correlation-123";
        
        mockMvc.perform(get("/api/v1/users/1")
                .header("X-Correlation-Id", correlationId))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Correlation-Id"));
        
        // Verificar que CorrelationId foi propagado
        // (isso seria feito através de captura de logs)
    }
}
```

---

## Verificação de Integração

### Checklist

- [ ] CorrelationId é recebido do gateway
- [ ] CorrelationId é propagado em chamadas downstream
- [ ] RequestId está nos logs
- [ ] MDC é limpo após requisição
- [ ] Dados sensíveis são mascarados
- [ ] Performance não é afetada
- [ ] Logs são estruturados
- [ ] Timeouts não ocorrem

---

## Exemplos de Logs Esperados

### Requisição Bem-Sucedida
```
2026-04-20 10:30:45.123 [main] INFO UserController [abc-123] [req-001] - Iniciando busca de usuário - ID: 1, CorrelationId: abc-123
2026-04-20 10:30:45.234 [main] DEBUG UserService [abc-123] [req-001] - Buscando usuário no banco - ID: 1, CorrelationId: abc-123
2026-04-20 10:30:45.345 [main] INFO UserService [abc-123] [req-001] - Busca realizada - Tempo: 111ms, CorrelationId: abc-123
2026-04-20 10:30:45.456 [main] INFO UserController [abc-123] [req-001] - Usuário encontrado com sucesso - CorrelationId: abc-123
```

### Requisição com Erro
```
2026-04-20 10:30:45.123 [main] INFO UserController [abc-123] [req-001] - Iniciando busca de usuário - ID: 999, CorrelationId: abc-123
2026-04-20 10:30:45.234 [main] DEBUG UserService [abc-123] [req-001] - Buscando usuário no banco - ID: 999, CorrelationId: abc-123
2026-04-20 10:30:45.345 [main] ERROR UserService [abc-123] [req-001] - Erro na busca - Tempo: 111ms, CorrelationId: abc-123
java.lang.RuntimeException: Usuário não encontrado
```

---

**Data:** 2026-04-20  
**Versão:** 1.0

