package com.helppet.gateway.logging.model;

import java.time.LocalDateTime;

/**
 * DTO para registrar detalhes de respostas HTTP
 */
public class ResponseLogDTO {
    private String requestId;
    private int statusCode;
    private long executionTime;
    private String body;
    private LocalDateTime timestamp;
    private String error;

    public ResponseLogDTO() {
        this.timestamp = LocalDateTime.now();
    }

    // Getters e Setters
    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}

