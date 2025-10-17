package com.schemamanager.core.inspector;

import com.schemamanager.core.model.Database;
import com.schemamanager.core.model.Schema;
import com.schemamanager.core.model.Table;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface for inspecting database schemas.
 */
public interface SchemaInspector {

    /**
     * Inspect and extract the complete database schema.
     */
    Database inspectDatabase(Connection connection) throws SQLException;

    /**
     * Inspect and extract a specific schema.
     */
    Schema inspectSchema(Connection connection, String catalogName, String schemaName) throws SQLException;

    /**
     * Inspect and extract a specific table.
     */
    Table inspectTable(Connection connection, String catalogName, String schemaName, String tableName) throws SQLException;

    /**
     * Get list of available catalog names.
     */
    List<String> getCatalogs(Connection connection) throws SQLException;

    /**
     * Get list of available schema names in a catalog.
     */
    List<String> getSchemas(Connection connection, String catalogName) throws SQLException;

    /**
     * Get list of table names in a schema.
     */
    List<String> getTables(Connection connection, String catalogName, String schemaName) throws SQLException;
}
