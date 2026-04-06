package com.helppet.gateway.logging.exception;

/**
 * Exceção base para erros do gateway
 */
public class GatewayException extends RuntimeException {
    private final int statusCode;
    private final String errorCode;

    public GatewayException(String message) {
        super(message);
        this.statusCode = 500;
        this.errorCode = "GATEWAY_ERROR";
    }

    public GatewayException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 500;
        this.errorCode = "GATEWAY_ERROR";
    }

    public GatewayException(String message, int statusCode, String errorCode) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public GatewayException(String message, Throwable cause, int statusCode, String errorCode) {
        super(message, cause);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}

