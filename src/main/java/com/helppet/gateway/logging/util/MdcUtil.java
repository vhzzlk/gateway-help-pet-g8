package com.helppet.gateway.logging.util;

import org.slf4j.MDC;
import java.util.UUID;

/**
 * Utilitário para gerenciar o Mapped Diagnostic Context (MDC)
 * Permite rastreamento de requisições e correlação entre componentes
 */
public class MdcUtil {
    public static final String CORRELATION_ID = "correlationId";
    public static final String REQUEST_ID = "requestId";
    public static final String USER_ID = "userId";
    public static final String ENVIRONMENT = "environment";

    private MdcUtil() {
        throw new AssertionError("Utility class");
    }

    /**
     * Inicializa o contexto de MDC com IDs únicos
     */
    public static void initializeMdc(String correlationId) {
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
        }
        MDC.put(CORRELATION_ID, correlationId);
        MDC.put(REQUEST_ID, UUID.randomUUID().toString());
        MDC.put(ENVIRONMENT, System.getProperty("app.environment", "dev"));
    }

    /**
     * Define o ID de correlação
     */
    public static void setCorrelationId(String correlationId) {
        MDC.put(CORRELATION_ID, correlationId);
    }

    /**
     * Obtém o ID de correlação
     */
    public static String getCorrelationId() {
        return MDC.get(CORRELATION_ID);
    }

    /**
     * Define o ID de requisição
     */
    public static void setRequestId(String requestId) {
        MDC.put(REQUEST_ID, requestId);
    }

    /**
     * Obtém o ID de requisição
     */
    public static String getRequestId() {
        return MDC.get(REQUEST_ID);
    }

    /**
     * Define o ID do usuário
     */
    public static void setUserId(String userId) {
        MDC.put(USER_ID, userId);
    }

    /**
     * Obtém o ID do usuário
     */
    public static String getUserId() {
        return MDC.get(USER_ID);
    }

    /**
     * Remove todos os valores do MDC
     */
    public static void clear() {
        MDC.clear();
    }
}

