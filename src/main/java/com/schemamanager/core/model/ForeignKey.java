package com.schemamanager.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a foreign key constraint between tables.
 */
public class ForeignKey {
    private String name;
    private String tableName;
    private List<String> columnNames;
    private String referencedTableName;
    private List<String> referencedColumnNames;
    private ReferentialAction updateRule;
    private ReferentialAction deleteRule;

    public enum ReferentialAction {
        CASCADE,
        RESTRICT,
        SET_NULL,
        NO_ACTION,
        SET_DEFAULT
    }

    public ForeignKey() {
        this.columnNames = new ArrayList<>();
        this.referencedColumnNames = new ArrayList<>();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ForeignKey foreignKey = new ForeignKey();

        public Builder name(String name) {
            foreignKey.name = name;
            return this;
        }

        public Builder tableName(String tableName) {
            foreignKey.tableName = tableName;
            return this;
        }

        public Builder columnNames(List<String> columnNames) {
            foreignKey.columnNames = new ArrayList<>(columnNames);
            return this;
        }

        public Builder addColumn(String columnName) {
            foreignKey.columnNames.add(columnName);
            return this;
        }

        public Builder referencedTableName(String referencedTableName) {
            foreignKey.referencedTableName = referencedTableName;
            return this;
        }

        public Builder referencedColumnNames(List<String> referencedColumnNames) {
            foreignKey.referencedColumnNames = new ArrayList<>(referencedColumnNames);
            return this;
        }

        public Builder addReferencedColumn(String columnName) {
            foreignKey.referencedColumnNames.add(columnName);
            return this;
        }

        public Builder updateRule(ReferentialAction updateRule) {
            foreignKey.updateRule = updateRule;
            return this;
        }

        public Builder deleteRule(ReferentialAction deleteRule) {
            foreignKey.deleteRule = deleteRule;
            return this;
        }

        public ForeignKey build() {
            return foreignKey;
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

    public String getReferencedTableName() {
        return referencedTableName;
    }

    public void setReferencedTableName(String referencedTableName) {
        this.referencedTableName = referencedTableName;
    }

    public List<String> getReferencedColumnNames() {
        return referencedColumnNames;
    }

    public void setReferencedColumnNames(List<String> referencedColumnNames) {
        this.referencedColumnNames = referencedColumnNames;
    }

    public ReferentialAction getUpdateRule() {
        return updateRule;
    }

    public void setUpdateRule(ReferentialAction updateRule) {
        this.updateRule = updateRule;
    }

    public ReferentialAction getDeleteRule() {
        return deleteRule;
    }

    public void setDeleteRule(ReferentialAction deleteRule) {
        this.deleteRule = deleteRule;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ForeignKey that = (ForeignKey) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(tableName, that.tableName) &&
                Objects.equals(columnNames, that.columnNames) &&
                Objects.equals(referencedTableName, that.referencedTableName) &&
                Objects.equals(referencedColumnNames, that.referencedColumnNames) &&
                updateRule == that.updateRule &&
                deleteRule == that.deleteRule;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, tableName, columnNames, referencedTableName,
                           referencedColumnNames, updateRule, deleteRule);
    }

    @Override
    public String toString() {
        return "ForeignKey{" +
                "name='" + name + '\'' +
                ", columns=" + columnNames +
                " -> " + referencedTableName + "(" + referencedColumnNames + ")" +
                ", onUpdate=" + updateRule +
                ", onDelete=" + deleteRule +
                '}';
    }
}
