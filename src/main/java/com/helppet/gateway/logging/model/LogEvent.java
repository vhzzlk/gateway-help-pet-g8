package com.helppet.gateway.logging.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/**
 * Modelo estruturado para eventos de log que será serializado em JSON
 * Usado para integração com ELK, CloudWatch, Splunk, etc.
 */
public class LogEvent {
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    @JsonProperty("level")
    private String level;

    @JsonProperty("logger")
    private String logger;

    @JsonProperty("message")
    private String message;

    @JsonProperty("thread")
    private String thread;

    @JsonProperty("correlation_id")
    private String correlationId;

    @JsonProperty("request_id")
    private String requestId;

    @JsonProperty("method")
    private String method;

    @JsonProperty("uri")
    private String uri;

    @JsonProperty("status_code")
    private Integer statusCode;

    @JsonProperty("execution_time_ms")
    private Long executionTimeMs;

    @JsonProperty("remote_address")
    private String remoteAddress;

    @JsonProperty("user_agent")
    private String userAgent;

    @JsonProperty("exception")
    private String exception;

    @JsonProperty("stack_trace")
    private String stackTrace;

    @JsonProperty("environment")
    private String environment;

    public LogEvent() {
        this.timestamp = LocalDateTime.now();
        this.thread = Thread.currentThread().getName();
    }

    // Getters e Setters
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getLogger() {
        return logger;
    }

    public void setLogger(String logger) {
        this.logger = logger;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getThread() {
        return thread;
    }

    public void setThread(String thread) {
        this.thread = thread;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    public String getRemoteAddress() {
        return remoteAddress;
    }

    public void setRemoteAddress(String remoteAddress) {
        this.remoteAddress = remoteAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getException() {
        return exception;
    }

    public void setException(String exception) {
        this.exception = exception;
    }

    public String getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }
}

