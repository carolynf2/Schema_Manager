package com.schemamanager.generator.migration;

import com.schemamanager.core.comparator.ChangeType;
import com.schemamanager.core.comparator.ColumnDifference;
import com.schemamanager.core.comparator.SchemaDifference;
import com.schemamanager.core.comparator.TableDifference;
import com.schemamanager.core.model.*;
import com.schemamanager.database.dialect.DatabaseDialect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates database migration scripts from schema differences.
 */
public class MigrationScriptGenerator {
    private static final Logger logger = LoggerFactory.getLogger(MigrationScriptGenerator.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final DatabaseDialect dialect;
    private final MigrationOptions options;

    public MigrationScriptGenerator(DatabaseDialect dialect) {
        this(dialect, MigrationOptions.defaults());
    }

    public MigrationScriptGenerator(DatabaseDialect dialect, MigrationOptions options) {
        this.dialect = dialect;
        this.options = options;
    }

    /**
     * Generate migration script from schema differences.
     */
    public MigrationScript generate(SchemaDifference difference) {
        logger.info("Generating migration script for {} changes", difference.getTotalChangeCount());

        if (difference.isIdentical()) {
            logger.info("Schemas are identical, no migration needed");
            return MigrationScript.builder()
                    .name("no_changes")
                    .description("No schema differences detected")
                    .changeCount(0)
                    .build();
        }

        List<String> forwardStatements = new ArrayList<>();
        List<String> rollbackStatements = new ArrayList<>();

        // Add header comments
        if (options.includeComments()) {
            forwardStatements.add(generateHeader("FORWARD MIGRATION", difference));
            rollbackStatements.add(generateHeader("ROLLBACK MIGRATION", difference));
        }

        // Start transaction if enabled
        if (options.useTransactions()) {
            forwardStatements.add(dialect.beginTransaction());
            rollbackStatements.add(dialect.beginTransaction());
        }

        // Generate migration statements in order
        // 1. Drop foreign keys (to avoid constraint violations)
        generateDropForeignKeys(difference, forwardStatements, rollbackStatements);

        // 2. Create new tables
        generateCreateTables(difference, forwardStatements, rollbackStatements);

        // 3. Modify existing tables (add/modify/drop columns)
        generateTableModifications(difference, forwardStatements, rollbackStatements);

        // 4. Drop removed tables
        generateDropTables(difference, forwardStatements, rollbackStatements);

        // 5. Add new foreign keys
        generateAddForeignKeys(difference, forwardStatements, rollbackStatements);

        // 6. Add/drop indexes
        generateIndexChanges(difference, forwardStatements, rollbackStatements);

        // Commit transaction if enabled
        if (options.useTransactions()) {
            forwardStatements.add(dialect.commitTransaction());
            rollbackStatements.add(dialect.commitTransaction());
        }

        // Generate migration name
        String migrationName = generateMigrationName(difference);
        String description = String.format("Migration with %d changes",
                difference.getTotalChangeCount());

        return MigrationScript.builder()
                .name(migrationName)
                .description(description)
                .forwardStatements(forwardStatements)
                .rollbackStatements(rollbackStatements)
                .changeCount(difference.getTotalChangeCount())
                .build();
    }

    /**
     * Generate header comment for migration script.
     */
    private String generateHeader(String title, SchemaDifference difference) {
        StringBuilder sb = new StringBuilder();
        sb.append("-- ============================================================\n");
        sb.append(String.format("-- %s\n", title));
        sb.append("-- ============================================================\n");
        sb.append(String.format("-- Generated: %s\n",
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
        sb.append(String.format("-- Source Schema: %s\n", difference.getSourceSchema().getFullName()));
        sb.append(String.format("-- Target Schema: %s\n", difference.getTargetSchema().getFullName()));
        sb.append(String.format("-- Total Changes: %d\n", difference.getTotalChangeCount()));
        sb.append(String.format("-- Breaking Changes: %d\n", difference.getBreakingChangeCount()));
        sb.append("-- ============================================================\n");
        return sb.toString();
    }

    /**
     * Generate migration name based on timestamp.
     */
    private String generateMigrationName(SchemaDifference difference) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String schemaName = difference.getTargetSchema().getName();
        return String.format("V%s__%s_migration", timestamp, schemaName);
    }

    /**
     * Generate statements to drop foreign keys that will be affected.
     */
    private void generateDropForeignKeys(SchemaDifference difference,
                                         List<String> forward,
                                         List<String> rollback) {
        for (TableDifference tableDiff : difference.getModifiedTables()) {
            Table targetTable = tableDiff.getTargetTable();

            // Drop removed foreign keys
            for (ForeignKey fk : tableDiff.getRemovedForeignKeys()) {
                forward.add(dialect.dropForeignKey(targetTable, fk));
                rollback.add(dialect.addForeignKey(targetTable, fk));
            }

            // Drop modified foreign keys (will be recreated later)
            for (ForeignKey fk : tableDiff.getModifiedForeignKeys()) {
                forward.add(dialect.dropForeignKey(targetTable, fk));
                // Rollback will restore original
                ForeignKey originalFk = findOriginalForeignKey(
                        tableDiff.getSourceTable(), fk.getName());
                if (originalFk != null) {
                    rollback.add(dialect.addForeignKey(targetTable, originalFk));
                }
            }
        }
    }

    /**
     * Generate statements to create new tables.
     */
    private void generateCreateTables(SchemaDifference difference,
                                      List<String> forward,
                                      List<String> rollback) {
        for (Table table : difference.getAddedTables()) {
            if (options.includeComments()) {
                forward.add(String.format("\n-- Create table: %s", table.getName()));
            }
            forward.add(dialect.createTable(table));

            // Rollback: drop the table
            if (options.includeComments()) {
                rollback.add(String.format("\n-- Drop table: %s", table.getName()));
            }
            rollback.add(dialect.dropTable(table));
        }
    }

    /**
     * Generate statements to modify existing tables.
     */
    private void generateTableModifications(SchemaDifference difference,
                                            List<String> forward,
                                            List<String> rollback) {
        for (TableDifference tableDiff : difference.getModifiedTables()) {
            Table sourceTable = tableDiff.getSourceTable();
            Table targetTable = tableDiff.getTargetTable();

            if (options.includeComments()) {
                forward.add(String.format("\n-- Modify table: %s", targetTable.getName()));
            }

            // Add new columns
            for (Column column : tableDiff.getAddedColumns()) {
                forward.add(dialect.addColumn(targetTable, column));
                rollback.add(dialect.dropColumn(targetTable, column));
            }

            // Modify existing columns
            for (ColumnDifference colDiff : tableDiff.getModifiedColumns()) {
                Column sourceCol = colDiff.getSourceColumn();
                Column targetCol = colDiff.getTargetColumn();

                forward.add(dialect.modifyColumn(targetTable, targetCol));
                rollback.add(dialect.modifyColumn(targetTable, sourceCol));
            }

            // Drop removed columns (potentially destructive!)
            if (!options.isPreventDataLoss()) {
                for (Column column : tableDiff.getRemovedColumns()) {
                    if (options.includeComments()) {
                        forward.add("-- WARNING: Dropping column will lose data!");
                    }
                    forward.add(dialect.dropColumn(targetTable, column));
                    rollback.add(dialect.addColumn(sourceTable, column));
                }
            } else if (!tableDiff.getRemovedColumns().isEmpty()) {
                forward.add("-- SKIPPED: Column drops prevented by preventDataLoss option");
                forward.add(String.format("-- Columns to drop: %s",
                        tableDiff.getRemovedColumns().stream()
                                .map(Column::getName)
                                .toList()));
            }

            // Modify primary key
            if (tableDiff.getChanges().stream()
                    .anyMatch(c -> c == ChangeType.PRIMARY_KEY_ADDED ||
                                   c == ChangeType.PRIMARY_KEY_REMOVED ||
                                   c == ChangeType.PRIMARY_KEY_MODIFIED)) {

                if (sourceTable.getPrimaryKey() != null) {
                    forward.add(dialect.dropPrimaryKey(targetTable, sourceTable.getPrimaryKey()));
                }
                if (targetTable.getPrimaryKey() != null) {
                    forward.add(dialect.addPrimaryKey(targetTable, targetTable.getPrimaryKey()));
                }

                // Rollback
                if (targetTable.getPrimaryKey() != null) {
                    rollback.add(dialect.dropPrimaryKey(sourceTable, targetTable.getPrimaryKey()));
                }
                if (sourceTable.getPrimaryKey() != null) {
                    rollback.add(dialect.addPrimaryKey(sourceTable, sourceTable.getPrimaryKey()));
                }
            }
        }
    }

    /**
     * Generate statements to drop removed tables.
     */
    private void generateDropTables(SchemaDifference difference,
                                    List<String> forward,
                                    List<String> rollback) {
        if (!options.isPreventDataLoss()) {
            for (Table table : difference.getRemovedTables()) {
                if (options.includeComments()) {
                    forward.add(String.format("\n-- WARNING: Dropping table %s will lose all data!",
                            table.getName()));
                }
                forward.add(dialect.dropTable(table));
                rollback.add(dialect.createTable(table));
            }
        } else if (!difference.getRemovedTables().isEmpty()) {
            forward.add("\n-- SKIPPED: Table drops prevented by preventDataLoss option");
            forward.add(String.format("-- Tables to drop: %s",
                    difference.getRemovedTables().stream()
                            .map(Table::getName)
                            .toList()));
        }
    }

    /**
     * Generate statements to add new foreign keys.
     */
    private void generateAddForeignKeys(SchemaDifference difference,
                                        List<String> forward,
                                        List<String> rollback) {
        for (TableDifference tableDiff : difference.getModifiedTables()) {
            Table targetTable = tableDiff.getTargetTable();

            // Add new foreign keys
            for (ForeignKey fk : tableDiff.getAddedForeignKeys()) {
                forward.add(dialect.addForeignKey(targetTable, fk));
                rollback.add(dialect.dropForeignKey(targetTable, fk));
            }

            // Add back modified foreign keys (with new definition)
            for (ForeignKey fk : tableDiff.getModifiedForeignKeys()) {
                ForeignKey newFk = findTargetForeignKey(targetTable, fk.getName());
                if (newFk != null) {
                    forward.add(dialect.addForeignKey(targetTable, newFk));
                    rollback.add(dialect.dropForeignKey(targetTable, newFk));
                }
            }
        }
    }

    /**
     * Generate statements to add/drop indexes.
     */
    private void generateIndexChanges(SchemaDifference difference,
                                      List<String> forward,
                                      List<String> rollback) {
        for (TableDifference tableDiff : difference.getModifiedTables()) {
            Table targetTable = tableDiff.getTargetTable();

            // Drop removed indexes
            for (Index index : tableDiff.getRemovedIndexes()) {
                forward.add(dialect.dropIndex(targetTable, index));
                rollback.add(dialect.createIndex(targetTable, index));
            }

            // Add new indexes
            for (Index index : tableDiff.getAddedIndexes()) {
                forward.add(dialect.createIndex(targetTable, index));
                rollback.add(dialect.dropIndex(targetTable, index));
            }
        }
    }

    /**
     * Find original foreign key in source table.
     */
    private ForeignKey findOriginalForeignKey(Table sourceTable, String fkName) {
        return sourceTable.getForeignKeys().stream()
                .filter(fk -> fk.getName().equals(fkName))
                .findFirst()
                .orElse(null);
    }

    /**
     * Find target foreign key in target table.
     */
    private ForeignKey findTargetForeignKey(Table targetTable, String fkName) {
        return targetTable.getForeignKeys().stream()
                .filter(fk -> fk.getName().equals(fkName))
                .findFirst()
                .orElse(null);
    }

    /**
     * Save migration script to file.
     */
    public void saveToFile(MigrationScript script, File file) throws IOException {
        logger.info("Saving migration script to: {}", file.getAbsolutePath());

        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            writer.write(script.getForwardScript());
            logger.debug("Successfully saved migration script: {}", file.getName());
        }
    }

    /**
     * Save both forward and rollback scripts to separate files.
     */
    public void saveBothScripts(MigrationScript script, File forwardFile, File rollbackFile)
            throws IOException {
        saveToFile(script, forwardFile);

        logger.info("Saving rollback script to: {}", rollbackFile.getAbsolutePath());
        try (FileWriter writer = new FileWriter(rollbackFile, StandardCharsets.UTF_8)) {
            writer.write(script.getRollbackScript());
            logger.debug("Successfully saved rollback script: {}", rollbackFile.getName());
        }
    }

    /**
     * Migration options configuration.
     */
    public static class MigrationOptions {
        private final boolean useTransactions;
        private final boolean includeComments;
        private final boolean preventDataLoss;

        private MigrationOptions(Builder builder) {
            this.useTransactions = builder.useTransactions;
            this.includeComments = builder.includeComments;
            this.preventDataLoss = builder.preventDataLoss;
        }

        public static MigrationOptions defaults() {
            return builder().build();
        }

        public static Builder builder() {
            return new Builder();
        }

        public boolean useTransactions() {
            return useTransactions;
        }

        public boolean includeComments() {
            return includeComments;
        }

        public boolean isPreventDataLoss() {
            return preventDataLoss;
        }

        public static class Builder {
            private boolean useTransactions = true;
            private boolean includeComments = true;
            private boolean preventDataLoss = false;

            public Builder useTransactions(boolean useTransactions) {
                this.useTransactions = useTransactions;
                return this;
            }

            public Builder includeComments(boolean includeComments) {
                this.includeComments = includeComments;
                return this;
            }

            public Builder preventDataLoss(boolean preventDataLoss) {
                this.preventDataLoss = preventDataLoss;
                return this;
            }

            public MigrationOptions build() {
                return new MigrationOptions(this);
            }
        }
    }
}
