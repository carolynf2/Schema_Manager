package com.schemamanager.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a primary key constraint on a table.
 */
public class PrimaryKey {
    private String name;
    private List<String> columnNames;

    public PrimaryKey() {
        this.columnNames = new ArrayList<>();
    }

    public PrimaryKey(String name, List<String> columnNames) {
        this.name = name;
        this.columnNames = new ArrayList<>(columnNames);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }

    public void setColumnNames(List<String> columnNames) {
        this.columnNames = columnNames;
    }

    public void addColumn(String columnName) {
        if (!columnNames.contains(columnName)) {
            columnNames.add(columnName);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PrimaryKey that = (PrimaryKey) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(columnNames, that.columnNames);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, columnNames);
    }

    @Override
    public String toString() {
        return "PrimaryKey{" +
                "name='" + name + '\'' +
                ", columns=" + columnNames +
                '}';
    }
}
