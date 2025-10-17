package com.schemamanager.util;

import com.schemamanager.core.comparator.*;
import com.schemamanager.core.model.*;

import java.util.List;
import java.util.Map;

/**
 * Utility class for formatting schema comparison results.
 */
public class ComparisonFormatter {

    /**
     * Format a SchemaDifference as a detailed text report.
     */
    public static String formatDetailed(SchemaDifference difference) {
        if (difference.isIdentical()) {
            return "✓ Schemas are identical - no differences found.\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Schema Comparison Report\n");
        sb.append("========================\n\n");

        // Summary
        sb.append("Summary:\n");
        sb.append(String.format("  Tables Added:    %d\n", difference.getAddedTables().size()));
        sb.append(String.format("  Tables Removed:  %d\n", difference.getRemovedTables().size()));
        sb.append(String.format("  Tables Modified: %d\n", difference.getModifiedTables().size()));
        sb.append(String.format("  Total Changes:   %d\n\n", difference.getTotalChangeCount()));

        // Change summary by type
        Map<ChangeType, Integer> summary = difference.getChangeSummary();
        if (!summary.isEmpty()) {
            sb.append("Changes by Type:\n");
            summary.entrySet().stream()
                    .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                    .forEach(entry -> sb.append(String.format("  %-30s %d\n",
                            entry.getKey(), entry.getValue())));
            sb.append("\n");
        }

        // Added tables
        if (!difference.getAddedTables().isEmpty()) {
            sb.append("Added Tables:\n");
            sb.append("-".repeat(50)).append("\n");
            for (TableDifference tableDiff : difference.getAddedTables()) {
                sb.append(String.format("  [+] %s\n", tableDiff.getTableName()));
                if (tableDiff.getTargetTable() != null) {
                    sb.append(String.format("      Columns: %d\n",
                            tableDiff.getTargetTable().getColumns().size()));
                }
            }
            sb.append("\n");
        }

        // Removed tables
        if (!difference.getRemovedTables().isEmpty()) {
            sb.append("Removed Tables:\n");
            sb.append("-".repeat(50)).append("\n");
            for (TableDifference tableDiff : difference.getRemovedTables()) {
                sb.append(String.format("  [-] %s\n", tableDiff.getTableName()));
            }
            sb.append("\n");
        }

        // Modified tables
        if (!difference.getModifiedTables().isEmpty()) {
            sb.append("Modified Tables:\n");
            sb.append("-".repeat(50)).append("\n");
            for (TableDifference tableDiff : difference.getModifiedTables()) {
                sb.append(formatTableDifference(tableDiff));
                sb.append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * Format a TableDifference as text.
     */
    public static String formatTableDifference(TableDifference tableDiff) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  [~] %s (%d changes)\n", tableDiff.getTableName(),
                tableDiff.getChangeCount()));

        // Column changes
        if (!tableDiff.getColumnDifferences().isEmpty()) {
            sb.append("      Columns:\n");

            for (ColumnDifference colDiff : tableDiff.getAddedColumns()) {
                sb.append(String.format("        [+] %s (%s)\n",
                        colDiff.getColumnName(),
                        colDiff.getTargetColumn().getFullTypeName()));
            }

            for (ColumnDifference colDiff : tableDiff.getRemovedColumns()) {
                sb.append(String.format("        [-] %s\n", colDiff.getColumnName()));
            }

            for (ColumnDifference colDiff : tableDiff.getModifiedColumns()) {
                sb.append(String.format("        [~] %s: %s\n",
                        colDiff.getColumnName(),
                        colDiff.getChangeType()));
                for (String detail : colDiff.getDifferences()) {
                    sb.append(String.format("            - %s\n", detail));
                }
            }
        }

        // Primary key changes
        if (tableDiff.getPrimaryKeyChangeType() != null) {
            sb.append(String.format("      Primary Key: %s\n",
                    tableDiff.getPrimaryKeyChangeType()));
        }

        // Foreign key changes
        if (!tableDiff.getForeignKeyChanges().isEmpty()) {
            sb.append(String.format("      Foreign Keys: %d changes\n",
                    tableDiff.getForeignKeyChanges().size()));
            for (ForeignKey fk : tableDiff.getAddedForeignKeys()) {
                sb.append(String.format("        [+] %s\n", fk.getName()));
            }
            for (ForeignKey fk : tableDiff.getRemovedForeignKeys()) {
                sb.append(String.format("        [-] %s\n", fk.getName()));
            }
        }

        // Index changes
        if (!tableDiff.getIndexChanges().isEmpty()) {
            sb.append(String.format("      Indexes: %d changes\n",
                    tableDiff.getIndexChanges().size()));
            for (Index idx : tableDiff.getAddedIndexes()) {
                sb.append(String.format("        [+] %s (%s)\n",
                        idx.getName(), idx.isUnique() ? "UNIQUE" : "INDEX"));
            }
            for (Index idx : tableDiff.getRemovedIndexes()) {
                sb.append(String.format("        [-] %s\n", idx.getName()));
            }
        }

        return sb.toString();
    }

    /**
     * Format as a compact summary.
     */
    public static String formatCompact(SchemaDifference difference) {
        if (difference.isIdentical()) {
            return "No differences found.";
        }

        return String.format("Tables: +%d/-%d/~%d | Total changes: %d",
                difference.getAddedTables().size(),
                difference.getRemovedTables().size(),
                difference.getModifiedTables().size(),
                difference.getTotalChangeCount());
    }

    /**
     * Format as a list of SQL-like operations (pseudo-code).
     */
    public static String formatAsSQLOperations(SchemaDifference difference) {
        if (difference.isIdentical()) {
            return "-- No changes needed\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("-- Schema Migration Preview\n");
        sb.append("-- Total changes: ").append(difference.getTotalChangeCount()).append("\n\n");

        // Drop removed tables first
        for (TableDifference tableDiff : difference.getRemovedTables()) {
            sb.append(String.format("DROP TABLE %s;\n", tableDiff.getTableName()));
        }

        if (!difference.getRemovedTables().isEmpty()) {
            sb.append("\n");
        }

        // Modify existing tables
        for (TableDifference tableDiff : difference.getModifiedTables()) {
            sb.append(String.format("-- Modify table: %s\n", tableDiff.getTableName()));

            for (ColumnDifference colDiff : tableDiff.getRemovedColumns()) {
                sb.append(String.format("ALTER TABLE %s DROP COLUMN %s;\n",
                        tableDiff.getTableName(), colDiff.getColumnName()));
            }

            for (ColumnDifference colDiff : tableDiff.getAddedColumns()) {
                sb.append(String.format("ALTER TABLE %s ADD COLUMN %s %s;\n",
                        tableDiff.getTableName(),
                        colDiff.getColumnName(),
                        colDiff.getTargetColumn().getFullTypeName()));
            }

            for (ColumnDifference colDiff : tableDiff.getModifiedColumns()) {
                sb.append(String.format("ALTER TABLE %s MODIFY COLUMN %s; -- %s\n",
                        tableDiff.getTableName(),
                        colDiff.getColumnName(),
                        colDiff.getChangeType()));
            }

            sb.append("\n");
        }

        // Create new tables
        for (TableDifference tableDiff : difference.getAddedTables()) {
            sb.append(String.format("CREATE TABLE %s (...); -- %d columns\n",
                    tableDiff.getTableName(),
                    tableDiff.getTargetTable() != null ?
                            tableDiff.getTargetTable().getColumns().size() : 0));
        }

        return sb.toString();
    }
}
