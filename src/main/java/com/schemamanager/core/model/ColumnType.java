package com.schemamanager.core.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Enumeration of standard SQL column types with JDBC type mappings.
 */
public enum ColumnType {
    // Character types
    CHAR(1, "CHAR"),
    VARCHAR(12, "VARCHAR"),
    LONGVARCHAR(-1, "LONGVARCHAR"),
    NCHAR(-15, "NCHAR"),
    NVARCHAR(-9, "NVARCHAR"),
    LONGNVARCHAR(-16, "LONGNVARCHAR"),
    TEXT(2005, "TEXT"),

    // Numeric types
    TINYINT(-6, "TINYINT"),
    SMALLINT(5, "SMALLINT"),
    INTEGER(4, "INTEGER"),
    BIGINT(-5, "BIGINT"),
    DECIMAL(3, "DECIMAL"),
    NUMERIC(2, "NUMERIC"),
    FLOAT(6, "FLOAT"),
    REAL(7, "REAL"),
    DOUBLE(8, "DOUBLE"),

    // Binary types
    BINARY(-2, "BINARY"),
    VARBINARY(-3, "VARBINARY"),
    LONGVARBINARY(-4, "LONGVARBINARY"),
    BLOB(2004, "BLOB"),

    // Date/Time types
    DATE(91, "DATE"),
    TIME(92, "TIME"),
    TIMESTAMP(93, "TIMESTAMP"),
    TIME_WITH_TIMEZONE(2013, "TIME_WITH_TIMEZONE"),
    TIMESTAMP_WITH_TIMEZONE(2014, "TIMESTAMP_WITH_TIMEZONE"),

    // Boolean type
    BOOLEAN(16, "BOOLEAN"),
    BIT(-7, "BIT"),

    // Other types
    CLOB(2005, "CLOB"),
    NCLOB(2011, "NCLOB"),
    JSON(2000, "JSON"),
    XML(2009, "XML"),
    ARRAY(2003, "ARRAY"),
    STRUCT(2002, "STRUCT"),
    REF(2006, "REF"),
    DATALINK(70, "DATALINK"),
    ROWID(-8, "ROWID"),
    SQLXML(2009, "SQLXML"),

    // Unknown/Other
    OTHER(1111, "OTHER"),
    UNKNOWN(0, "UNKNOWN");

    private final int jdbcType;
    private final String typeName;

    private static final Map<Integer, ColumnType> JDBC_TYPE_MAP = new HashMap<>();

    static {
        for (ColumnType type : values()) {
            JDBC_TYPE_MAP.put(type.jdbcType, type);
        }
    }

    ColumnType(int jdbcType, String typeName) {
        this.jdbcType = jdbcType;
        this.typeName = typeName;
    }

    public int getJdbcType() {
        return jdbcType;
    }

    public String getTypeName() {
        return typeName;
    }

    /**
     * Get ColumnType from JDBC type code.
     */
    public static ColumnType fromJdbcType(int jdbcType) {
        return JDBC_TYPE_MAP.getOrDefault(jdbcType, UNKNOWN);
    }

    /**
     * Parse ColumnType from type name string.
     */
    public static ColumnType fromTypeName(String typeName) {
        if (typeName == null || typeName.isEmpty()) {
            return UNKNOWN;
        }

        String normalized = typeName.trim().toUpperCase();
        // Extract base type (e.g., "VARCHAR(255)" -> "VARCHAR")
        int parenIndex = normalized.indexOf('(');
        if (parenIndex > 0) {
            normalized = normalized.substring(0, parenIndex);
        }

        try {
            return ColumnType.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            // Check for common aliases
            return switch (normalized) {
                case "INT" -> INTEGER;
                case "LONG" -> BIGINT;
                case "STRING", "MEDIUMTEXT", "LONGTEXT" -> TEXT;
                case "BYTES" -> VARBINARY;
                case "BOOL" -> BOOLEAN;
                default -> OTHER;
            };
        }
    }
}
