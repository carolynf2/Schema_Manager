package com.schemamanager.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a complete database with all its schemas and metadata.
 */
public class Database {
    private String name;
    private String productName;
    private String productVersion;
    private String driverName;
    private String driverVersion;
    private String url;
    private List<Schema> schemas;
    private Map<String, Object> metadata;
    private LocalDateTime capturedAt;

    public Database() {
        this.schemas = new ArrayList<>();
        this.metadata = new HashMap<>();
        this.capturedAt = LocalDateTime.now();
    }

    public Database(String name) {
        this();
        this.name = name;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Database database = new Database();

        public Builder name(String name) {
            database.name = name;
            return this;
        }

        public Builder productName(String productName) {
            database.productName = productName;
            return this;
        }

        public Builder productVersion(String productVersion) {
            database.productVersion = productVersion;
            return this;
        }

        public Builder driverName(String driverName) {
            database.driverName = driverName;
            return this;
        }

        public Builder driverVersion(String driverVersion) {
            database.driverVersion = driverVersion;
            return this;
        }

        public Builder url(String url) {
            database.url = url;
            return this;
        }

        public Builder schemas(List<Schema> schemas) {
            database.schemas = new ArrayList<>(schemas);
            return this;
        }

        public Builder addSchema(Schema schema) {
            database.schemas.add(schema);
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            database.metadata = new HashMap<>(metadata);
            return this;
        }

        public Builder addMetadata(String key, Object value) {
            database.metadata.put(key, value);
            return this;
        }

        public Builder capturedAt(LocalDateTime capturedAt) {
            database.capturedAt = capturedAt;
            return this;
        }

        public Database build() {
            return database;
        }
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductVersion() {
        return productVersion;
    }

    public void setProductVersion(String productVersion) {
        this.productVersion = productVersion;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDriverVersion() {
        return driverVersion;
    }

    public void setDriverVersion(String driverVersion) {
        this.driverVersion = driverVersion;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public List<Schema> getSchemas() {
        return schemas;
    }

    public void setSchemas(List<Schema> schemas) {
        this.schemas = schemas;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public LocalDateTime getCapturedAt() {
        return capturedAt;
    }

    public void setCapturedAt(LocalDateTime capturedAt) {
        this.capturedAt = capturedAt;
    }

    // Helper methods
    @JsonIgnore
    public Schema getSchema(String schemaName) {
        return schemas.stream()
                .filter(s -> s.getName().equalsIgnoreCase(schemaName))
                .findFirst()
                .orElse(null);
    }

    @JsonIgnore
    public boolean hasSchema(String schemaName) {
        return getSchema(schemaName) != null;
    }

    @JsonIgnore
    public List<String> getSchemaNames() {
        return schemas.stream()
                .map(Schema::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public List<Table> getAllTables() {
        return schemas.stream()
                .flatMap(s -> s.getTables().stream())
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public int getTotalTableCount() {
        return schemas.stream()
                .mapToInt(Schema::getTableCount)
                .sum();
    }

    @JsonIgnore
    public int getTotalColumnCount() {
        return schemas.stream()
                .mapToInt(Schema::getTotalColumnCount)
                .sum();
    }

    @JsonIgnore
    public String getDatabaseIdentifier() {
        return productName + " " + productVersion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Database database = (Database) o;
        return Objects.equals(name, database.name) &&
                Objects.equals(url, database.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, url);
    }

    @Override
    public String toString() {
        return "Database{" +
                "name='" + name + '\'' +
                ", product='" + getDatabaseIdentifier() + '\'' +
                ", schemas=" + schemas.size() +
                ", totalTables=" + getTotalTableCount() +
                ", totalColumns=" + getTotalColumnCount() +
                ", capturedAt=" + capturedAt +
                '}';
    }
}
