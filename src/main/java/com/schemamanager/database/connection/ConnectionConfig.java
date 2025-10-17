package com.schemamanager.database.connection;

import java.util.Objects;
import java.util.Properties;

/**
 * Configuration for database connection.
 */
public class ConnectionConfig {
    private String url;
    private String username;
    private String password;
    private String driverClassName;
    private String catalog;
    private String schema;
    private int maximumPoolSize = 5;
    private int minimumIdle = 1;
    private long connectionTimeout = 30000; // 30 seconds
    private long idleTimeout = 600000; // 10 minutes
    private long maxLifetime = 1800000; // 30 minutes
    private Properties additionalProperties;

    public ConnectionConfig() {
        this.additionalProperties = new Properties();
    }

    public ConnectionConfig(String url, String username, String password) {
        this();
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ConnectionConfig config = new ConnectionConfig();

        public Builder url(String url) {
            config.url = url;
            return this;
        }

        public Builder username(String username) {
            config.username = username;
            return this;
        }

        public Builder password(String password) {
            config.password = password;
            return this;
        }

        public Builder driverClassName(String driverClassName) {
            config.driverClassName = driverClassName;
            return this;
        }

        public Builder catalog(String catalog) {
            config.catalog = catalog;
            return this;
        }

        public Builder schema(String schema) {
            config.schema = schema;
            return this;
        }

        public Builder maximumPoolSize(int maximumPoolSize) {
            config.maximumPoolSize = maximumPoolSize;
            return this;
        }

        public Builder minimumIdle(int minimumIdle) {
            config.minimumIdle = minimumIdle;
            return this;
        }

        public Builder connectionTimeout(long connectionTimeout) {
            config.connectionTimeout = connectionTimeout;
            return this;
        }

        public Builder idleTimeout(long idleTimeout) {
            config.idleTimeout = idleTimeout;
            return this;
        }

        public Builder maxLifetime(long maxLifetime) {
            config.maxLifetime = maxLifetime;
            return this;
        }

        public Builder additionalProperties(Properties properties) {
            config.additionalProperties = properties;
            return this;
        }

        public Builder addProperty(String key, String value) {
            config.additionalProperties.setProperty(key, value);
            return this;
        }

        public ConnectionConfig build() {
            Objects.requireNonNull(config.url, "URL cannot be null");
            return config;
        }
    }

    // Getters and setters
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDriverClassName() {
        return driverClassName;
    }

    public void setDriverClassName(String driverClassName) {
        this.driverClassName = driverClassName;
    }

    public String getCatalog() {
        return catalog;
    }

    public void setCatalog(String catalog) {
        this.catalog = catalog;
    }

    public String getSchema() {
        return schema;
    }

    public void setSchema(String schema) {
        this.schema = schema;
    }

    public int getMaximumPoolSize() {
        return maximumPoolSize;
    }

    public void setMaximumPoolSize(int maximumPoolSize) {
        this.maximumPoolSize = maximumPoolSize;
    }

    public int getMinimumIdle() {
        return minimumIdle;
    }

    public void setMinimumIdle(int minimumIdle) {
        this.minimumIdle = minimumIdle;
    }

    public long getConnectionTimeout() {
        return connectionTimeout;
    }

    public void setConnectionTimeout(long connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
    }

    public long getIdleTimeout() {
        return idleTimeout;
    }

    public void setIdleTimeout(long idleTimeout) {
        this.idleTimeout = idleTimeout;
    }

    public long getMaxLifetime() {
        return maxLifetime;
    }

    public void setMaxLifetime(long maxLifetime) {
        this.maxLifetime = maxLifetime;
    }

    public Properties getAdditionalProperties() {
        return additionalProperties;
    }

    public void setAdditionalProperties(Properties additionalProperties) {
        this.additionalProperties = additionalProperties;
    }

    @Override
    public String toString() {
        return "ConnectionConfig{" +
                "url='" + url + '\'' +
                ", username='" + username + '\'' +
                ", catalog='" + catalog + '\'' +
                ", schema='" + schema + '\'' +
                ", maximumPoolSize=" + maximumPoolSize +
                '}';
    }
}
