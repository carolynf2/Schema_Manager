package com.schemamanager.core.comparator;

import com.schemamanager.core.model.Database;
import com.schemamanager.core.model.Schema;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents all differences between two database schemas.
 */
public class SchemaDifference {
    private Schema sourceSchema;
    private Schema targetSchema;
    private LocalDateTime comparisonTime;

    private List<TableDifference> tableDifferences;
    private Map<String, ChangeType> tableChanges;

    public SchemaDifference() {
        this.tableDifferences = new ArrayList<>();
        this.tableChanges = new HashMap<>();
        this.comparisonTime = LocalDateTime.now();
    }

    public SchemaDifference(Schema sourceSchema, Schema targetSchema) {
        this();
        this.sourceSchema = sourceSchema;
        this.targetSchema = targetSchema;
    }

    // Getters and setters
    public Schema getSourceSchema() {
        return sourceSchema;
    }

    public void setSourceSchema(Schema sourceSchema) {
        this.sourceSchema = sourceSchema;
    }

    public Schema getTargetSchema() {
        return targetSchema;
    }

    public void setTargetSchema(Schema targetSchema) {
        this.targetSchema = targetSchema;
    }

    public LocalDateTime getComparisonTime() {
        return comparisonTime;
    }

    public void setComparisonTime(LocalDateTime comparisonTime) {
        this.comparisonTime = comparisonTime;
    }

    public List<TableDifference> getTableDifferences() {
        return tableDifferences;
    }

    public void setTableDifferences(List<TableDifference> tableDifferences) {
        this.tableDifferences = tableDifferences;
    }

    public void addTableDifference(TableDifference difference) {
        this.tableDifferences.add(difference);
    }

    public Map<String, ChangeType> getTableChanges() {
        return tableChanges;
    }

    public void setTableChanges(Map<String, ChangeType> tableChanges) {
        this.tableChanges = tableChanges;
    }

    /**
     * Check if there are any differences.
     */
    public boolean hasDifferences() {
        return !tableDifferences.isEmpty() || !tableChanges.isEmpty();
    }

    /**
     * Check if schemas are identical.
     */
    public boolean isIdentical() {
        return !hasDifferences();
    }

    /**
     * Get tables that were added.
     */
    public List<TableDifference> getAddedTables() {
        return tableDifferences.stream()
                .filter(td -> td.getTableChangeType() == ChangeType.TABLE_ADDED)
                .toList();
    }

    /**
     * Get tables that were removed.
     */
    public List<TableDifference> getRemovedTables() {
        return tableDifferences.stream()
                .filter(td -> td.getTableChangeType() == ChangeType.TABLE_REMOVED)
                .toList();
    }

    /**
     * Get tables that were modified.
     */
    public List<TableDifference> getModifiedTables() {
        return tableDifferences.stream()
                .filter(td -> td.getTableChangeType() == ChangeType.TABLE_MODIFIED)
                .toList();
    }

    /**
     * Get total count of all changes across all tables.
     */
    public int getTotalChangeCount() {
        return tableDifferences.stream()
                .mapToInt(TableDifference::getChangeCount)
                .sum() + tableChanges.size();
    }

    /**
     * Get summary of changes.
     */
    public Map<ChangeType, Integer> getChangeSummary() {
        Map<ChangeType, Integer> summary = new HashMap<>();

        // Count table-level changes
        for (ChangeType changeType : tableChanges.values()) {
            summary.merge(changeType, 1, Integer::sum);
        }

        // Count column and other changes
        for (TableDifference tableDiff : tableDifferences) {
            for (ColumnDifference colDiff : tableDiff.getColumnDifferences()) {
                summary.merge(colDiff.getChangeType(), 1, Integer::sum);
            }

            if (tableDiff.getPrimaryKeyChangeType() != null) {
                summary.merge(tableDiff.getPrimaryKeyChangeType(), 1, Integer::sum);
            }

            for (ChangeType changeType : tableDiff.getForeignKeyChanges().values()) {
                summary.merge(changeType, 1, Integer::sum);
            }

            for (ChangeType changeType : tableDiff.getIndexChanges().values()) {
                summary.merge(changeType, 1, Integer::sum);
            }

            for (ChangeType changeType : tableDiff.getConstraintChanges().values()) {
                summary.merge(changeType, 1, Integer::sum);
            }
        }

        return summary;
    }

    /**
     * Get a summary string of the comparison.
     */
    public String getSummaryString() {
        if (isIdentical()) {
            return "Schemas are identical - no differences found.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Schema Comparison Summary:\n");
        sb.append(String.format("  Tables Added: %d\n", getAddedTables().size()));
        sb.append(String.format("  Tables Removed: %d\n", getRemovedTables().size()));
        sb.append(String.format("  Tables Modified: %d\n", getModifiedTables().size()));
        sb.append(String.format("  Total Changes: %d\n", getTotalChangeCount()));

        return sb.toString();
    }

    /**
     * Get changes sorted by severity.
     */
    public List<TableDifference> getTableDifferencesBySeverity() {
        return tableDifferences.stream()
                .sorted((td1, td2) -> {
                    int severity1 = td1.getTableChangeType().getSeverity();
                    int severity2 = td2.getTableChangeType().getSeverity();
                    return Integer.compare(severity2, severity1); // Descending order
                })
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return "SchemaDifference{" +
                "source='" + (sourceSchema != null ? sourceSchema.getName() : "null") + '\'' +
                ", target='" + (targetSchema != null ? targetSchema.getName() : "null") + '\'' +
                ", tables=" + tableDifferences.size() +
                ", totalChanges=" + getTotalChangeCount() +
                ", comparedAt=" + comparisonTime +
                '}';
    }
}
