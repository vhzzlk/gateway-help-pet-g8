package com.helppet.gateway.logging.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Configuração para logging em diferentes perfis
 * Define comportamentos específicos para DEV e PROD
 */
@Configuration
@EnableConfigurationProperties  // ✅ Adicionado!
public class LogbackConfig {
    private static final Logger logger = LoggerFactory.getLogger(LogbackConfig.class);

    /**
     * Configuração para ambiente de DESENVOLVIMENTO
     * - Logs detalhados (DEBUG)
     * - Saída no console
     * - Stack traces completos
     * - Sem compressão (para fácil inspeção)
     */
    @Configuration
    @Profile("dev")
    public static class DevLoggingConfig {
        private static final Logger logger = LoggerFactory.getLogger(DevLoggingConfig.class);

        public DevLoggingConfig() {
            logger.info("✅ Logging DEV profile ativado - DEBUG level, console output");
        }
    }

    /**
     * Configuração para ambiente de PRODUÇÃO
     * - Logs otimizados (INFO/WARN)
     * - Saída em arquivo apenas
     * - Stack traces omitidos
     * - Compressão habilitada
     * - Async logging para melhor performance
     */
    @Configuration
    @Profile("prod")
    public static class ProdLoggingConfig {
        private static final Logger logger = LoggerFactory.getLogger(ProdLoggingConfig.class);

        public ProdLoggingConfig() {
            logger.info("✅ Logging PROD profile ativado - INFO level, file output, async enabled");
        }
    }

    /**
     * Configuração padrão (fallback)
     */
    @Configuration
    @Profile("default")  // ✅ Adicionado!
    public static class DefaultLoggingConfig {
        private static final Logger logger = LoggerFactory.getLogger(DefaultLoggingConfig.class);

        public DefaultLoggingConfig() {
            logger.info("✅ Logging DEFAULT profile ativado");
        }
    }
}