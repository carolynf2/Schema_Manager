package com.schemamanager.database.dialect;

import com.schemamanager.core.model.*;

import java.util.stream.Collectors;

/**
 * Abstract base class for database dialects with common functionality.
 */
public abstract class AbstractDatabaseDialect implements DatabaseDialect {

    @Override
    public String getDropTableStatement(String tableName, boolean ifExists) {
        StringBuilder sb = new StringBuilder("DROP TABLE ");
        if (ifExists && supportsIfExists()) {
            sb.append("IF EXISTS ");
        }
        sb.append(escapeIdentifier(tableName));
        return sb.toString();
    }

    @Override
    public String getAddColumnStatement(String tableName, Column column) {
        return String.format("ALTER TABLE %s ADD COLUMN %s %s",
                escapeIdentifier(tableName),
                escapeIdentifier(column.getName()),
                getColumnTypeDefinition(column));
    }

    @Override
    public String getDropColumnStatement(String tableName, String columnName) {
        return String.format("ALTER TABLE %s DROP COLUMN %s",
                escapeIdentifier(tableName),
                escapeIdentifier(columnName));
    }

    @Override
    public String getAddPrimaryKeyStatement(String tableName, PrimaryKey primaryKey) {
        String columns = primaryKey.getColumnNames().stream()
                .map(this::escapeIdentifier)
                .collect(Collectors.joining(", "));

        return String.format("ALTER TABLE %s ADD CONSTRAINT %s PRIMARY KEY (%s)",
                escapeIdentifier(tableName),
                escapeIdentifier(primaryKey.getName()),
                columns);
    }

    @Override
    public String getDropPrimaryKeyStatement(String tableName, String constraintName) {
        return String.format("ALTER TABLE %s DROP CONSTRAINT %s",
                escapeIdentifier(tableName),
                escapeIdentifier(constraintName));
    }

    @Override
    public String getAddForeignKeyStatement(String tableName, ForeignKey foreignKey) {
        String columns = foreignKey.getColumnNames().stream()
                .map(this::escapeIdentifier)
                .collect(Collectors.joining(", "));

        String refColumns = foreignKey.getReferencedColumnNames().stream()
                .map(this::escapeIdentifier)
                .collect(Collectors.joining(", "));

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("ALTER TABLE %s ADD CONSTRAINT %s FOREIGN KEY (%s) REFERENCES %s (%s)",
                escapeIdentifier(tableName),
                escapeIdentifier(foreignKey.getName()),
                columns,
                escapeIdentifier(foreignKey.getReferencedTableName()),
                refColumns));

        if (foreignKey.getUpdateRule() != null) {
            sb.append(" ON UPDATE ").append(getReferentialActionSql(foreignKey.getUpdateRule()));
        }
        if (foreignKey.getDeleteRule() != null) {
            sb.append(" ON DELETE ").append(getReferentialActionSql(foreignKey.getDeleteRule()));
        }

        return sb.toString();
    }

    @Override
    public String getDropForeignKeyStatement(String tableName, String constraintName) {
        return String.format("ALTER TABLE %s DROP FOREIGN KEY %s",
                escapeIdentifier(tableName),
                escapeIdentifier(constraintName));
    }

    @Override
    public String getCreateIndexStatement(Index index) {
        StringBuilder sb = new StringBuilder("CREATE ");
        if (index.isUnique()) {
            sb.append("UNIQUE ");
        }
        sb.append("INDEX ");
        sb.append(escapeIdentifier(index.getName()));
        sb.append(" ON ");
        sb.append(escapeIdentifier(index.getTableName()));
        sb.append(" (");
        sb.append(index.getColumnNames().stream()
                .map(this::escapeIdentifier)
                .collect(Collectors.joining(", ")));
        sb.append(")");
        return sb.toString();
    }

    @Override
    public String getDropIndexStatement(String tableName, String indexName) {
        return String.format("DROP INDEX %s ON %s",
                escapeIdentifier(indexName),
                escapeIdentifier(tableName));
    }

    @Override
    public String getDropConstraintStatement(String tableName, String constraintName) {
        return String.format("ALTER TABLE %s DROP CONSTRAINT %s",
                escapeIdentifier(tableName),
                escapeIdentifier(constraintName));
    }

    @Override
    public String getReferentialActionSql(ForeignKey.ReferentialAction action) {
        return switch (action) {
            case CASCADE -> "CASCADE";
            case RESTRICT -> "RESTRICT";
            case SET_NULL -> "SET NULL";
            case NO_ACTION -> "NO ACTION";
            case SET_DEFAULT -> "SET DEFAULT";
        };
    }

    @Override
    public String getColumnTypeDefinition(Column column) {
        StringBuilder sb = new StringBuilder();
        sb.append(column.getFullTypeName());

        if (!column.isNullable()) {
            sb.append(" NOT NULL");
        }

        if (column.isAutoIncrement()) {
            sb.append(" ").append(getAutoIncrementSyntax());
        }

        if (column.getDefaultValue() != null && !column.getDefaultValue().isEmpty()) {
            sb.append(" DEFAULT ").append(column.getDefaultValue());
        }

        return sb.toString();
    }

    @Override
    public boolean supportsIfExists() {
        return true;
    }

    @Override
    public boolean supportsIfNotExists() {
        return true;
    }

    /**
     * Helper method to build CREATE TABLE statement columns part.
     */
    protected String buildColumnsDefinition(Table table) {
        return table.getColumns().stream()
                .map(col -> escapeIdentifier(col.getName()) + " " + getColumnTypeDefinition(col))
                .collect(Collectors.joining(",\n    "));
    }

    /**
     * Helper method to build PRIMARY KEY clause.
     */
    protected String buildPrimaryKeyClause(PrimaryKey primaryKey) {
        if (primaryKey == null || primaryKey.getColumnNames().isEmpty()) {
            return "";
        }

        String columns = primaryKey.getColumnNames().stream()
                .map(this::escapeIdentifier)
                .collect(Collectors.joining(", "));

        return String.format(",\n    CONSTRAINT %s PRIMARY KEY (%s)",
                escapeIdentifier(primaryKey.getName()),
                columns);
    }
}
