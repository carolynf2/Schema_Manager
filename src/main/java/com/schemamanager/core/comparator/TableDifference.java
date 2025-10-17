package com.schemamanager.core.comparator;

import com.schemamanager.core.model.*;

import java.util.*;

/**
 * Represents all differences found in a table between two schemas.
 */
public class TableDifference {
    private String tableName;
    private ChangeType tableChangeType;
    private Table sourceTable;
    private Table targetTable;

    // Column changes
    private List<ColumnDifference> columnDifferences;

    // Primary key changes
    private ChangeType primaryKeyChangeType;
    private PrimaryKey sourcePrimaryKey;
    private PrimaryKey targetPrimaryKey;

    // Foreign key changes
    private Map<String, ChangeType> foreignKeyChanges;
    private List<ForeignKey> addedForeignKeys;
    private List<ForeignKey> removedForeignKeys;
    private List<ForeignKey> modifiedForeignKeys;

    // Index changes
    private Map<String, ChangeType> indexChanges;
    private List<Index> addedIndexes;
    private List<Index> removedIndexes;
    private List<Index> modifiedIndexes;

    // Constraint changes
    private Map<String, ChangeType> constraintChanges;
    private List<Constraint> addedConstraints;
    private List<Constraint> removedConstraints;

    public TableDifference() {
        this.columnDifferences = new ArrayList<>();
        this.foreignKeyChanges = new HashMap<>();
        this.addedForeignKeys = new ArrayList<>();
        this.removedForeignKeys = new ArrayList<>();
        this.modifiedForeignKeys = new ArrayList<>();
        this.indexChanges = new HashMap<>();
        this.addedIndexes = new ArrayList<>();
        this.removedIndexes = new ArrayList<>();
        this.modifiedIndexes = new ArrayList<>();
        this.constraintChanges = new HashMap<>();
        this.addedConstraints = new ArrayList<>();
        this.removedConstraints = new ArrayList<>();
    }

    public TableDifference(String tableName, ChangeType tableChangeType) {
        this();
        this.tableName = tableName;
        this.tableChangeType = tableChangeType;
    }

    // Getters and setters
    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public ChangeType getTableChangeType() {
        return tableChangeType;
    }

    public void setTableChangeType(ChangeType tableChangeType) {
        this.tableChangeType = tableChangeType;
    }

    public Table getSourceTable() {
        return sourceTable;
    }

    public void setSourceTable(Table sourceTable) {
        this.sourceTable = sourceTable;
    }

    public Table getTargetTable() {
        return targetTable;
    }

    public void setTargetTable(Table targetTable) {
        this.targetTable = targetTable;
    }

    public List<ColumnDifference> getColumnDifferences() {
        return columnDifferences;
    }

    public void setColumnDifferences(List<ColumnDifference> columnDifferences) {
        this.columnDifferences = columnDifferences;
    }

    public void addColumnDifference(ColumnDifference difference) {
        this.columnDifferences.add(difference);
    }

    public ChangeType getPrimaryKeyChangeType() {
        return primaryKeyChangeType;
    }

    public void setPrimaryKeyChangeType(ChangeType primaryKeyChangeType) {
        this.primaryKeyChangeType = primaryKeyChangeType;
    }

    public PrimaryKey getSourcePrimaryKey() {
        return sourcePrimaryKey;
    }

    public void setSourcePrimaryKey(PrimaryKey sourcePrimaryKey) {
        this.sourcePrimaryKey = sourcePrimaryKey;
    }

    public PrimaryKey getTargetPrimaryKey() {
        return targetPrimaryKey;
    }

    public void setTargetPrimaryKey(PrimaryKey targetPrimaryKey) {
        this.targetPrimaryKey = targetPrimaryKey;
    }

    public Map<String, ChangeType> getForeignKeyChanges() {
        return foreignKeyChanges;
    }

    public void setForeignKeyChanges(Map<String, ChangeType> foreignKeyChanges) {
        this.foreignKeyChanges = foreignKeyChanges;
    }

    public List<ForeignKey> getAddedForeignKeys() {
        return addedForeignKeys;
    }

    public void setAddedForeignKeys(List<ForeignKey> addedForeignKeys) {
        this.addedForeignKeys = addedForeignKeys;
    }

    public List<ForeignKey> getRemovedForeignKeys() {
        return removedForeignKeys;
    }

    public void setRemovedForeignKeys(List<ForeignKey> removedForeignKeys) {
        this.removedForeignKeys = removedForeignKeys;
    }

    public List<ForeignKey> getModifiedForeignKeys() {
        return modifiedForeignKeys;
    }

    public void setModifiedForeignKeys(List<ForeignKey> modifiedForeignKeys) {
        this.modifiedForeignKeys = modifiedForeignKeys;
    }

    public Map<String, ChangeType> getIndexChanges() {
        return indexChanges;
    }

    public void setIndexChanges(Map<String, ChangeType> indexChanges) {
        this.indexChanges = indexChanges;
    }

    public List<Index> getAddedIndexes() {
        return addedIndexes;
    }

    public void setAddedIndexes(List<Index> addedIndexes) {
        this.addedIndexes = addedIndexes;
    }

    public List<Index> getRemovedIndexes() {
        return removedIndexes;
    }

    public void setRemovedIndexes(List<Index> removedIndexes) {
        this.removedIndexes = removedIndexes;
    }

    public List<Index> getModifiedIndexes() {
        return modifiedIndexes;
    }

    public void setModifiedIndexes(List<Index> modifiedIndexes) {
        this.modifiedIndexes = modifiedIndexes;
    }

    public Map<String, ChangeType> getConstraintChanges() {
        return constraintChanges;
    }

    public void setConstraintChanges(Map<String, ChangeType> constraintChanges) {
        this.constraintChanges = constraintChanges;
    }

    public List<Constraint> getAddedConstraints() {
        return addedConstraints;
    }

    public void setAddedConstraints(List<Constraint> addedConstraints) {
        this.addedConstraints = addedConstraints;
    }

    public List<Constraint> getRemovedConstraints() {
        return removedConstraints;
    }

    public void setRemovedConstraints(List<Constraint> removedConstraints) {
        this.removedConstraints = removedConstraints;
    }

    /**
     * Check if there are any differences.
     */
    public boolean hasDifferences() {
        return !columnDifferences.isEmpty() ||
               primaryKeyChangeType != null ||
               !foreignKeyChanges.isEmpty() ||
               !indexChanges.isEmpty() ||
               !constraintChanges.isEmpty();
    }

    /**
     * Get total count of changes.
     */
    public int getChangeCount() {
        return columnDifferences.size() +
               (primaryKeyChangeType != null ? 1 : 0) +
               foreignKeyChanges.size() +
               indexChanges.size() +
               constraintChanges.size();
    }

    /**
     * Get columns that were added.
     */
    public List<ColumnDifference> getAddedColumns() {
        return columnDifferences.stream()
                .filter(cd -> cd.getChangeType() == ChangeType.COLUMN_ADDED)
                .toList();
    }

    /**
     * Get columns that were removed.
     */
    public List<ColumnDifference> getRemovedColumns() {
        return columnDifferences.stream()
                .filter(cd -> cd.getChangeType() == ChangeType.COLUMN_REMOVED)
                .toList();
    }

    /**
     * Get columns that were modified.
     */
    public List<ColumnDifference> getModifiedColumns() {
        return columnDifferences.stream()
                .filter(cd -> cd.getChangeType().isModification())
                .toList();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("TableDifference{");
        sb.append("table='").append(tableName).append('\'');
        sb.append(", change=").append(tableChangeType);
        sb.append(", totalChanges=").append(getChangeCount());
        sb.append('}');
        return sb.toString();
    }
}
