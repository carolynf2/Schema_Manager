package com.schemamanager.database.dialect;

import com.schemamanager.core.model.Column;
import com.schemamanager.core.model.Constraint;
import com.schemamanager.core.model.Table;

/**
 * MySQL database dialect.
 */
public class MySQLDialect extends AbstractDatabaseDialect {

    @Override
    public String getName() {
        return "MySQL";
    }

    @Override
    public boolean supports(String databaseProductName) {
        return databaseProductName != null &&
                (databaseProductName.toLowerCase().contains("mysql") ||
                 databaseProductName.toLowerCase().contains("mariadb"));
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

        sb.append("\n) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");

        return sb.toString();
    }

    @Override
    public String getModifyColumnStatement(String tableName, Column column) {
        return String.format("ALTER TABLE %s MODIFY COLUMN %s %s",
                escapeIdentifier(tableName),
                escapeIdentifier(column.getName()),
                getColumnTypeDefinition(column));
    }

    @Override
    public String getRenameColumnStatement(String tableName, String oldName, String newName) {
        // MySQL requires the full column definition when renaming
        return String.format("ALTER TABLE %s CHANGE COLUMN %s %s",
                escapeIdentifier(tableName),
                escapeIdentifier(oldName),
                escapeIdentifier(newName));
    }

    @Override
    public String getDropPrimaryKeyStatement(String tableName, String constraintName) {
        // MySQL uses a different syntax for dropping primary keys
        return String.format("ALTER TABLE %s DROP PRIMARY KEY",
                escapeIdentifier(tableName));
    }

    @Override
    public String getDropForeignKeyStatement(String tableName, String constraintName) {
        return String.format("ALTER TABLE %s DROP FOREIGN KEY %s",
                escapeIdentifier(tableName),
                escapeIdentifier(constraintName));
    }

    @Override
    public String getDropIndexStatement(String tableName, String indexName) {
        return String.format("DROP INDEX %s ON %s",
                escapeIdentifier(indexName),
                escapeIdentifier(tableName));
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
    public String getAutoIncrementSyntax() {
        return "AUTO_INCREMENT";
    }

    @Override
    public String escapeIdentifier(String identifier) {
        if (identifier == null) {
            return null;
        }
        // MySQL uses backticks for escaping identifiers
        return "`" + identifier.replace("`", "``") + "`";
    }

    @Override
    public boolean supportsIfExists() {
        return true;
    }

    @Override
    public boolean supportsIfNotExists() {
        return true;
    }
}
