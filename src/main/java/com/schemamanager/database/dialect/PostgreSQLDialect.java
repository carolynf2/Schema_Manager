package com.schemamanager.database.dialect;

import com.schemamanager.core.model.Column;
import com.schemamanager.core.model.Constraint;
import com.schemamanager.core.model.Table;

/**
 * PostgreSQL database dialect.
 */
public class PostgreSQLDialect extends AbstractDatabaseDialect {

    @Override
    public String getName() {
        return "PostgreSQL";
    }

    @Override
    public boolean supports(String databaseProductName) {
        return databaseProductName != null &&
                databaseProductName.toLowerCase().contains("postgresql");
    }

    @Override
    public String getCreateTableStatement(Table table) {
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE ");
        if (supportsIfNotExists()) {
            sb.append("IF NOT EXISTS ");
        }
        sb.append(escapeIdentifier(table.getName()));
        sb.append(" (\n    ");

        // Add columns
        sb.append(buildColumnsDefinition(table));

        // Add primary key
        if (table.getPrimaryKey() != null) {
            sb.append(buildPrimaryKeyClause(table.getPrimaryKey()));
        }

        sb.append("\n)");

        return sb.toString();
    }

    @Override
    public String getModifyColumnStatement(String tableName, Column column) {
        // PostgreSQL requires separate ALTER COLUMN statements for different modifications
        StringBuilder sb = new StringBuilder();

        // Change type
        sb.append(String.format("ALTER TABLE %s ALTER COLUMN %s TYPE %s",
                escapeIdentifier(tableName),
                escapeIdentifier(column.getName()),
                column.getFullTypeName()));

        // Set NOT NULL or DROP NOT NULL
        sb.append(";\n");
        sb.append(String.format("ALTER TABLE %s ALTER COLUMN %s %s NOT NULL",
                escapeIdentifier(tableName),
                escapeIdentifier(column.getName()),
                column.isNullable() ? "DROP" : "SET"));

        // Set default if present
        if (column.getDefaultValue() != null && !column.getDefaultValue().isEmpty()) {
            sb.append(";\n");
            sb.append(String.format("ALTER TABLE %s ALTER COLUMN %s SET DEFAULT %s",
                    escapeIdentifier(tableName),
                    escapeIdentifier(column.getName()),
                    column.getDefaultValue()));
        }

        return sb.toString();
    }

    @Override
    public String getRenameColumnStatement(String tableName, String oldName, String newName) {
        return String.format("ALTER TABLE %s RENAME COLUMN %s TO %s",
                escapeIdentifier(tableName),
                escapeIdentifier(oldName),
                escapeIdentifier(newName));
    }

    @Override
    public String getDropIndexStatement(String tableName, String indexName) {
        // PostgreSQL doesn't require table name for DROP INDEX
        StringBuilder sb = new StringBuilder("DROP INDEX ");
        if (supportsIfExists()) {
            sb.append("IF EXISTS ");
        }
        sb.append(escapeIdentifier(indexName));
        return sb.toString();
    }

    @Override
    public String getAddConstraintStatement(String tableName, Constraint constraint) {
        StringBuilder sb = new StringBuilder();
        sb.append("ALTER TABLE ").append(escapeIdentifier(tableName));
        sb.append(" ADD CONSTRAINT ").append(escapeIdentifier(constraint.getName()));

        switch (constraint.getType()) {
            case CHECK:
                sb.append(" CHECK (").append(constraint.getCheckClause()).append(")");
                break;
            case UNIQUE:
                sb.append(" UNIQUE (");
                sb.append(String.join(", ", constraint.getColumnNames().stream()
                        .map(this::escapeIdentifier).toArray(String[]::new)));
                sb.append(")");
                break;
            default:
                throw new UnsupportedOperationException(
                        "Constraint type " + constraint.getType() + " not supported in ADD CONSTRAINT");
        }

        return sb.toString();
    }

    @Override
    public String getColumnTypeDefinition(Column column) {
        StringBuilder sb = new StringBuilder();

        // Handle SERIAL types for auto-increment
        if (column.isAutoIncrement()) {
            // Map to SERIAL types
            switch (column.getType()) {
                case SMALLINT:
                    sb.append("SMALLSERIAL");
                    break;
                case INTEGER:
                    sb.append("SERIAL");
                    break;
                case BIGINT:
                    sb.append("BIGSERIAL");
                    break;
                default:
                    sb.append(column.getFullTypeName());
            }
        } else {
            sb.append(column.getFullTypeName());
        }

        if (!column.isNullable()) {
            sb.append(" NOT NULL");
        }

        if (column.getDefaultValue() != null && !column.getDefaultValue().isEmpty() && !column.isAutoIncrement()) {
            sb.append(" DEFAULT ").append(column.getDefaultValue());
        }

        return sb.toString();
    }

    @Override
    public String getAutoIncrementSyntax() {
        // PostgreSQL uses SERIAL or GENERATED types
        return "GENERATED ALWAYS AS IDENTITY";
    }

    @Override
    public String escapeIdentifier(String identifier) {
        if (identifier == null) {
            return null;
        }
        // PostgreSQL uses double quotes for escaping identifiers
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }

    @Override
    public boolean supportsIfExists() {
        return true;
    }

    @Override
    public boolean supportsIfNotExists() {
        return true;
    }

    @Override
    public String wrapInTransaction(String... statements) {
        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN TRANSACTION;\n\n");
        for (String statement : statements) {
            sb.append(statement);
            if (!statement.trim().endsWith(getStatementTerminator())) {
                sb.append(getStatementTerminator());
            }
            sb.append("\n");
        }
        sb.append("\nCOMMIT;\n");
        return sb.toString();
    }
}
