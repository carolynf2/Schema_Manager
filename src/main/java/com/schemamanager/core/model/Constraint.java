package com.schemamanager.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a database constraint (CHECK, UNIQUE, etc.).
 */
public class Constraint {
    private String name;
    private String tableName;
    private ConstraintType type;
    private List<String> columnNames;
    private String checkClause;

    public enum ConstraintType {
        CHECK,
        UNIQUE,
        NOT_NULL,
        DEFAULT,
        OTHER
    }

    public Constraint() {
        this.columnNames = new ArrayList<>();
    }

    public Constraint(String name, ConstraintType type) {
        this();
        this.name = name;
        this.type = type;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Constraint constraint = new Constraint();

        public Builder name(String name) {
            constraint.name = name;
            return this;
        }

        public Builder tableName(String tableName) {
            constraint.tableName = tableName;
            return this;
        }

        public Builder type(ConstraintType type) {
            constraint.type = type;
            return this;
        }

        public Builder columnNames(List<String> columnNames) {
            constraint.columnNames = new ArrayList<>(columnNames);
            return this;
        }

        public Builder addColumn(String columnName) {
            constraint.columnNames.add(columnName);
            return this;
        }

        public Builder checkClause(String checkClause) {
            constraint.checkClause = checkClause;
            return this;
        }

        public Constraint build() {
            return constraint;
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

    public ConstraintType getType() {
        return type;
    }

    public void setType(ConstraintType type) {
        this.type = type;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }

    public void setColumnNames(List<String> columnNames) {
        this.columnNames = columnNames;
    }

    public String getCheckClause() {
        return checkClause;
    }

    public void setCheckClause(String checkClause) {
        this.checkClause = checkClause;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Constraint that = (Constraint) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(tableName, that.tableName) &&
                type == that.type &&
                Objects.equals(columnNames, that.columnNames) &&
                Objects.equals(checkClause, that.checkClause);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, tableName, type, columnNames, checkClause);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Constraint{");
        sb.append("name='").append(name).append('\'');
        sb.append(", type=").append(type);
        if (!columnNames.isEmpty()) {
            sb.append(", columns=").append(columnNames);
        }
        if (checkClause != null) {
            sb.append(", check='").append(checkClause).append('\'');
        }
        sb.append('}');
        return sb.toString();
    }
}
