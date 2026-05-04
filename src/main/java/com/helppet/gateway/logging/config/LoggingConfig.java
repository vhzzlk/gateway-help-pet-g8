package com.helppet.gateway.logging.config;

import com.helppet.gateway.logging.util.LoggingUtil;
import com.helppet.gateway.logging.util.MdcUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;

/**
 * Utilitários para logging centralizado
 * Fornece métodos auxiliares para capturar informações de requisição
 */
@Component
public class LoggingConfig {
    private static final Logger logger = LoggerFactory.getLogger(LoggingConfig.class);

    /**
     * Extrai e loga detalhes de uma requisição
     */
    public static void logRouteDetails(ServerRequest request, String stage) {
        logger.debug(
                "Route Stage: {}, URI: {}, Method: {}, Headers Count: {}",
                stage,
                request.path(),
                request.method().toString(),
                request.headers().asHttpHeaders().size()
        );
    }

    /**
     * Gera e registra um ID único para requisição
     */
    public static String generateRequestId(ServerRequest request) {
        String requestId = LoggingUtil.generateRequestId();
        MdcUtil.setRequestId(requestId);
        logger.debug("Request ID generated: {}, Path: {}", requestId, request.path());
        return requestId;
    }

    /**
     * Loga erro com contexto completo
     */
    public static void logError(ServerRequest request, Exception e, String requestId) {
        logger.error(
                "Request failed - ID: {}, Method: {}, Path: {}, Error: {}",
                requestId,
                request.method().toString(),
                request.path(),
                LoggingUtil.extractErrorMessage(e),
                e
        );
    }
}