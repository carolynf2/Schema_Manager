package com.schemamanager.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a database index.
 */
public class Index {
    private String name;
    private String tableName;
    private List<String> columnNames;
    private boolean unique;
    private IndexType type;

    public enum IndexType {
        BTREE,
        HASH,
        FULLTEXT,
        SPATIAL,
        OTHER
    }

    public Index() {
        this.columnNames = new ArrayList<>();
        this.type = IndexType.BTREE; // Default
    }

    public Index(String name, String tableName, boolean unique) {
        this();
        this.name = name;
        this.tableName = tableName;
        this.unique = unique;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Index index = new Index();

        public Builder name(String name) {
            index.name = name;
            return this;
        }

        public Builder tableName(String tableName) {
            index.tableName = tableName;
            return this;
        }

        public Builder columnNames(List<String> columnNames) {
            index.columnNames = new ArrayList<>(columnNames);
            return this;
        }

        public Builder addColumn(String columnName) {
            index.columnNames.add(columnName);
            return this;
        }

        public Builder unique(boolean unique) {
            index.unique = unique;
            return this;
        }

        public Builder type(IndexType type) {
            index.type = type;
            return this;
        }

        public Index build() {
            return index;
        }
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }

    public void setColumnNames(List<String> columnNames) {
        this.columnNames = columnNames;
    }

    public boolean isUnique() {
        return unique;
    }

    public void setUnique(boolean unique) {
        this.unique = unique;
    }

    public IndexType getType() {
        return type;
    }

    public void setType(IndexType type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Index index = (Index) o;
        return unique == index.unique &&
                Objects.equals(name, index.name) &&
                Objects.equals(tableName, index.tableName) &&
                Objects.equals(columnNames, index.columnNames) &&
                type == index.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, tableName, columnNames, unique, type);
    }

    @Override
    public String toString() {
        return "Index{" +
                "name='" + name + '\'' +
                ", columns=" + columnNames +
                ", unique=" + unique +
                ", type=" + type +
                '}';
    }
}
