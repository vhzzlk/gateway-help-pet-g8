package com.helppet.gateway.logging.exception;

import com.helppet.gateway.logging.util.LoggingUtil;
import com.helppet.gateway.logging.util.MdcUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Handler centralizado para exceções
 * Registra todas as exceções e retorna respostas padronizadas
 */
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final ObjectMapper objectMapper;
    private final String environment;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.environment = System.getenv().getOrDefault("APP_ENVIRONMENT", "dev");
    }

    @ExceptionHandler(GatewayException.class)
    public ResponseEntity<Map<String, Object>> handleGatewayException(
            GatewayException ex,
            WebRequest request) {

        logger.warn("Gateway Exception: {} - Code: {}", ex.getMessage(), ex.getErrorCode());
        return buildErrorResponse(ex.getStatusCode(), ex.getErrorCode(), ex.getMessage(), ex, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(
            Exception ex,
            WebRequest request) {

        logger.error("Unhandled Exception: {}", ex.getMessage(), ex);
        return buildErrorResponse(500, "INTERNAL_SERVER_ERROR", "Internal Server Error", ex, request);
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(
            int statusCode,
            String errorCode,
            String message,
            Exception ex,
            WebRequest request) {

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", statusCode);
        response.put("error", errorCode);
        response.put("message", message);
        response.put("requestId", MdcUtil.getRequestId());
        response.put("correlationId", MdcUtil.getCorrelationId());
        response.put("path", request.getDescription(false).replace("uri=", ""));

        // Adiciona stack trace apenas em ambiente de desenvolvimento
        if ("dev".equals(environment)) {
            response.put("stackTrace", LoggingUtil.formatStackTrace(ex));
        }

        HttpStatus httpStatus = HttpStatus.resolve(statusCode);
        if (httpStatus == null) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(response, httpStatus);
    }
}

