package com.helppet.gateway.config;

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

@Configuration
public class RouteConfig {

    @Value("${services.backend.url}")
    private String backendUrl;

    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes(RestClient restClient) {
        return route()
                .GET("/api/v1/**", request -> proxyRequest(request, restClient, "GET"))
                .POST("/api/v1/**", request -> proxyRequest(request, restClient, "POST"))
                .PUT("/api/v1/**", request -> proxyRequest(request, restClient, "PUT"))
                .DELETE("/api/v1/**", request -> proxyRequest(request, restClient, "DELETE"))
                .build();
    }

    private ServerResponse proxyRequest(ServerRequest request, RestClient restClient, String method) {
        String targetUrl = backendUrl + request.path();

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
                    clientRequest.contentType(MediaType.APPLICATION_JSON);
                    clientRequest.body(body);
                } catch (IOException e) {
                    return ServerResponse.status(400).body("Invalid request body");
                }
            }

            var response = clientRequest.retrieve().toEntity(String.class);

            var serverResponse = ServerResponse.status(response.getStatusCode());

            // Copiar headers da resposta
            if (response.getHeaders() != null) {
                serverResponse.headers(headers -> headers.addAll(response.getHeaders()));
            }

            // Retornar body
            String responseBody = response.getBody();
            if (responseBody != null) {
                return serverResponse.body(responseBody);
            } else {
                return serverResponse.build();
            }

        } catch (Exception e) {
            return ServerResponse.status(500).body("Gateway Error: " + e.getMessage());
        }
    }
}



