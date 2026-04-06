package com.helppet.gateway.logging.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Pattern;

/**
 * Utilitário com funções auxiliares para logging
 * Inclui mascaramento de dados sensíveis
 */
public class LoggingUtil {
    private static final Logger logger = LoggerFactory.getLogger(LoggingUtil.class);

    // Padrões para maskear dados sensíveis
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("\"password\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE);
    private static final Pattern TOKEN_PATTERN = Pattern.compile("\"(token|authorization|api.?key)\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE);
    private static final Pattern CREDIT_CARD_PATTERN = Pattern.compile("\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}");
    private static final Pattern SSN_PATTERN = Pattern.compile("\\d{3}-\\d{2}-\\d{4}");

    private LoggingUtil() {
        throw new AssertionError("Utility class");
    }

    /**
     * Mascara dados sensíveis em strings JSON/texto
     */
    public static String maskSensitiveData(String data) {
        if (data == null || data.isEmpty()) {
            return data;
        }

        String masked = data;
        masked = PASSWORD_PATTERN.matcher(masked).replaceAll("\"password\": \"***MASKED***\"");
        masked = TOKEN_PATTERN.matcher(masked).replaceAll("\"$1\": \"***MASKED***\"");
        masked = CREDIT_CARD_PATTERN.matcher(masked).replaceAll("****-****-****-****");
        masked = SSN_PATTERN.matcher(masked).replaceAll("***-**-****");

        return masked;
    }

    /**
     * Valida se uma URL deve ser logada
     */
    public static boolean shouldLogUrl(String url) {
        // Não loga URLs de health check ou actuator
        return !url.contains("/actuator/") && !url.contains("/health");
    }

    /**
     * Extrai o erro mais relevante de uma exceção
     */
    public static String extractErrorMessage(Throwable throwable) {
        if (throwable == null) {
            return "Unknown error";
        }

        String message = throwable.getMessage();
        if (message != null && !message.isEmpty()) {
            return message;
        }

        return throwable.getClass().getSimpleName();
    }

    /**
     * Formata o stack trace de uma exceção
     */
    public static String formatStackTrace(Throwable throwable) {
        if (throwable == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(throwable.getClass().getName()).append(": ").append(throwable.getMessage()).append("\n");

        for (StackTraceElement element : throwable.getStackTrace()) {
            sb.append("\tat ").append(element).append("\n");
        }

        if (throwable.getCause() != null) {
            sb.append("Caused by: ").append(formatStackTrace(throwable.getCause()));
        }

        return sb.toString();
    }

    /**
     * Calcula o tempo de execução em milissegundos
     */
    public static long calculateExecutionTime(long startTime) {
        return System.currentTimeMillis() - startTime;
    }

    /**
     * Determina o nível de log baseado no código HTTP
     */
    public static String getLogLevelForHttpStatus(int status) {
        if (status < 400) {
            return "INFO";
        } else if (status < 500) {
            return "WARN";
        } else {
            return "ERROR";
        }
    }

    /**
     * Cria um identificador único para requisição
     */
    public static String generateRequestId() {
        return java.util.UUID.randomUUID().toString();
    }
}

