package com.schemamanager.generator.report;

import com.schemamanager.core.comparator.SchemaDifference;
import com.schemamanager.core.model.*;
import com.schemamanager.util.ComparisonFormatter;

import java.time.format.DateTimeFormatter;

/**
 * Generates HTML reports for database schemas and comparisons.
 */
public class HtmlReportGenerator extends AbstractReportGenerator {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String generateDatabaseReport(Database database) {
        StringBuilder sb = new StringBuilder();

        sb.append(generateHtmlHeader("Database Schema Report"));

        // Database Info Section
        sb.append("<div class=\"section\">\n");
        sb.append("<h2>Database Information</h2>\n");
        sb.append("<table class=\"info-table\">\n");
        sb.append(String.format("<tr><th>Name</th><td>%s</td></tr>\n",
                escapeHtml(database.getName())));
        sb.append(String.format("<tr><th>Product</th><td>%s %s</td></tr>\n",
                escapeHtml(database.getProductName()),
                escapeHtml(database.getProductVersion())));
        sb.append(String.format("<tr><th>Driver</th><td>%s %s</td></tr>\n",
                escapeHtml(database.getDriverName()),
                escapeHtml(database.getDriverVersion())));
        if (database.getCapturedAt() != null) {
            sb.append(String.format("<tr><th>Captured</th><td>%s</td></tr>\n",
                    database.getCapturedAt().format(DATE_FORMATTER)));
        }
        sb.append("</table>\n");
        sb.append("</div>\n\n");

        // Statistics Section
        sb.append("<div class=\"section\">\n");
        sb.append("<h2>Statistics</h2>\n");
        sb.append("<table class=\"info-table\">\n");
        sb.append(String.format("<tr><th>Total Schemas</th><td>%d</td></tr>\n",
                database.getSchemas().size()));
        sb.append(String.format("<tr><th>Total Tables</th><td>%d</td></tr>\n",
                database.getTotalTableCount()));
        sb.append(String.format("<tr><th>Total Columns</th><td>%d</td></tr>\n",
                database.getTotalColumnCount()));
        sb.append("</table>\n");
        sb.append("</div>\n\n");

        // Schemas
        for (Schema schema : database.getSchemas()) {
            sb.append(generateSchemaSection(schema));
        }

        sb.append(generateHtmlFooter());

        return sb.toString();
    }

    @Override
    public String generateSchemaReport(Schema schema) {
        StringBuilder sb = new StringBuilder();

        sb.append(generateHtmlHeader("Schema Report"));
        sb.append(generateSchemaSection(schema));
        sb.append(generateHtmlFooter());

        return sb.toString();
    }

    @Override
    public String generateComparisonReport(SchemaDifference difference) {
        StringBuilder sb = new StringBuilder();

        sb.append(generateHtmlHeader("Schema Comparison Report"));

        // Summary Section
        sb.append("<div class=\"section\">\n");
        sb.append("<h2>Summary</h2>\n");
        sb.append("<table class=\"info-table\">\n");
        sb.append(String.format("<tr><th>Status</th><td class=\"%s\">%s</td></tr>\n",
                difference.isIdentical() ? "status-ok" : "status-warning",
                difference.isIdentical() ? "✓ Identical" : "⚠ Differences Found"));
        sb.append(String.format("<tr><th>Total Changes</th><td>%d</td></tr>\n",
                difference.getTotalChangeCount()));
        sb.append(String.format("<tr><th>Breaking Changes</th><td class=\"%s\">%d</td></tr>\n",
                difference.getBreakingChangeCount() > 0 ? "status-error" : "status-ok",
                difference.getBreakingChangeCount()));
        sb.append("</table>\n");
        sb.append("</div>\n\n");

        // Detailed Differences
        sb.append("<div class=\"section\">\n");
        sb.append("<h2>Detailed Differences</h2>\n");
        sb.append("<pre class=\"code-block\">");
        sb.append(escapeHtml(ComparisonFormatter.formatDetailed(difference)));
        sb.append("</pre>\n");
        sb.append("</div>\n\n");

        sb.append(generateHtmlFooter());

        return sb.toString();
    }

    @Override
    public String getFileExtension() {
        return "html";
    }

    @Override
    public String getContentType() {
        return "text/html";
    }

    @Override
    public String getFormatName() {
        return "HTML";
    }

    /**
     * Generate HTML header with embedded CSS.
     */
    private String generateHtmlHeader(String title) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>%s</title>
                    <style>
                        * {
                            margin: 0;
                            padding: 0;
                            box-sizing: border-box;
                        }

                        body {
                            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
                            line-height: 1.6;
                            color: #333;
                            background: #f5f5f5;
                            padding: 20px;
                        }

                        .container {
                            max-width: 1200px;
                            margin: 0 auto;
                            background: white;
                            padding: 40px;
                            border-radius: 8px;
                            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
                        }

                        h1 {
                            color: #2c3e50;
                            border-bottom: 3px solid #3498db;
                            padding-bottom: 15px;
                            margin-bottom: 30px;
                            font-size: 2em;
                        }

                        h2 {
                            color: #34495e;
                            margin-top: 30px;
                            margin-bottom: 15px;
                            font-size: 1.5em;
                            border-left: 4px solid #3498db;
                            padding-left: 15px;
                        }

                        h3 {
                            color: #555;
                            margin-top: 25px;
                            margin-bottom: 12px;
                            font-size: 1.2em;
                        }

                        h4 {
                            color: #666;
                            margin-top: 20px;
                            margin-bottom: 10px;
                            font-size: 1em;
                            font-weight: 600;
                        }

                        .section {
                            margin-bottom: 30px;
                        }

                        table {
                            width: 100%%;
                            border-collapse: collapse;
                            margin: 15px 0;
                            background: white;
                        }

                        th, td {
                            padding: 12px;
                            text-align: left;
                            border-bottom: 1px solid #ddd;
                        }

                        th {
                            background: #f8f9fa;
                            font-weight: 600;
                            color: #2c3e50;
                        }

                        tr:hover {
                            background: #f8f9fa;
                        }

                        .info-table {
                            max-width: 600px;
                        }

                        .info-table th {
                            width: 180px;
                            background: #ecf0f1;
                        }

                        code {
                            background: #f4f4f4;
                            padding: 2px 6px;
                            border-radius: 3px;
                            font-family: 'Courier New', monospace;
                            font-size: 0.9em;
                        }

                        .code-block {
                            background: #f8f9fa;
                            border: 1px solid #e1e4e8;
                            border-radius: 6px;
                            padding: 16px;
                            overflow-x: auto;
                            font-family: 'Courier New', monospace;
                            font-size: 0.9em;
                            line-height: 1.5;
                        }

                        .badge {
                            display: inline-block;
                            padding: 4px 8px;
                            border-radius: 4px;
                            font-size: 0.85em;
                            font-weight: 600;
                        }

                        .badge-primary {
                            background: #3498db;
                            color: white;
                        }

                        .badge-success {
                            background: #27ae60;
                            color: white;
                        }

                        .badge-warning {
                            background: #f39c12;
                            color: white;
                        }

                        .badge-danger {
                            background: #e74c3c;
                            color: white;
                        }

                        .status-ok {
                            color: #27ae60;
                            font-weight: 600;
                        }

                        .status-warning {
                            color: #f39c12;
                            font-weight: 600;
                        }

                        .status-error {
                            color: #e74c3c;
                            font-weight: 600;
                        }

                        .attribute {
                            color: #7f8c8d;
                            font-size: 0.9em;
                        }

                        @media print {
                            body {
                                background: white;
                                padding: 0;
                            }

                            .container {
                                box-shadow: none;
                            }
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <h1>%s</h1>
                """.formatted(escapeHtml(title), escapeHtml(title));
    }

    /**
     * Generate HTML footer.
     */
    private String generateHtmlFooter() {
        return """
                    </div>
                </body>
                </html>
                """;
    }

    /**
     * Generate a schema section for the report.
     */
    private String generateSchemaSection(Schema schema) {
        StringBuilder sb = new StringBuilder();

        sb.append("<div class=\"section\">\n");
        sb.append(String.format("<h2>Schema: <code>%s</code></h2>\n",
                escapeHtml(schema.getFullName())));
        sb.append("<table class=\"info-table\">\n");
        sb.append(String.format("<tr><th>Tables</th><td>%d</td></tr>\n",
                schema.getTableCount()));
        sb.append(String.format("<tr><th>Total Columns</th><td>%d</td></tr>\n",
                schema.getTotalColumnCount()));
        sb.append("</table>\n");

        // Tables
        for (Table table : schema.getTables()) {
            sb.append(generateTableSection(table));
        }

        sb.append("</div>\n");

        return sb.toString();
    }

    /**
     * Generate a table section for the report.
     */
    private String generateTableSection(Table table) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("<h3>Table: <code>%s</code></h3>\n",
                escapeHtml(table.getName())));

        if (table.getRemarks() != null && !table.getRemarks().isEmpty()) {
            sb.append(String.format("<p><em>%s</em></p>\n",
                    escapeHtml(table.getRemarks())));
        }

        // Columns
        sb.append(String.format("<h4>Columns (%d)</h4>\n", table.getColumns().size()));
        sb.append("<table>\n");
        sb.append("<thead>\n");
        sb.append("<tr><th>Name</th><th>Type</th><th>Nullable</th><th>Attributes</th></tr>\n");
        sb.append("</thead>\n");
        sb.append("<tbody>\n");
        for (Column column : table.getColumns()) {
            sb.append("<tr>");
            sb.append(String.format("<td><code>%s</code></td>",
                    escapeHtml(column.getName())));
            sb.append(String.format("<td>%s</td>",
                    escapeHtml(column.getFullTypeName())));
            sb.append(String.format("<td>%s</td>",
                    column.isNullable() ? "✓" : "✗"));
            sb.append("<td>");
            if (column.isAutoIncrement()) {
                sb.append("<span class=\"badge badge-primary\">AUTO_INCREMENT</span>");
            }
            sb.append("</td>");
            sb.append("</tr>\n");
        }
        sb.append("</tbody>\n");
        sb.append("</table>\n");

        // Primary Key
        if (table.getPrimaryKey() != null) {
            sb.append("<h4>Primary Key</h4>\n");
            sb.append("<p><strong>Columns:</strong> ");
            sb.append(String.join(", ", table.getPrimaryKey().getColumnNames()
                    .stream()
                    .map(col -> "<code>" + escapeHtml(col) + "</code>")
                    .toList()));
            sb.append("</p>\n");
        }

        // Foreign Keys
        if (!table.getForeignKeys().isEmpty()) {
            sb.append(String.format("<h4>Foreign Keys (%d)</h4>\n",
                    table.getForeignKeys().size()));
            sb.append("<table>\n");
            sb.append("<thead>\n");
            sb.append("<tr><th>Columns</th><th>References</th></tr>\n");
            sb.append("</thead>\n");
            sb.append("<tbody>\n");
            for (ForeignKey fk : table.getForeignKeys()) {
                sb.append("<tr>");
                sb.append("<td>");
                sb.append(String.join(", ", fk.getColumnNames()
                        .stream()
                        .map(col -> "<code>" + escapeHtml(col) + "</code>")
                        .toList()));
                sb.append("</td>");
                sb.append("<td>");
                sb.append(String.format("<code>%s</code> (%s)",
                        escapeHtml(fk.getReferencedTableName()),
                        String.join(", ", fk.getReferencedColumnNames()
                                .stream()
                                .map(col -> "<code>" + escapeHtml(col) + "</code>")
                                .toList())));
                sb.append("</td>");
                sb.append("</tr>\n");
            }
            sb.append("</tbody>\n");
            sb.append("</table>\n");
        }

        // Indexes
        if (!table.getIndexes().isEmpty()) {
            sb.append(String.format("<h4>Indexes (%d)</h4>\n",
                    table.getIndexes().size()));
            sb.append("<table>\n");
            sb.append("<thead>\n");
            sb.append("<tr><th>Name</th><th>Columns</th><th>Type</th></tr>\n");
            sb.append("</thead>\n");
            sb.append("<tbody>\n");
            for (Index index : table.getIndexes()) {
                sb.append("<tr>");
                sb.append(String.format("<td><code>%s</code></td>",
                        escapeHtml(index.getName())));
                sb.append("<td>");
                sb.append(String.join(", ", index.getColumnNames()
                        .stream()
                        .map(col -> "<code>" + escapeHtml(col) + "</code>")
                        .toList()));
                sb.append("</td>");
                sb.append("<td>");
                if (index.isUnique()) {
                    sb.append("<span class=\"badge badge-success\">UNIQUE</span>");
                } else {
                    sb.append("<span class=\"badge badge-primary\">INDEX</span>");
                }
                sb.append("</td>");
                sb.append("</tr>\n");
            }
            sb.append("</tbody>\n");
            sb.append("</table>\n");
        }

        return sb.toString();
    }

    /**
     * Escape HTML special characters.
     */
    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
