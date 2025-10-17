package com.schemamanager.generator.report;

import com.schemamanager.core.comparator.SchemaDifference;
import com.schemamanager.core.model.*;
import com.schemamanager.util.ComparisonFormatter;

import java.time.format.DateTimeFormatter;

/**
 * Generates Markdown (GitHub-flavored) reports for database schemas and comparisons.
 */
public class MarkdownReportGenerator extends AbstractReportGenerator {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String generateDatabaseReport(Database database) {
        StringBuilder sb = new StringBuilder();

        // Header
        sb.append("# Database Schema Report\n\n");

        // Database Info
        sb.append("## Database Information\n\n");
        sb.append("| Property | Value |\n");
        sb.append("|----------|-------|\n");
        sb.append(String.format("| **Name** | %s |\n", database.getName()));
        sb.append(String.format("| **Product** | %s %s |\n",
                database.getProductName(), database.getProductVersion()));
        sb.append(String.format("| **Driver** | %s %s |\n",
                database.getDriverName(), database.getDriverVersion()));
        if (database.getCapturedAt() != null) {
            sb.append(String.format("| **Captured** | %s |\n",
                    database.getCapturedAt().format(DATE_FORMATTER)));
        }
        sb.append("\n");

        // Statistics
        sb.append("## Statistics\n\n");
        sb.append("| Metric | Count |\n");
        sb.append("|--------|-------|\n");
        sb.append(String.format("| Total Schemas | %d |\n", database.getSchemas().size()));
        sb.append(String.format("| Total Tables | %d |\n", database.getTotalTableCount()));
        sb.append(String.format("| Total Columns | %d |\n", database.getTotalColumnCount()));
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
        sb.append("# Schema Report\n\n");
        sb.append(generateSchemaSection(schema));

        return sb.toString();
    }

    @Override
    public String generateComparisonReport(SchemaDifference difference) {
        StringBuilder sb = new StringBuilder();

        // Header
        sb.append("# Schema Comparison Report\n\n");

        // Summary
        sb.append("## Summary\n\n");
        sb.append("| Metric | Value |\n");
        sb.append("|--------|-------|\n");
        sb.append(String.format("| Status | %s |\n",
                difference.isIdentical() ? "✅ Identical" : "⚠️ Differences Found"));
        sb.append(String.format("| Total Changes | %d |\n", difference.getTotalChangeCount()));
        sb.append(String.format("| Breaking Changes | %d |\n", difference.getBreakingChangeCount()));
        sb.append("\n");

        // Detailed differences using existing formatter
        sb.append("## Detailed Differences\n\n");
        sb.append("```\n");
        sb.append(ComparisonFormatter.formatDetailed(difference));
        sb.append("```\n");

        return sb.toString();
    }

    @Override
    public String getFileExtension() {
        return "md";
    }

    @Override
    public String getContentType() {
        return "text/markdown";
    }

    @Override
    public String getFormatName() {
        return "Markdown";
    }

    /**
     * Generate a schema section for the report.
     */
    private String generateSchemaSection(Schema schema) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("## Schema: `%s`\n\n", schema.getFullName()));
        sb.append(String.format("- **Tables:** %d\n", schema.getTableCount()));
        sb.append(String.format("- **Total Columns:** %d\n\n", schema.getTotalColumnCount()));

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

        sb.append(String.format("### Table: `%s`\n\n", table.getName()));

        if (table.getRemarks() != null && !table.getRemarks().isEmpty()) {
            sb.append(String.format("**Description:** %s\n\n", table.getRemarks()));
        }

        // Columns
        sb.append(String.format("#### Columns (%d)\n\n", table.getColumns().size()));
        sb.append("| Name | Type | Nullable | Attributes |\n");
        sb.append("|------|------|----------|------------|\n");
        for (Column column : table.getColumns()) {
            sb.append(String.format("| `%s` | %s | %s | %s |\n",
                    column.getName(),
                    column.getFullTypeName(),
                    column.isNullable() ? "✓" : "✗",
                    column.isAutoIncrement() ? "AUTO_INCREMENT" : ""));
        }
        sb.append("\n");

        // Primary Key
        if (table.getPrimaryKey() != null) {
            sb.append("#### Primary Key\n\n");
            sb.append(String.format("- **Columns:** %s\n\n",
                    String.join(", ", table.getPrimaryKey().getColumnNames()
                            .stream()
                            .map(col -> "`" + col + "`")
                            .toList())));
        }

        // Foreign Keys
        if (!table.getForeignKeys().isEmpty()) {
            sb.append(String.format("#### Foreign Keys (%d)\n\n", table.getForeignKeys().size()));
            sb.append("| Columns | References |\n");
            sb.append("|---------|------------|\n");
            for (ForeignKey fk : table.getForeignKeys()) {
                String columns = String.join(", ", fk.getColumnNames()
                        .stream()
                        .map(col -> "`" + col + "`")
                        .toList());
                String references = String.format("`%s` (%s)",
                        fk.getReferencedTableName(),
                        String.join(", ", fk.getReferencedColumnNames()
                                .stream()
                                .map(col -> "`" + col + "`")
                                .toList()));
                sb.append(String.format("| %s | %s |\n", columns, references));
            }
            sb.append("\n");
        }

        // Indexes
        if (!table.getIndexes().isEmpty()) {
            sb.append(String.format("#### Indexes (%d)\n\n", table.getIndexes().size()));
            sb.append("| Name | Columns | Type |\n");
            sb.append("|------|---------|------|\n");
            for (Index index : table.getIndexes()) {
                String columns = String.join(", ", index.getColumnNames()
                        .stream()
                        .map(col -> "`" + col + "`")
                        .toList());
                sb.append(String.format("| `%s` | %s | %s |\n",
                        index.getName(),
                        columns,
                        index.isUnique() ? "UNIQUE" : "INDEX"));
            }
            sb.append("\n");
        }

        return sb.toString();
    }
}
