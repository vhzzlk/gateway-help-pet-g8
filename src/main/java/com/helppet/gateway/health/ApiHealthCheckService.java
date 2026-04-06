package com.helppet.gateway.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ApiHealthCheckService {

    public enum HealthStatus {
        UP, DOWN
    }

    public record HealthState(
            HealthStatus status,
            Instant lastCheckedAt,
            String details
    ) {}

    private final RestClient restClient;
    private final String backendUrl;
    private final AtomicReference<HealthState> currentState = new AtomicReference<>(
            new HealthState(HealthStatus.DOWN, null, "Health check not executed yet")
    );

    public ApiHealthCheckService(RestClient.Builder restClientBuilder,
                                 @Value("${services.backend.url}") String backendUrl) {
        this.restClient = restClientBuilder.build();
        this.backendUrl = backendUrl;
    }

    public HealthState checkHealth() {
        try {
            HttpStatusCode statusCode = restClient.get()
                    .uri(backendUrl + "/actuator/health")
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();

            HealthState newState = statusCode.is2xxSuccessful()
                    ? new HealthState(HealthStatus.UP, Instant.now(), "API is healthy")
                    : new HealthState(HealthStatus.DOWN, Instant.now(), "Health endpoint returned status: " + statusCode.value());

            currentState.set(newState);
            return newState;
        } catch (Exception e) {
            HealthState newState = new HealthState(HealthStatus.DOWN, Instant.now(), "Health check failed: " + e.getMessage());
            currentState.set(newState);
            return newState;
        }
    }

    public HealthState getCurrentHealth() {
        return currentState.get();
    }

    public boolean isHealthy() {
        return currentState.get().status() == HealthStatus.UP;
    }
}