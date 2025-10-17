package com.schemamanager.database.dialect;

import com.schemamanager.core.model.*;

/**
 * Interface for database-specific SQL dialect and operations.
 */
public interface DatabaseDialect {

    /**
     * Get the name of this dialect.
     */
    String getName();

    /**
     * Check if this dialect supports the given database product.
     */
    boolean supports(String databaseProductName);

    /**
     * Get the SQL to create a table.
     */
    String getCreateTableStatement(Table table);

    /**
     * Get the SQL to drop a table.
     */
    String getDropTableStatement(String tableName, boolean ifExists);

    /**
     * Get the SQL to add a column.
     */
    String getAddColumnStatement(String tableName, Column column);

    /**
     * Get the SQL to drop a column.
     */
    String getDropColumnStatement(String tableName, String columnName);

    /**
     * Get the SQL to modify/alter a column.
     */
    String getModifyColumnStatement(String tableName, Column column);

    /**
     * Get the SQL to rename a column.
     */
    String getRenameColumnStatement(String tableName, String oldName, String newName);

    /**
     * Get the SQL to add a primary key.
     */
    String getAddPrimaryKeyStatement(String tableName, PrimaryKey primaryKey);

    /**
     * Get the SQL to drop a primary key.
     */
    String getDropPrimaryKeyStatement(String tableName, String constraintName);

    /**
     * Get the SQL to add a foreign key.
     */
    String getAddForeignKeyStatement(String tableName, ForeignKey foreignKey);

    /**
     * Get the SQL to drop a foreign key.
     */
    String getDropForeignKeyStatement(String tableName, String constraintName);

    /**
     * Get the SQL to create an index.
     */
    String getCreateIndexStatement(Index index);

    /**
     * Get the SQL to drop an index.
     */
    String getDropIndexStatement(String tableName, String indexName);

    /**
     * Get the SQL to add a constraint.
     */
    String getAddConstraintStatement(String tableName, Constraint constraint);

    /**
     * Get the SQL to drop a constraint.
     */
    String getDropConstraintStatement(String tableName, String constraintName);

    /**
     * Get the column type definition for DDL.
     */
    String getColumnTypeDefinition(Column column);

    /**
     * Escape an identifier (table name, column name, etc.).
     */
    String escapeIdentifier(String identifier);

    /**
     * Get the auto-increment/identity syntax for this dialect.
     */
    String getAutoIncrementSyntax();

    /**
     * Check if the dialect supports IF EXISTS clause.
     */
    boolean supportsIfExists();

    /**
     * Check if the dialect supports IF NOT EXISTS clause.
     */
    boolean supportsIfNotExists();

    /**
     * Get the referential action SQL syntax.
     */
    String getReferentialActionSql(ForeignKey.ReferentialAction action);

    /**
     * Get the statement terminator (usually semicolon).
     */
    default String getStatementTerminator() {
        return ";";
    }

    /**
     * Wrap SQL statements with transaction if needed.
     */
    default String wrapInTransaction(String... statements) {
        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN;\n\n");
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

    /**
     * Get the BEGIN TRANSACTION statement.
     */
    default String beginTransaction() {
        return "BEGIN;";
    }

    /**
     * Get the COMMIT TRANSACTION statement.
     */
    default String commitTransaction() {
        return "COMMIT;";
    }

    /**
     * Get the ROLLBACK TRANSACTION statement.
     */
    default String rollbackTransaction() {
        return "ROLLBACK;";
    }

    // Convenience methods that accept model objects

    default String createTable(Table table) {
        return getCreateTableStatement(table);
    }

    default String dropTable(Table table) {
        return getDropTableStatement(table.getName(), supportsIfExists());
    }

    default String addColumn(Table table, Column column) {
        return getAddColumnStatement(table.getName(), column);
    }

    default String dropColumn(Table table, Column column) {
        return getDropColumnStatement(table.getName(), column.getName());
    }

    default String modifyColumn(Table table, Column column) {
        return getModifyColumnStatement(table.getName(), column);
    }

    default String addPrimaryKey(Table table, PrimaryKey primaryKey) {
        return getAddPrimaryKeyStatement(table.getName(), primaryKey);
    }

    default String dropPrimaryKey(Table table, PrimaryKey primaryKey) {
        return getDropPrimaryKeyStatement(table.getName(), primaryKey.getName());
    }

    default String addForeignKey(Table table, ForeignKey foreignKey) {
        return getAddForeignKeyStatement(table.getName(), foreignKey);
    }

    default String dropForeignKey(Table table, ForeignKey foreignKey) {
        return getDropForeignKeyStatement(table.getName(), foreignKey.getName());
    }

    default String createIndex(Table table, Index index) {
        return getCreateIndexStatement(index);
    }

    default String dropIndex(Table table, Index index) {
        return getDropIndexStatement(table.getName(), index.getName());
    }

    default String addConstraint(Table table, Constraint constraint) {
        return getAddConstraintStatement(table.getName(), constraint);
    }

    default String dropConstraint(Table table, Constraint constraint) {
        return getDropConstraintStatement(table.getName(), constraint.getName());
    }
}
