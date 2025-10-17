package com.schemamanager.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a database table with all its metadata.
 */
public class Table {
    private String name;
    private String catalog;
    private String schema;
    private String type; // TABLE, VIEW, etc.
    private String remarks;
    private List<Column> columns;
    private PrimaryKey primaryKey;
    private List<ForeignKey> foreignKeys;
    private List<Index> indexes;
    private List<Constraint> constraints;

    public Table() {
        this.columns = new ArrayList<>();
        this.foreignKeys = new ArrayList<>();
        this.indexes = new ArrayList<>();
        this.constraints = new ArrayList<>();
    }

    public Table(String name) {
        this();
        this.name = name;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Table table = new Table();

        public Builder name(String name) {
            table.name = name;
            return this;
        }

        public Builder catalog(String catalog) {
            table.catalog = catalog;
            return this;
        }

        public Builder schema(String schema) {
            table.schema = schema;
            return this;
        }

        public Builder type(String type) {
            table.type = type;
            return this;
        }

        public Builder remarks(String remarks) {
            table.remarks = remarks;
            return this;
        }

        public Builder columns(List<Column> columns) {
            table.columns = new ArrayList<>(columns);
            return this;
        }

        public Builder addColumn(Column column) {
            table.columns.add(column);
            return this;
        }

        public Builder primaryKey(PrimaryKey primaryKey) {
            table.primaryKey = primaryKey;
            return this;
        }

        public Builder foreignKeys(List<ForeignKey> foreignKeys) {
            table.foreignKeys = new ArrayList<>(foreignKeys);
            return this;
        }

        public Builder addForeignKey(ForeignKey foreignKey) {
            table.foreignKeys.add(foreignKey);
            return this;
        }

        public Builder indexes(List<Index> indexes) {
            table.indexes = new ArrayList<>(indexes);
            return this;
        }

        public Builder addIndex(Index index) {
            table.indexes.add(index);
            return this;
        }

        public Builder constraints(List<Constraint> constraints) {
            table.constraints = new ArrayList<>(constraints);
            return this;
        }

        public Builder addConstraint(Constraint constraint) {
            table.constraints.add(constraint);
            return this;
        }

        public Table build() {
            return table;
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

    public String getSchema() {
        return schema;
    }

    public void setSchema(String schema) {
        this.schema = schema;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public List<Column> getColumns() {
        return columns;
    }

    public void setColumns(List<Column> columns) {
        this.columns = columns;
    }

    public PrimaryKey getPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(PrimaryKey primaryKey) {
        this.primaryKey = primaryKey;
    }

    public List<ForeignKey> getForeignKeys() {
        return foreignKeys;
    }

    public void setForeignKeys(List<ForeignKey> foreignKeys) {
        this.foreignKeys = foreignKeys;
    }

    public List<Index> getIndexes() {
        return indexes;
    }

    public void setIndexes(List<Index> indexes) {
        this.indexes = indexes;
    }

    public List<Constraint> getConstraints() {
        return constraints;
    }

    public void setConstraints(List<Constraint> constraints) {
        this.constraints = constraints;
    }

    // Helper methods
    @JsonIgnore
    public Column getColumn(String columnName) {
        return columns.stream()
                .filter(c -> c.getName().equalsIgnoreCase(columnName))
                .findFirst()
                .orElse(null);
    }

    @JsonIgnore
    public boolean hasColumn(String columnName) {
        return getColumn(columnName) != null;
    }

    @JsonIgnore
    public List<String> getColumnNames() {
        return columns.stream()
                .map(Column::getName)
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        if (catalog != null && !catalog.isEmpty()) {
            sb.append(catalog).append(".");
        }
        if (schema != null && !schema.isEmpty()) {
            sb.append(schema).append(".");
        }
        sb.append(name);
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Table table = (Table) o;
        return Objects.equals(name, table.name) &&
                Objects.equals(catalog, table.catalog) &&
                Objects.equals(schema, table.schema);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, catalog, schema);
    }

    @Override
    public String toString() {
        return "Table{" +
                "name='" + getFullName() + '\'' +
                ", type='" + type + '\'' +
                ", columns=" + columns.size() +
                ", primaryKey=" + (primaryKey != null) +
                ", foreignKeys=" + foreignKeys.size() +
                ", indexes=" + indexes.size() +
                '}';
    }
}
