package com.schemamanager.core.comparator;

import com.schemamanager.core.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Compares two database schemas and identifies differences.
 */
public class SchemaComparator {
    private static final Logger logger = LoggerFactory.getLogger(SchemaComparator.class);

    private final ComparisonOptions options;

    public SchemaComparator() {
        this(new ComparisonOptions());
    }

    public SchemaComparator(ComparisonOptions options) {
        this.options = options;
    }

    /**
     * Compare two schemas and return the differences.
     */
    public SchemaDifference compare(Schema source, Schema target) {
        logger.info("Comparing schemas: {} -> {}", source.getName(), target.getName());

        SchemaDifference difference = new SchemaDifference(source, target);

        // Get table names from both schemas
        Map<String, Table> sourceTables = source.getTables().stream()
                .collect(Collectors.toMap(t -> normalizeIdentifier(t.getName()), t -> t));

        Map<String, Table> targetTables = target.getTables().stream()
                .collect(Collectors.toMap(t -> normalizeIdentifier(t.getName()), t -> t));

        // Find added tables (in target but not in source)
        for (String tableName : targetTables.keySet()) {
            if (!sourceTables.containsKey(tableName)) {
                TableDifference tableDiff = new TableDifference(
                        targetTables.get(tableName).getName(),
                        ChangeType.TABLE_ADDED);
                tableDiff.setTargetTable(targetTables.get(tableName));
                difference.addTableDifference(tableDiff);
                difference.getTableChanges().put(tableName, ChangeType.TABLE_ADDED);
                logger.debug("Table added: {}", tableName);
            }
        }

        // Find removed tables (in source but not in target)
        for (String tableName : sourceTables.keySet()) {
            if (!targetTables.containsKey(tableName)) {
                TableDifference tableDiff = new TableDifference(
                        sourceTables.get(tableName).getName(),
                        ChangeType.TABLE_REMOVED);
                tableDiff.setSourceTable(sourceTables.get(tableName));
                difference.addTableDifference(tableDiff);
                difference.getTableChanges().put(tableName, ChangeType.TABLE_REMOVED);
                logger.debug("Table removed: {}", tableName);
            }
        }

        // Find modified tables (in both schemas)
        for (String tableName : sourceTables.keySet()) {
            if (targetTables.containsKey(tableName)) {
                Table sourceTable = sourceTables.get(tableName);
                Table targetTable = targetTables.get(tableName);

                TableDifference tableDiff = compareTables(sourceTable, targetTable);
                if (tableDiff.hasDifferences()) {
                    tableDiff.setTableChangeType(ChangeType.TABLE_MODIFIED);
                    difference.addTableDifference(tableDiff);
                    difference.getTableChanges().put(tableName, ChangeType.TABLE_MODIFIED);
                    logger.debug("Table modified: {} ({} changes)",
                               tableName, tableDiff.getChangeCount());
                }
            }
        }

        logger.info("Comparison complete. Total changes: {}", difference.getTotalChangeCount());
        return difference;
    }

    /**
     * Compare two tables and return the differences.
     */
    public TableDifference compareTables(Table source, Table target) {
        TableDifference difference = new TableDifference();
        difference.setTableName(source.getName());
        difference.setSourceTable(source);
        difference.setTargetTable(target);

        // Compare columns
        compareColumns(source, target, difference);

        // Compare primary keys
        comparePrimaryKeys(source.getPrimaryKey(), target.getPrimaryKey(), difference);

        // Compare foreign keys
        compareForeignKeys(source.getForeignKeys(), target.getForeignKeys(), difference);

        // Compare indexes
        compareIndexes(source.getIndexes(), target.getIndexes(), difference);

        // Compare constraints
        compareConstraints(source.getConstraints(), target.getConstraints(), difference);

        return difference;
    }

    /**
     * Compare columns between two tables.
     */
    private void compareColumns(Table source, Table target, TableDifference tableDiff) {
        Map<String, Column> sourceColumns = source.getColumns().stream()
                .collect(Collectors.toMap(c -> normalizeIdentifier(c.getName()), c -> c));

        Map<String, Column> targetColumns = target.getColumns().stream()
                .collect(Collectors.toMap(c -> normalizeIdentifier(c.getName()), c -> c));

        // Find added columns
        for (String colName : targetColumns.keySet()) {
            if (!sourceColumns.containsKey(colName)) {
                Column targetColumn = targetColumns.get(colName);
                ColumnDifference colDiff = ColumnDifference.builder()
                        .columnName(targetColumn.getName())
                        .changeType(ChangeType.COLUMN_ADDED)
                        .targetColumn(targetColumn)
                        .build();
                tableDiff.addColumnDifference(colDiff);
            }
        }

        // Find removed columns
        for (String colName : sourceColumns.keySet()) {
            if (!targetColumns.containsKey(colName)) {
                Column sourceColumn = sourceColumns.get(colName);
                ColumnDifference colDiff = ColumnDifference.builder()
                        .columnName(sourceColumn.getName())
                        .changeType(ChangeType.COLUMN_REMOVED)
                        .sourceColumn(sourceColumn)
                        .build();
                tableDiff.addColumnDifference(colDiff);
            }
        }

        // Find modified columns
        for (String colName : sourceColumns.keySet()) {
            if (targetColumns.containsKey(colName)) {
                Column sourceColumn = sourceColumns.get(colName);
                Column targetColumn = targetColumns.get(colName);

                ColumnDifference colDiff = compareColumnDetails(sourceColumn, targetColumn);
                if (colDiff != null && colDiff.hasDifferences()) {
                    tableDiff.addColumnDifference(colDiff);
                }
            }
        }
    }

    /**
     * Compare details of two columns.
     */
    private ColumnDifference compareColumnDetails(Column source, Column target) {
        ColumnDifference.Builder builder = ColumnDifference.builder()
                .columnName(source.getName())
                .sourceColumn(source)
                .targetColumn(target);

        List<String> differences = new ArrayList<>();
        ChangeType changeType = ChangeType.COLUMN_MODIFIED;

        // Compare data type
        if (!Objects.equals(source.getType(), target.getType()) ||
            !Objects.equals(source.getTypeName(), target.getTypeName())) {
            differences.add(String.format("Type changed: %s -> %s",
                    source.getFullTypeName(), target.getFullTypeName()));
            changeType = ChangeType.COLUMN_TYPE_CHANGED;
        }

        // Compare size
        if (!Objects.equals(source.getSize(), target.getSize())) {
            differences.add(String.format("Size changed: %s -> %s",
                    source.getSize(), target.getSize()));
        }

        // Compare decimal digits
        if (!Objects.equals(source.getDecimalDigits(), target.getDecimalDigits())) {
            differences.add(String.format("Decimal digits changed: %s -> %s",
                    source.getDecimalDigits(), target.getDecimalDigits()));
        }

        // Compare nullability
        if (source.isNullable() != target.isNullable()) {
            differences.add(String.format("Nullability changed: %s -> %s",
                    source.isNullable() ? "NULL" : "NOT NULL",
                    target.isNullable() ? "NULL" : "NOT NULL"));
            if (changeType == ChangeType.COLUMN_MODIFIED) {
                changeType = ChangeType.COLUMN_NULLABILITY_CHANGED;
            }
        }

        // Compare default value
        if (!Objects.equals(source.getDefaultValue(), target.getDefaultValue())) {
            differences.add(String.format("Default value changed: %s -> %s",
                    source.getDefaultValue(), target.getDefaultValue()));
            if (changeType == ChangeType.COLUMN_MODIFIED) {
                changeType = ChangeType.COLUMN_DEFAULT_CHANGED;
            }
        }

        // Compare auto-increment
        if (source.isAutoIncrement() != target.isAutoIncrement()) {
            differences.add(String.format("Auto-increment changed: %s -> %s",
                    source.isAutoIncrement(), target.isAutoIncrement()));
            if (changeType == ChangeType.COLUMN_MODIFIED) {
                changeType = ChangeType.COLUMN_AUTO_INCREMENT_CHANGED;
            }
        }

        if (differences.isEmpty()) {
            return null; // No differences
        }

        return builder.changeType(changeType).differences(differences).build();
    }

    /**
     * Compare primary keys.
     */
    private void comparePrimaryKeys(PrimaryKey source, PrimaryKey target, TableDifference tableDiff) {
        if (source == null && target != null) {
            tableDiff.setPrimaryKeyChangeType(ChangeType.PRIMARY_KEY_ADDED);
            tableDiff.setTargetPrimaryKey(target);
        } else if (source != null && target == null) {
            tableDiff.setPrimaryKeyChangeType(ChangeType.PRIMARY_KEY_REMOVED);
            tableDiff.setSourcePrimaryKey(source);
        } else if (source != null && target != null) {
            // Compare column lists
            if (!source.getColumnNames().equals(target.getColumnNames())) {
                tableDiff.setPrimaryKeyChangeType(ChangeType.PRIMARY_KEY_MODIFIED);
                tableDiff.setSourcePrimaryKey(source);
                tableDiff.setTargetPrimaryKey(target);
            }
        }
    }

    /**
     * Compare foreign keys.
     */
    private void compareForeignKeys(List<ForeignKey> source, List<ForeignKey> target,
                                   TableDifference tableDiff) {
        Map<String, ForeignKey> sourceMap = source.stream()
                .collect(Collectors.toMap(fk -> normalizeIdentifier(fk.getName()), fk -> fk));

        Map<String, ForeignKey> targetMap = target.stream()
                .collect(Collectors.toMap(fk -> normalizeIdentifier(fk.getName()), fk -> fk));

        // Added foreign keys
        for (String fkName : targetMap.keySet()) {
            if (!sourceMap.containsKey(fkName)) {
                tableDiff.getAddedForeignKeys().add(targetMap.get(fkName));
                tableDiff.getForeignKeyChanges().put(fkName, ChangeType.FOREIGN_KEY_ADDED);
            }
        }

        // Removed foreign keys
        for (String fkName : sourceMap.keySet()) {
            if (!targetMap.containsKey(fkName)) {
                tableDiff.getRemovedForeignKeys().add(sourceMap.get(fkName));
                tableDiff.getForeignKeyChanges().put(fkName, ChangeType.FOREIGN_KEY_REMOVED);
            }
        }

        // Modified foreign keys
        for (String fkName : sourceMap.keySet()) {
            if (targetMap.containsKey(fkName)) {
                ForeignKey sourceFk = sourceMap.get(fkName);
                ForeignKey targetFk = targetMap.get(fkName);

                if (!sourceFk.equals(targetFk)) {
                    tableDiff.getModifiedForeignKeys().add(targetFk);
                    tableDiff.getForeignKeyChanges().put(fkName, ChangeType.FOREIGN_KEY_MODIFIED);
                }
            }
        }
    }

    /**
     * Compare indexes.
     */
    private void compareIndexes(List<Index> source, List<Index> target, TableDifference tableDiff) {
        Map<String, Index> sourceMap = source.stream()
                .collect(Collectors.toMap(idx -> normalizeIdentifier(idx.getName()), idx -> idx));

        Map<String, Index> targetMap = target.stream()
                .collect(Collectors.toMap(idx -> normalizeIdentifier(idx.getName()), idx -> idx));

        // Added indexes
        for (String idxName : targetMap.keySet()) {
            if (!sourceMap.containsKey(idxName)) {
                tableDiff.getAddedIndexes().add(targetMap.get(idxName));
                tableDiff.getIndexChanges().put(idxName, ChangeType.INDEX_ADDED);
            }
        }

        // Removed indexes
        for (String idxName : sourceMap.keySet()) {
            if (!targetMap.containsKey(idxName)) {
                tableDiff.getRemovedIndexes().add(sourceMap.get(idxName));
                tableDiff.getIndexChanges().put(idxName, ChangeType.INDEX_REMOVED);
            }
        }

        // Modified indexes
        for (String idxName : sourceMap.keySet()) {
            if (targetMap.containsKey(idxName)) {
                Index sourceIdx = sourceMap.get(idxName);
                Index targetIdx = targetMap.get(idxName);

                if (!sourceIdx.equals(targetIdx)) {
                    tableDiff.getModifiedIndexes().add(targetIdx);
                    tableDiff.getIndexChanges().put(idxName, ChangeType.INDEX_MODIFIED);
                }
            }
        }
    }

    /**
     * Compare constraints.
     */
    private void compareConstraints(List<Constraint> source, List<Constraint> target,
                                   TableDifference tableDiff) {
        Map<String, Constraint> sourceMap = source.stream()
                .collect(Collectors.toMap(c -> normalizeIdentifier(c.getName()), c -> c));

        Map<String, Constraint> targetMap = target.stream()
                .collect(Collectors.toMap(c -> normalizeIdentifier(c.getName()), c -> c));

        // Added constraints
        for (String cName : targetMap.keySet()) {
            if (!sourceMap.containsKey(cName)) {
                tableDiff.getAddedConstraints().add(targetMap.get(cName));
                tableDiff.getConstraintChanges().put(cName, ChangeType.CONSTRAINT_ADDED);
            }
        }

        // Removed constraints
        for (String cName : sourceMap.keySet()) {
            if (!targetMap.containsKey(cName)) {
                tableDiff.getRemovedConstraints().add(sourceMap.get(cName));
                tableDiff.getConstraintChanges().put(cName, ChangeType.CONSTRAINT_REMOVED);
            }
        }
    }

    /**
     * Normalize identifier for case-insensitive comparison if option is set.
     */
    private String normalizeIdentifier(String identifier) {
        if (identifier == null) {
            return null;
        }
        return options.isCaseInsensitive() ? identifier.toLowerCase() : identifier;
    }

    /**
     * Options for schema comparison.
     */
    public static class ComparisonOptions {
        private boolean caseInsensitive = true;
        private boolean ignoreComments = true;
        private boolean ignoreIndexes = false;
        private boolean ignoreConstraints = false;

        public boolean isCaseInsensitive() {
            return caseInsensitive;
        }

        public void setCaseInsensitive(boolean caseInsensitive) {
            this.caseInsensitive = caseInsensitive;
        }

        public boolean isIgnoreComments() {
            return ignoreComments;
        }

        public void setIgnoreComments(boolean ignoreComments) {
            this.ignoreComments = ignoreComments;
        }

        public boolean isIgnoreIndexes() {
            return ignoreIndexes;
        }

        public void setIgnoreIndexes(boolean ignoreIndexes) {
            this.ignoreIndexes = ignoreIndexes;
        }

        public boolean isIgnoreConstraints() {
            return ignoreConstraints;
        }

        public void setIgnoreConstraints(boolean ignoreConstraints) {
            this.ignoreConstraints = ignoreConstraints;
        }
    }
}
