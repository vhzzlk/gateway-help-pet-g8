package com.helppet.gateway.health;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
/**
 * Verificador customizado para monitorar a saúde da conexão com o banco de dados.
 * Fornece um método que pode ser chamado para verificar a disponibilidade do banco.
 * 
 * Nota: O DataSource é opcional pois o Gateway é um API Gateway puro
 * e pode não ter conexão com banco de dados.
 */
@Component
public class DatabaseHealthIndicator {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseHealthIndicator.class);
    /**
     * DataSource é injetado opcionalmente.
     * Se não estiver configurado, o método retornará status UNKNOWN.
     */
    private final Optional<DataSource> dataSource;
    public DatabaseHealthIndicator(Optional<DataSource> dataSource) {
        this.dataSource = dataSource;
        if (dataSource.isPresent()) {
            logger.info("DatabaseHealthIndicator inicializado com DataSource");
        } else {
            logger.warn("DatabaseHealthIndicator inicializado SEM DataSource - banco de dados não configurado");
        }
    }
    /**
     * Verifica a saúde da conexão com o banco de dados.
     *
     * @return Map contendo status, detalhes e metadados da conexão
     */
    public Map<String, Object> checkDatabaseHealth() {
        Map<String, Object> health = new HashMap<>();
        if (dataSource.isEmpty()) {
            health.put("status", "UNKNOWN");
            health.put("statusDetails", "DataSource não configurado - Gateway é um API Gateway puro");
            logger.debug("DataSource não disponível");
            return health;
        }
        try (Connection conn = dataSource.get().getConnection()) {
            boolean valida = conn.isValid(2); // timeout de 2 segundos
            if (valida) {
                health.put("status", "UP");
                health.put("statusDetails", "conectado");
                health.put("banco", conn.getMetaData().getDatabaseProductName());
                health.put("url", conn.getMetaData().getURL());
                health.put("versao", conn.getMetaData().getDatabaseProductVersion());
                logger.debug("Conexão com banco de dados válida");
            } else {
                health.put("status", "DOWN");
                health.put("statusDetails", "conexão inválida — ping falhou");
                logger.warn("Conexão com banco de dados inválida");
            }
        } catch (Exception e) {
            health.put("status", "DOWN");
            health.put("statusDetails", "falha ao conectar ao banco");
            health.put("erro", e.getMessage());
            logger.error("Erro ao verificar saúde do banco: {}", e.getMessage());
        }
        return health;
    }
    /**
     * Retorna um boolean indicando se o banco está saudável.
     *
     * @return true se a conexão está UP, false caso contrário ou se não configurado
     */
    public boolean isHealthy() {
        if (dataSource.isEmpty()) {
            logger.debug("DataSource não configurado - retornando false");
            return false;
        }
        try (Connection conn = dataSource.get().getConnection()) {
            return conn.isValid(2);
        } catch (Exception e) {
            logger.error("Erro ao validar saúde do banco: {}", e.getMessage());
            return false;
        }
    }
}
