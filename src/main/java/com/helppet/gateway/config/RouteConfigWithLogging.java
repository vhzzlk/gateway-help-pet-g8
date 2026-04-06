package com.helppet.gateway.config;

import com.helppet.gateway.logging.exception.GatewayException;
import com.helppet.gateway.logging.util.LoggingUtil;
import com.helppet.gateway.logging.util.MdcUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.io.IOException;

import static org.springframework.web.servlet.function.RouterFunctions.route;

/**
 * RouteConfig com integração de logging centralizado
 * Versão melhorada com tratamento de erros e logging
 */
@Configuration
public class RouteConfigWithLogging {
    private static final Logger logger = LoggerFactory.getLogger(RouteConfigWithLogging.class);

    @Value("${services.backend.url}")
    private String backendUrl;

    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }
    

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes(RestClient restClient) {
        return route()
                .GET("/api/v1/**", request -> proxyRequestWithLogging(request, restClient, "GET"))
                .POST("/api/v1/**", request -> proxyRequestWithLogging(request, restClient, "POST"))
                .PUT("/api/v1/**", request -> proxyRequestWithLogging(request, restClient, "PUT"))
                .DELETE("/api/v1/**", request -> proxyRequestWithLogging(request, restClient, "DELETE"))
                .build();
    }

    /**
     * Proxy de requisição com logging integrado
     */
    private ServerResponse proxyRequestWithLogging(
            ServerRequest request,
            RestClient restClient,
            String method) {

        long startTime = System.currentTimeMillis();
        String requestId = LoggingUtil.generateRequestId();
        MdcUtil.setRequestId(requestId);

        String path = request.path();
        String targetUrl = backendUrl + path;

        logger.debug(
                "Processing proxy request - ID: {}, Method: {}, Path: {}, Target: {}",
                requestId,
                method,
                path,
                targetUrl
        );

        try {
            var clientRequest = restClient.method(org.springframework.http.HttpMethod.valueOf(method))
                    .uri(targetUrl);

            // Copiar Authorization header
            request.headers().asHttpHeaders().forEach((key, values) -> {
                if ("Authorization".equalsIgnoreCase(key) || "Content-Type".equalsIgnoreCase(key)) {
                    clientRequest.headers(h -> h.addAll(key, values));
                }
            });

            // Copiar body para POST/PUT
            if ("POST".equals(method) || "PUT".equals(method)) {
                try {
                    String body = request.body(String.class);
                    if (body != null && !body.isEmpty()) {
                        String maskedBody = LoggingUtil.maskSensitiveData(body);
                        logger.debug("Request body: {}", maskedBody);
                        clientRequest.contentType(MediaType.APPLICATION_JSON);
                        clientRequest.body(body);
                    }
                } catch (IOException e) {
                    logger.error("Error reading request body - ID: {}", requestId, e);
                    throw new GatewayException(
                            "Invalid request body",
                            e,
                            400,
                            "INVALID_BODY"
                    );
                }
            }

            var response = clientRequest.retrieve().toEntity(String.class);

            long executionTime = LoggingUtil.calculateExecutionTime(startTime);
            int statusCode = response.getStatusCode().value();

            logger.info(
                    "Proxy response received - ID: {}, Status: {}, Time: {}ms",
                    requestId,
                    statusCode,
                    executionTime
            );

            var serverResponse = ServerResponse.status(response.getStatusCode());

            // Copiar headers da resposta
            if (response.getHeaders() != null) {
                serverResponse.headers(headers -> headers.addAll(response.getHeaders()));
            }

            // Retornar body
            String responseBody = response.getBody();
            if (responseBody != null) {
                String maskedResponse = LoggingUtil.maskSensitiveData(responseBody);
                logger.debug("Response body: {}", maskedResponse);
                return serverResponse.body(responseBody);
            } else {
                return serverResponse.build();
            }

        } catch (Exception e) {
            long executionTime = LoggingUtil.calculateExecutionTime(startTime);
            String errorMessage = LoggingUtil.extractErrorMessage(e);

            logger.error(
                    "Proxy request failed - ID: {}, Method: {}, Path: {}, Time: {}ms, Error: {}",
                    requestId,
                    method,
                    path,
                    executionTime,
                    errorMessage,
                    e
            );

            throw new GatewayException(
                    "Failed to proxy request to backend: " + errorMessage,
                    e,
                    500,
                    "PROXY_ERROR"
            );
        } finally {
            // MDC será limpo pelo filtro global
        }
    }
}

