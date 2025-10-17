package com.schemamanager.database.dialect;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory for detecting and creating appropriate database dialects.
 */
public class DialectFactory {
    private static final Logger logger = LoggerFactory.getLogger(DialectFactory.class);
    private static final List<DatabaseDialect> AVAILABLE_DIALECTS = new ArrayList<>();

    static {
        // Register all available dialects
        AVAILABLE_DIALECTS.add(new MySQLDialect());
        AVAILABLE_DIALECTS.add(new PostgreSQLDialect());
        // Add more dialects as they are implemented
    }

    /**
     * Detect and return the appropriate dialect for the given database connection.
     */
    public static DatabaseDialect getDialect(Connection connection) throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();
        String productName = metaData.getDatabaseProductName();
        return getDialect(productName);
    }

    /**
     * Get dialect by database product name.
     */
    public static DatabaseDialect getDialect(String databaseProductName) {
        if (databaseProductName == null) {
            logger.warn("Database product name is null, using generic dialect");
            return new GenericDialect();
        }

        for (DatabaseDialect dialect : AVAILABLE_DIALECTS) {
            if (dialect.supports(databaseProductName)) {
                logger.info("Selected dialect: {} for database: {}",
                          dialect.getName(), databaseProductName);
                return dialect;
            }
        }

        logger.warn("No specific dialect found for: {}, using generic dialect",
                   databaseProductName);
        return new GenericDialect();
    }

    /**
     * Get dialect by name.
     */
    public static DatabaseDialect getDialectByName(String dialectName) {
        if (dialectName == null || dialectName.isEmpty()) {
            return new GenericDialect();
        }

        for (DatabaseDialect dialect : AVAILABLE_DIALECTS) {
            if (dialect.getName().equalsIgnoreCase(dialectName)) {
                return dialect;
            }
        }

        throw new IllegalArgumentException("Unknown dialect: " + dialectName);
    }

    /**
     * Get list of all available dialect names.
     */
    public static List<String> getAvailableDialectNames() {
        List<String> names = new ArrayList<>();
        for (DatabaseDialect dialect : AVAILABLE_DIALECTS) {
            names.add(dialect.getName());
        }
        return names;
    }

    /**
     * Generic/fallback dialect for unsupported databases.
     */
    private static class GenericDialect extends AbstractDatabaseDialect {
        @Override
        public String getName() {
            return "Generic";
        }

        @Override
        public boolean supports(String databaseProductName) {
            return true; // Fallback dialect
        }

        @Override
        public String getCreateTableStatement(com.schemamanager.core.model.Table table) {
            StringBuilder sb = new StringBuilder();
            sb.append("CREATE TABLE ");
            sb.append(escapeIdentifier(table.getName()));
            sb.append(" (\n    ");
            sb.append(buildColumnsDefinition(table));
            if (table.getPrimaryKey() != null) {
                sb.append(buildPrimaryKeyClause(table.getPrimaryKey()));
            }
            sb.append("\n)");
            return sb.toString();
        }

        @Override
        public String getModifyColumnStatement(String tableName,
                                              com.schemamanager.core.model.Column column) {
            return String.format("ALTER TABLE %s ALTER COLUMN %s %s",
                    escapeIdentifier(tableName),
                    escapeIdentifier(column.getName()),
                    getColumnTypeDefinition(column));
        }

        @Override
        public String getRenameColumnStatement(String tableName, String oldName, String newName) {
            return String.format("ALTER TABLE %s RENAME COLUMN %s TO %s",
                    escapeIdentifier(tableName),
                    escapeIdentifier(oldName),
                    escapeIdentifier(newName));
        }

        @Override
        public String getAddConstraintStatement(String tableName,
                                               com.schemamanager.core.model.Constraint constraint) {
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
                            "Constraint type " + constraint.getType() + " not supported");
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
            // Use double quotes as default
            return "\"" + identifier.replace("\"", "\"\"") + "\"";
        }
    }
}
