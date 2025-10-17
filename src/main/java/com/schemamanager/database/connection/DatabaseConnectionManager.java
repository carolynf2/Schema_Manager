package com.schemamanager.database.connection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * High-level manager for database connections.
 * Manages multiple connection factories and provides convenience methods.
 */
public class DatabaseConnectionManager implements AutoCloseable {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionManager.class);

    private final Map<String, ConnectionFactory> factories;
    private String currentConnectionKey;

    public DatabaseConnectionManager() {
        this.factories = new HashMap<>();
    }

    /**
     * Register a new connection with a unique key.
     */
    public void registerConnection(String key, ConnectionConfig config) {
        if (factories.containsKey(key)) {
            logger.warn("Connection with key '{}' already exists. Closing old connection.", key);
            closeConnection(key);
        }

        ConnectionFactory factory = new ConnectionFactory(config);
        factories.put(key, factory);
        currentConnectionKey = key;

        logger.info("Registered connection: {}", key);
    }

    /**
     * Get connection factory by key.
     */
    public ConnectionFactory getFactory(String key) {
        ConnectionFactory factory = factories.get(key);
        if (factory == null) {
            throw new IllegalArgumentException("No connection registered with key: " + key);
        }
        return factory;
    }

    /**
     * Get connection by key.
     */
    public Connection getConnection(String key) throws SQLException {
        return getFactory(key).getConnection();
    }

    /**
     * Get connection using the current/default key.
     */
    public Connection getConnection() throws SQLException {
        if (currentConnectionKey == null) {
            throw new IllegalStateException("No current connection set. Register a connection first.");
        }
        return getConnection(currentConnectionKey);
    }

    /**
     * Set the current/default connection key.
     */
    public void setCurrentConnection(String key) {
        if (!factories.containsKey(key)) {
            throw new IllegalArgumentException("No connection registered with key: " + key);
        }
        this.currentConnectionKey = key;
    }

    /**
     * Get the current connection key.
     */
    public String getCurrentConnectionKey() {
        return currentConnectionKey;
    }

    /**
     * Test connection by key.
     */
    public boolean testConnection(String key) {
        try {
            return getFactory(key).testConnection();
        } catch (Exception e) {
            logger.error("Failed to test connection '{}': {}", key, e.getMessage());
            return false;
        }
    }

    /**
     * Test the current connection.
     */
    public boolean testConnection() {
        return currentConnectionKey != null && testConnection(currentConnectionKey);
    }

    /**
     * Get database metadata for a connection.
     */
    public DatabaseMetaData getMetaData(String key) throws SQLException {
        try (Connection conn = getConnection(key)) {
            return conn.getMetaData();
        }
    }

    /**
     * Get database metadata for the current connection.
     */
    public DatabaseMetaData getMetaData() throws SQLException {
        return getMetaData(currentConnectionKey);
    }

    /**
     * Get database product information.
     */
    public DatabaseInfo getDatabaseInfo(String key) throws SQLException {
        try (Connection conn = getConnection(key)) {
            DatabaseMetaData metaData = conn.getMetaData();
            return new DatabaseInfo(
                    metaData.getDatabaseProductName(),
                    metaData.getDatabaseProductVersion(),
                    metaData.getDriverName(),
                    metaData.getDriverVersion(),
                    metaData.getURL(),
                    metaData.getUserName()
            );
        }
    }

    /**
     * Get database product information for current connection.
     */
    public DatabaseInfo getDatabaseInfo() throws SQLException {
        return getDatabaseInfo(currentConnectionKey);
    }

    /**
     * Get pool statistics for a connection.
     */
    public String getPoolStats(String key) {
        try {
            return getFactory(key).getPoolStats();
        } catch (Exception e) {
            return "Error getting stats: " + e.getMessage();
        }
    }

    /**
     * Close a specific connection.
     */
    public void closeConnection(String key) {
        ConnectionFactory factory = factories.remove(key);
        if (factory != null) {
            factory.close();
            logger.info("Closed connection: {}", key);

            if (key.equals(currentConnectionKey)) {
                currentConnectionKey = null;
            }
        }
    }

    /**
     * Close all connections.
     */
    @Override
    public void close() {
        logger.info("Closing all connections ({} total)", factories.size());
        factories.forEach((key, factory) -> {
            try {
                factory.close();
            } catch (Exception e) {
                logger.error("Error closing connection '{}': {}", key, e.getMessage());
            }
        });
        factories.clear();
        currentConnectionKey = null;
    }

    /**
     * Get number of registered connections.
     */
    public int getConnectionCount() {
        return factories.size();
    }

    /**
     * Check if a connection key is registered.
     */
    public boolean hasConnection(String key) {
        return factories.containsKey(key);
    }

    /**
     * Inner class to hold database information.
     */
    public static class DatabaseInfo {
        private final String productName;
        private final String productVersion;
        private final String driverName;
        private final String driverVersion;
        private final String url;
        private final String username;

        public DatabaseInfo(String productName, String productVersion, String driverName,
                          String driverVersion, String url, String username) {
            this.productName = productName;
            this.productVersion = productVersion;
            this.driverName = driverName;
            this.driverVersion = driverVersion;
            this.url = url;
            this.username = username;
        }

        public String getProductName() {
            return productName;
        }

        public String getProductVersion() {
            return productVersion;
        }

        public String getDriverName() {
            return driverName;
        }

        public String getDriverVersion() {
            return driverVersion;
        }

        public String getUrl() {
            return url;
        }

        public String getUsername() {
            return username;
        }

        @Override
        public String toString() {
            return String.format("%s %s (Driver: %s %s)",
                    productName, productVersion, driverName, driverVersion);
        }
    }
}
