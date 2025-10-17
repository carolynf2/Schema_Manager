package com.schemamanager.database.connection;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Factory for creating and managing database connections using HikariCP.
 */
public class ConnectionFactory {
    private static final Logger logger = LoggerFactory.getLogger(ConnectionFactory.class);
    private static final Map<String, String> DRIVER_MAPPINGS = new HashMap<>();

    static {
        // Common JDBC driver mappings
        DRIVER_MAPPINGS.put("mysql", "com.mysql.cj.jdbc.Driver");
        DRIVER_MAPPINGS.put("mariadb", "org.mariadb.jdbc.Driver");
        DRIVER_MAPPINGS.put("postgresql", "org.postgresql.Driver");
        DRIVER_MAPPINGS.put("oracle", "oracle.jdbc.OracleDriver");
        DRIVER_MAPPINGS.put("sqlserver", "com.microsoft.sqlserver.jdbc.SQLServerDriver");
        DRIVER_MAPPINGS.put("h2", "org.h2.Driver");
        DRIVER_MAPPINGS.put("sqlite", "org.sqlite.JDBC");
    }

    private final HikariDataSource dataSource;

    public ConnectionFactory(ConnectionConfig config) {
        this.dataSource = createDataSource(config);
    }

    /**
     * Create HikariCP DataSource from configuration.
     */
    private HikariDataSource createDataSource(ConnectionConfig config) {
        logger.info("Creating connection pool for: {}", config.getUrl());

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(config.getUrl());

        if (config.getUsername() != null) {
            hikariConfig.setUsername(config.getUsername());
        }
        if (config.getPassword() != null) {
            hikariConfig.setPassword(config.getPassword());
        }

        // Auto-detect driver if not specified
        String driverClass = config.getDriverClassName();
        if (driverClass == null || driverClass.isEmpty()) {
            driverClass = detectDriver(config.getUrl());
        }
        if (driverClass != null) {
            hikariConfig.setDriverClassName(driverClass);
        }

        // Set catalog and schema if specified
        if (config.getCatalog() != null) {
            hikariConfig.setCatalog(config.getCatalog());
        }
        if (config.getSchema() != null) {
            hikariConfig.setSchema(config.getSchema());
        }

        // Connection pool settings
        hikariConfig.setMaximumPoolSize(config.getMaximumPoolSize());
        hikariConfig.setMinimumIdle(config.getMinimumIdle());
        hikariConfig.setConnectionTimeout(config.getConnectionTimeout());
        hikariConfig.setIdleTimeout(config.getIdleTimeout());
        hikariConfig.setMaxLifetime(config.getMaxLifetime());

        // Pool name for logging
        hikariConfig.setPoolName("SchemaManager-Pool");

        // Add additional properties
        if (config.getAdditionalProperties() != null) {
            config.getAdditionalProperties().forEach((key, value) ->
                    hikariConfig.addDataSourceProperty(key.toString(), value));
        }

        // Connection test query
        hikariConfig.setConnectionTestQuery("SELECT 1");

        return new HikariDataSource(hikariConfig);
    }

    /**
     * Auto-detect JDBC driver from URL.
     */
    private String detectDriver(String url) {
        if (url == null || !url.startsWith("jdbc:")) {
            return null;
        }

        String protocol = url.substring(5).split(":")[0].toLowerCase();
        String driver = DRIVER_MAPPINGS.get(protocol);

        if (driver != null) {
            logger.debug("Auto-detected driver: {} for protocol: {}", driver, protocol);
        } else {
            logger.warn("Could not auto-detect driver for URL: {}", url);
        }

        return driver;
    }

    /**
     * Get a connection from the pool.
     */
    public Connection getConnection() throws SQLException {
        try {
            Connection connection = dataSource.getConnection();
            logger.debug("Connection acquired from pool");
            return connection;
        } catch (SQLException e) {
            logger.error("Failed to acquire connection: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get the underlying DataSource.
     */
    public DataSource getDataSource() {
        return dataSource;
    }

    /**
     * Test the connection.
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean valid = conn.isValid(5);
            logger.info("Connection test {}", valid ? "successful" : "failed");
            return valid;
        } catch (SQLException e) {
            logger.error("Connection test failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Close the connection pool.
     */
    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            logger.info("Closing connection pool");
            dataSource.close();
        }
    }

    /**
     * Check if the pool is closed.
     */
    public boolean isClosed() {
        return dataSource == null || dataSource.isClosed();
    }

    /**
     * Get pool statistics.
     */
    public String getPoolStats() {
        if (dataSource == null || dataSource.isClosed()) {
            return "Pool is closed";
        }

        return String.format("Pool Stats - Active: %d, Idle: %d, Total: %d, Waiting: %d",
                dataSource.getHikariPoolMXBean().getActiveConnections(),
                dataSource.getHikariPoolMXBean().getIdleConnections(),
                dataSource.getHikariPoolMXBean().getTotalConnections(),
                dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
    }
}
