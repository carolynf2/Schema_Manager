package com.schemamanager.core.inspector;

import com.schemamanager.core.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * JDBC-based implementation of SchemaInspector using DatabaseMetaData API.
 */
public class JdbcSchemaInspector implements SchemaInspector {
    private static final Logger logger = LoggerFactory.getLogger(JdbcSchemaInspector.class);

    @Override
    public Database inspectDatabase(Connection connection) throws SQLException {
        logger.info("Starting database inspection");
        DatabaseMetaData metaData = connection.getMetaData();

        Database database = Database.builder()
                .productName(metaData.getDatabaseProductName())
                .productVersion(metaData.getDatabaseProductVersion())
                .driverName(metaData.getDriverName())
                .driverVersion(metaData.getDriverVersion())
                .url(metaData.getURL())
                .capturedAt(LocalDateTime.now())
                .build();

        // Extract all schemas
        List<String> catalogs = getCatalogs(connection);
        for (String catalog : catalogs) {
            List<String> schemas = getSchemas(connection, catalog);
            for (String schemaName : schemas) {
                try {
                    Schema schema = inspectSchema(connection, catalog, schemaName);
                    if (!schema.getTables().isEmpty()) {
                        database.getSchemas().add(schema);
                    }
                } catch (SQLException e) {
                    logger.warn("Failed to inspect schema {}.{}: {}",
                              catalog, schemaName, e.getMessage());
                }
            }
        }

        logger.info("Database inspection complete. Found {} schemas with {} tables",
                   database.getSchemas().size(), database.getTotalTableCount());
        return database;
    }

    @Override
    public Schema inspectSchema(Connection connection, String catalogName, String schemaName)
            throws SQLException {
        logger.debug("Inspecting schema: {}.{}", catalogName, schemaName);

        Schema schema = Schema.builder()
                .name(schemaName)
                .catalog(catalogName)
                .build();

        // Get all tables in this schema
        List<String> tableNames = getTables(connection, catalogName, schemaName);
        for (String tableName : tableNames) {
            try {
                Table table = inspectTable(connection, catalogName, schemaName, tableName);
                schema.getTables().add(table);
            } catch (SQLException e) {
                logger.warn("Failed to inspect table {}: {}", tableName, e.getMessage());
            }
        }

        logger.debug("Schema {} contains {} tables", schemaName, schema.getTables().size());
        return schema;
    }

    @Override
    public Table inspectTable(Connection connection, String catalogName, String schemaName,
                             String tableName) throws SQLException {
        logger.debug("Inspecting table: {}", tableName);
        DatabaseMetaData metaData = connection.getMetaData();

        Table table = Table.builder()
                .name(tableName)
                .catalog(catalogName)
                .schema(schemaName)
                .build();

        // Get table metadata
        try (ResultSet rs = metaData.getTables(catalogName, schemaName, tableName,
                                               new String[]{"TABLE", "VIEW"})) {
            if (rs.next()) {
                table.setType(rs.getString("TABLE_TYPE"));
                table.setRemarks(rs.getString("REMARKS"));
            }
        }

        // Extract columns
        table.setColumns(extractColumns(metaData, catalogName, schemaName, tableName));

        // Extract primary key
        table.setPrimaryKey(extractPrimaryKey(metaData, catalogName, schemaName, tableName));

        // Extract foreign keys
        table.setForeignKeys(extractForeignKeys(metaData, catalogName, schemaName, tableName));

        // Extract indexes
        table.setIndexes(extractIndexes(metaData, catalogName, schemaName, tableName));

        logger.debug("Table {} has {} columns, {} foreign keys, {} indexes",
                    tableName, table.getColumns().size(),
                    table.getForeignKeys().size(), table.getIndexes().size());

        return table;
    }

    @Override
    public List<String> getCatalogs(Connection connection) throws SQLException {
        List<String> catalogs = new ArrayList<>();
        DatabaseMetaData metaData = connection.getMetaData();

        try (ResultSet rs = metaData.getCatalogs()) {
            while (rs.next()) {
                catalogs.add(rs.getString("TABLE_CAT"));
            }
        }

        // If no catalogs, use current catalog
        if (catalogs.isEmpty()) {
            String currentCatalog = connection.getCatalog();
            if (currentCatalog != null && !currentCatalog.isEmpty()) {
                catalogs.add(currentCatalog);
            } else {
                catalogs.add(null); // Some DBs don't use catalogs
            }
        }

        return catalogs;
    }

    @Override
    public List<String> getSchemas(Connection connection, String catalogName) throws SQLException {
        List<String> schemas = new ArrayList<>();
        DatabaseMetaData metaData = connection.getMetaData();

        try (ResultSet rs = metaData.getSchemas(catalogName, null)) {
            while (rs.next()) {
                String schema = rs.getString("TABLE_SCHEM");
                // Filter out system schemas
                if (!isSystemSchema(schema)) {
                    schemas.add(schema);
                }
            }
        }

        // If no schemas found, use current schema or null
        if (schemas.isEmpty()) {
            try {
                String currentSchema = connection.getSchema();
                if (currentSchema != null && !currentSchema.isEmpty()) {
                    schemas.add(currentSchema);
                } else {
                    schemas.add(null);
                }
            } catch (SQLException e) {
                // Some drivers don't support getSchema()
                schemas.add(null);
            }
        }

        return schemas;
    }

    @Override
    public List<String> getTables(Connection connection, String catalogName, String schemaName)
            throws SQLException {
        List<String> tables = new ArrayList<>();
        DatabaseMetaData metaData = connection.getMetaData();

        try (ResultSet rs = metaData.getTables(catalogName, schemaName, "%",
                                               new String[]{"TABLE"})) {
            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME"));
            }
        }

        return tables;
    }

    /**
     * Extract columns for a table.
     */
    private List<Column> extractColumns(DatabaseMetaData metaData, String catalog,
                                       String schema, String tableName) throws SQLException {
        List<Column> columns = new ArrayList<>();

        try (ResultSet rs = metaData.getColumns(catalog, schema, tableName, "%")) {
            while (rs.next()) {
                Column column = Column.builder()
                        .name(rs.getString("COLUMN_NAME"))
                        .typeName(rs.getString("TYPE_NAME"))
                        .type(ColumnType.fromJdbcType(rs.getInt("DATA_TYPE")))
                        .size(rs.getInt("COLUMN_SIZE"))
                        .decimalDigits(getIntOrNull(rs, "DECIMAL_DIGITS"))
                        .nullable(rs.getInt("NULLABLE") == DatabaseMetaData.columnNullable)
                        .defaultValue(rs.getString("COLUMN_DEF"))
                        .remarks(rs.getString("REMARKS"))
                        .ordinalPosition(rs.getInt("ORDINAL_POSITION"))
                        .autoIncrement(isAutoIncrement(rs))
                        .build();

                columns.add(column);
            }
        }

        // Sort by ordinal position
        columns.sort(Comparator.comparingInt(Column::getOrdinalPosition));

        return columns;
    }

    /**
     * Extract primary key for a table.
     */
    private PrimaryKey extractPrimaryKey(DatabaseMetaData metaData, String catalog,
                                        String schema, String tableName) throws SQLException {
        Map<Integer, String> pkColumns = new TreeMap<>();
        String pkName = null;

        try (ResultSet rs = metaData.getPrimaryKeys(catalog, schema, tableName)) {
            while (rs.next()) {
                if (pkName == null) {
                    pkName = rs.getString("PK_NAME");
                }
                int keySeq = rs.getInt("KEY_SEQ");
                String columnName = rs.getString("COLUMN_NAME");
                pkColumns.put(keySeq, columnName);
            }
        }

        if (pkColumns.isEmpty()) {
            return null;
        }

        PrimaryKey primaryKey = new PrimaryKey();
        primaryKey.setName(pkName != null ? pkName : tableName + "_PK");
        primaryKey.setColumnNames(new ArrayList<>(pkColumns.values()));

        return primaryKey;
    }

    /**
     * Extract foreign keys for a table.
     */
    private List<ForeignKey> extractForeignKeys(DatabaseMetaData metaData, String catalog,
                                                String schema, String tableName) throws SQLException {
        Map<String, ForeignKey.Builder> fkBuilders = new LinkedHashMap<>();

        try (ResultSet rs = metaData.getImportedKeys(catalog, schema, tableName)) {
            while (rs.next()) {
                String fkName = rs.getString("FK_NAME");
                if (fkName == null) {
                    fkName = "FK_" + rs.getInt("KEY_SEQ");
                }

                ForeignKey.Builder builder = fkBuilders.computeIfAbsent(fkName, k ->
                        ForeignKey.builder()
                                .name(fkName)
                                .tableName(tableName)
                                .referencedTableName(rs.getString("PKTABLE_NAME"))
                );

                builder.addColumn(rs.getString("FKCOLUMN_NAME"));
                builder.addReferencedColumn(rs.getString("PKCOLUMN_NAME"));

                // Set referential actions
                int updateRule = rs.getInt("UPDATE_RULE");
                int deleteRule = rs.getInt("DELETE_RULE");
                builder.updateRule(mapReferentialAction(updateRule));
                builder.deleteRule(mapReferentialAction(deleteRule));
            }
        }

        return fkBuilders.values().stream()
                .map(ForeignKey.Builder::build)
                .toList();
    }

    /**
     * Extract indexes for a table.
     */
    private List<Index> extractIndexes(DatabaseMetaData metaData, String catalog,
                                      String schema, String tableName) throws SQLException {
        Map<String, Index.Builder> indexBuilders = new LinkedHashMap<>();

        try (ResultSet rs = metaData.getIndexInfo(catalog, schema, tableName, false, false)) {
            while (rs.next()) {
                String indexName = rs.getString("INDEX_NAME");
                if (indexName == null) {
                    continue; // Skip table statistics
                }

                boolean nonUnique = rs.getBoolean("NON_UNIQUE");
                String columnName = rs.getString("COLUMN_NAME");

                Index.Builder builder = indexBuilders.computeIfAbsent(indexName, k ->
                        Index.builder()
                                .name(indexName)
                                .tableName(tableName)
                                .unique(!nonUnique)
                );

                if (columnName != null) {
                    builder.addColumn(columnName);
                }
            }
        }

        return indexBuilders.values().stream()
                .map(Index.Builder::build)
                .toList();
    }

    /**
     * Check if column is auto-increment.
     */
    private boolean isAutoIncrement(ResultSet rs) throws SQLException {
        try {
            String autoIncrement = rs.getString("IS_AUTOINCREMENT");
            return "YES".equalsIgnoreCase(autoIncrement);
        } catch (SQLException e) {
            // Column might not exist in older JDBC drivers
            return false;
        }
    }

    /**
     * Get integer value or null if SQL NULL.
     */
    private Integer getIntOrNull(ResultSet rs, String columnName) throws SQLException {
        int value = rs.getInt(columnName);
        return rs.wasNull() ? null : value;
    }

    /**
     * Map JDBC referential action code to enum.
     */
    private ForeignKey.ReferentialAction mapReferentialAction(int jdbcAction) {
        return switch (jdbcAction) {
            case DatabaseMetaData.importedKeyCascade -> ForeignKey.ReferentialAction.CASCADE;
            case DatabaseMetaData.importedKeyRestrict -> ForeignKey.ReferentialAction.RESTRICT;
            case DatabaseMetaData.importedKeySetNull -> ForeignKey.ReferentialAction.SET_NULL;
            case DatabaseMetaData.importedKeyNoAction -> ForeignKey.ReferentialAction.NO_ACTION;
            case DatabaseMetaData.importedKeySetDefault -> ForeignKey.ReferentialAction.SET_DEFAULT;
            default -> ForeignKey.ReferentialAction.NO_ACTION;
        };
    }

    /**
     * Check if schema is a system schema that should be filtered out.
     */
    private boolean isSystemSchema(String schemaName) {
        if (schemaName == null) {
            return false;
        }
        String lower = schemaName.toLowerCase();
        return lower.equals("information_schema") ||
               lower.equals("pg_catalog") ||
               lower.equals("pg_toast") ||
               lower.equals("sys") ||
               lower.equals("mysql") ||
               lower.equals("performance_schema");
    }
}
