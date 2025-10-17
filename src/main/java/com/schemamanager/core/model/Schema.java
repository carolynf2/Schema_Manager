package com.schemamanager.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a database schema containing tables and other objects.
 */
public class Schema {
    private String name;
    private String catalog;
    private List<Table> tables;
    private Map<String, Object> metadata;

    public Schema() {
        this.tables = new ArrayList<>();
        this.metadata = new HashMap<>();
    }

    public Schema(String name) {
        this();
        this.name = name;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Schema schema = new Schema();

        public Builder name(String name) {
            schema.name = name;
            return this;
        }

        public Builder catalog(String catalog) {
            schema.catalog = catalog;
            return this;
        }

        public Builder tables(List<Table> tables) {
            schema.tables = new ArrayList<>(tables);
            return this;
        }

        public Builder addTable(Table table) {
            schema.tables.add(table);
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            schema.metadata = new HashMap<>(metadata);
            return this;
        }

        public Builder addMetadata(String key, Object value) {
            schema.metadata.put(key, value);
            return this;
        }

        public Schema build() {
            return schema;
        }
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCatalog() {
        return catalog;
    }

    public void setCatalog(String catalog) {
        this.catalog = catalog;
    }

    public List<Table> getTables() {
        return tables;
    }

    public void setTables(List<Table> tables) {
        this.tables = tables;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    // Helper methods
    @JsonIgnore
    public Table getTable(String tableName) {
        return tables.stream()
                .filter(t -> t.getName().equalsIgnoreCase(tableName))
                .findFirst()
                .orElse(null);
    }

    @JsonIgnore
    public boolean hasTable(String tableName) {
        return getTable(tableName) != null;
    }

    @JsonIgnore
    public List<String> getTableNames() {
        return tables.stream()
                .map(Table::getName)
                .sorted()
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public int getTableCount() {
        return tables.size();
    }

    @JsonIgnore
    public int getTotalColumnCount() {
        return tables.stream()
                .mapToInt(t -> t.getColumns().size())
                .sum();
    }

    @JsonIgnore
    public String getFullName() {
        if (catalog != null && !catalog.isEmpty()) {
            return catalog + "." + name;
        }
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Schema schema = (Schema) o;
        return Objects.equals(name, schema.name) &&
                Objects.equals(catalog, schema.catalog);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, catalog);
    }

    @Override
    public String toString() {
        return "Schema{" +
                "name='" + getFullName() + '\'' +
                ", tables=" + tables.size() +
                ", totalColumns=" + getTotalColumnCount() +
                '}';
    }
}
