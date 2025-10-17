package com.schemamanager.generator.report;

import com.schemamanager.core.comparator.SchemaDifference;
import com.schemamanager.core.model.*;
import com.schemamanager.util.ComparisonFormatter;

import java.time.format.DateTimeFormatter;

/**
 * Generates plain text reports for database schemas and comparisons.
 */
public class TextReportGenerator extends AbstractReportGenerator {

    private static final int LINE_WIDTH = 80;
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String generateDatabaseReport(Database database) {
        StringBuilder sb = new StringBuilder();

        // Header
        sb.append(createSeparator('=', LINE_WIDTH)).append("\n");
        sb.append(centerText("DATABASE SCHEMA REPORT", LINE_WIDTH)).append("\n");
        sb.append(createSeparator('=', LINE_WIDTH)).append("\n\n");

        // Database Info
        sb.append("Database Information:\n");
        sb.append(createSeparator('-', LINE_WIDTH)).append("\n");
        sb.append(String.format("  Name: %s\n", database.getName()));
        sb.append(String.format("  Product: %s %s\n",
                database.getProductName(), database.getProductVersion()));
        sb.append(String.format("  Driver: %s %s\n",
                database.getDriverName(), database.getDriverVersion()));
        if (database.getCapturedAt() != null) {
            sb.append(String.format("  Captured: %s\n",
                    database.getCapturedAt().format(DATE_FORMATTER)));
        }
        sb.append("\n");

        // Statistics
        sb.append("Statistics:\n");
        sb.append(createSeparator('-', LINE_WIDTH)).append("\n");
        sb.append(String.format("  Total Schemas: %d\n", database.getSchemas().size()));
        sb.append(String.format("  Total Tables: %d\n", database.getTotalTableCount()));
        sb.append(String.format("  Total Columns: %d\n", database.getTotalColumnCount()));
        sb.append("\n");

        // Schemas
        for (Schema schema : database.getSchemas()) {
            sb.append(generateSchemaSection(schema));
            sb.append("\n");
        }

        return sb.toString();
    }

    @Override
    public String generateSchemaReport(Schema schema) {
        StringBuilder sb = new StringBuilder();

        // Header
        sb.append(createSeparator('=', LINE_WIDTH)).append("\n");
        sb.append(centerText("SCHEMA REPORT", LINE_WIDTH)).append("\n");
        sb.append(createSeparator('=', LINE_WIDTH)).append("\n\n");

        sb.append(generateSchemaSection(schema));

        return sb.toString();
    }

    @Override
    public String generateComparisonReport(SchemaDifference difference) {
        // Use the existing ComparisonFormatter
        return ComparisonFormatter.formatDetailed(difference);
    }

    @Override
    public String getFileExtension() {
        return "txt";
    }

    @Override
    public String getContentType() {
        return "text/plain";
    }

    @Override
    public String getFormatName() {
        return "Plain Text";
    }

    /**
     * Generate a schema section for the report.
     */
    private String generateSchemaSection(Schema schema) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("Schema: %s\n", schema.getFullName()));
        sb.append(createSeparator('-', LINE_WIDTH)).append("\n");
        sb.append(String.format("  Tables: %d\n", schema.getTableCount()));
        sb.append(String.format("  Total Columns: %d\n\n", schema.getTotalColumnCount()));

        // Tables
        for (Table table : schema.getTables()) {
            sb.append(generateTableSection(table));
            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * Generate a table section for the report.
     */
    private String generateTableSection(Table table) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("  Table: %s\n", table.getName()));
        sb.append("  ").append(createSeparator('.', LINE_WIDTH - 2)).append("\n");

        if (table.getRemarks() != null && !table.getRemarks().isEmpty()) {
            sb.append(String.format("    Description: %s\n", table.getRemarks()));
        }

        // Columns
        sb.append(String.format("    Columns (%d):\n", table.getColumns().size()));
        for (Column column : table.getColumns()) {
            sb.append(String.format("      - %-20s %-20s %s%s\n",
                    column.getName(),
                    column.getFullTypeName(),
                    column.isNullable() ? "NULL" : "NOT NULL",
                    column.isAutoIncrement() ? " AUTO_INCREMENT" : ""));
        }

        // Primary Key
        if (table.getPrimaryKey() != null) {
            sb.append(String.format("    Primary Key: %s\n",
                    String.join(", ", table.getPrimaryKey().getColumnNames())));
        }

        // Foreign Keys
        if (!table.getForeignKeys().isEmpty()) {
            sb.append(String.format("    Foreign Keys (%d):\n", table.getForeignKeys().size()));
            for (ForeignKey fk : table.getForeignKeys()) {
                sb.append(String.format("      - %s -> %s(%s)\n",
                        String.join(", ", fk.getColumnNames()),
                        fk.getReferencedTableName(),
                        String.join(", ", fk.getReferencedColumnNames())));
            }
        }

        // Indexes
        if (!table.getIndexes().isEmpty()) {
            sb.append(String.format("    Indexes (%d):\n", table.getIndexes().size()));
            for (Index index : table.getIndexes()) {
                sb.append(String.format("      - %s (%s)%s\n",
                        index.getName(),
                        String.join(", ", index.getColumnNames()),
                        index.isUnique() ? " UNIQUE" : ""));
            }
        }

        return sb.toString();
    }

    /**
     * Center text within a given width.
     */
    private String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }
}
