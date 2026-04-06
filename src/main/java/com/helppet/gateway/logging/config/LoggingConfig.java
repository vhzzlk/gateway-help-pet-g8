package com.helppet.gateway.logging.config;

import com.helppet.gateway.logging.util.LoggingUtil;
import com.helppet.gateway.logging.util.MdcUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * Integração do RouteConfig com o sistema de logging centralizado
 * Fornece utilitários para adicionar logging às rotas existentes
 */
@Component  // ✅ Corrigido!
public class RouteConfigLoggingIntegration {
    private static final Logger logger = LoggerFactory.getLogger(RouteConfigLoggingIntegration.class);

    /**
     * Decorator para adicionar logging ao RouterFunction
     * Envolve uma função de rota existente com logging automático
     *
     * Exemplo de uso:
     * RouterFunction<ServerResponse> originalRoutes = route()
     *     .GET("/api/v1/**", request -> proxyRequest(request, restClient, "GET"))
     *     .build();
     *
     * RouterFunction<ServerResponse> loggingRoutes =
     *     RouteConfigLoggingIntegration.withLogging(originalRoutes);
     */
    public static RouterFunction<ServerResponse> withLogging(
            RouterFunction<ServerResponse> originalRoutes) {

        return (ServerRequest request) -> {  // ✅ Tipo explícito
            long startTime = System.currentTimeMillis();
            String requestId = LoggingUtil.generateRequestId();
            MdcUtil.setRequestId(requestId);

            String method = request.methodName();
            String path = request.path();

            try {
                // Log de entrada
                logger.debug(
                        "🔄 Gateway routing request - ID: {}, Method: {}, Path: {}",
                        requestId,
                        method,
                        path
                );

                // Executa a rota original
                var response = originalRoutes.route(request);  // ✅ Retorna Optional

                if (response.isPresent()) {  // ✅ Verifica corretamente
                    long executionTime = LoggingUtil.calculateExecutionTime(startTime);
                    logger.info(
                            "✅ Gateway routing completed - ID: {}, Path: {}, Time: {}ms",
                            requestId,
                            path,
                            executionTime
                    );
                    return response;  // ✅ Retorna Optional corretamente
                } else {
                    long executionTime = LoggingUtil.calculateExecutionTime(startTime);
                    logger.warn(
                            "⚠️ Gateway routing not found - ID: {}, Path: {}, Time: {}ms",
                            requestId,
                            path,
                            executionTime
                    );
                    return response;
                }

            } catch (Exception e) {
                long executionTime = LoggingUtil.calculateExecutionTime(startTime);
                logger.error(
                        "❌ Gateway routing error - ID: {}, Method: {}, Path: {}, Time: {}ms, Error: {}",
                        requestId,
                        method,
                        path,
                        executionTime,
                        LoggingUtil.extractErrorMessage(e),
                        e
                );
                throw e;
            } finally {
                // Limpa o contexto
                MdcUtil.clear();
            }
        };
    }

    /**
     * Adiciona logging a uma requisição específica
     */
    public static void logRouteDetails(ServerRequest request, String stage) {
        logger.debug(
                "Route Stage: {}, URI: {}, Method: {}, Headers Count: {}",
                stage,
                request.path(),
                request.methodName(),
                request.headers().asHttpHeaders().size()
        );
    }
}