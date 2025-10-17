package com.schemamanager.core.comparator;

import com.schemamanager.core.model.Column;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents differences found in a column between two schemas.
 */
public class ColumnDifference {
    private String columnName;
    private ChangeType changeType;
    private Column sourceColumn;
    private Column targetColumn;
    private List<String> differences;

    public ColumnDifference() {
        this.differences = new ArrayList<>();
    }

    public ColumnDifference(String columnName, ChangeType changeType) {
        this();
        this.columnName = columnName;
        this.changeType = changeType;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ColumnDifference diff = new ColumnDifference();

        public Builder columnName(String columnName) {
            diff.columnName = columnName;
            return this;
        }

        public Builder changeType(ChangeType changeType) {
            diff.changeType = changeType;
            return this;
        }

        public Builder sourceColumn(Column sourceColumn) {
            diff.sourceColumn = sourceColumn;
            return this;
        }

        public Builder targetColumn(Column targetColumn) {
            diff.targetColumn = targetColumn;
            return this;
        }

        public Builder addDifference(String difference) {
            diff.differences.add(difference);
            return this;
        }

        public Builder differences(List<String> differences) {
            diff.differences = new ArrayList<>(differences);
            return this;
        }

        public ColumnDifference build() {
            return diff;
        }
    }

    // Getters and setters
    public String getColumnName() {
        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public ChangeType getChangeType() {
        return changeType;
    }

    public void setChangeType(ChangeType changeType) {
        this.changeType = changeType;
    }

    public Column getSourceColumn() {
        return sourceColumn;
    }

    public void setSourceColumn(Column sourceColumn) {
        this.sourceColumn = sourceColumn;
    }

    public Column getTargetColumn() {
        return targetColumn;
    }

    public void setTargetColumn(Column targetColumn) {
        this.targetColumn = targetColumn;
    }

    public List<String> getDifferences() {
        return differences;
    }

    public void setDifferences(List<String> differences) {
        this.differences = differences;
    }

    public void addDifference(String difference) {
        this.differences.add(difference);
    }

    /**
     * Check if there are any differences.
     */
    public boolean hasDifferences() {
        return !differences.isEmpty() || changeType != ChangeType.COLUMN_MODIFIED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ColumnDifference that = (ColumnDifference) o;
        return Objects.equals(columnName, that.columnName) &&
               changeType == that.changeType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(columnName, changeType);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ColumnDifference{");
        sb.append("column='").append(columnName).append('\'');
        sb.append(", change=").append(changeType);
        if (!differences.isEmpty()) {
            sb.append(", details=").append(differences);
        }
        sb.append('}');
        return sb.toString();
    }
}
