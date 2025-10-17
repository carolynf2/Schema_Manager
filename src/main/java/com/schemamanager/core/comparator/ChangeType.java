package com.schemamanager.core.comparator;

/**
 * Enumeration of possible change types in schema comparison.
 */
public enum ChangeType {
    // Schema-level changes
    SCHEMA_ADDED,
    SCHEMA_REMOVED,

    // Table-level changes
    TABLE_ADDED,
    TABLE_REMOVED,
    TABLE_MODIFIED,

    // Column-level changes
    COLUMN_ADDED,
    COLUMN_REMOVED,
    COLUMN_MODIFIED,
    COLUMN_TYPE_CHANGED,
    COLUMN_NULLABILITY_CHANGED,
    COLUMN_DEFAULT_CHANGED,
    COLUMN_AUTO_INCREMENT_CHANGED,

    // Primary key changes
    PRIMARY_KEY_ADDED,
    PRIMARY_KEY_REMOVED,
    PRIMARY_KEY_MODIFIED,

    // Foreign key changes
    FOREIGN_KEY_ADDED,
    FOREIGN_KEY_REMOVED,
    FOREIGN_KEY_MODIFIED,

    // Index changes
    INDEX_ADDED,
    INDEX_REMOVED,
    INDEX_MODIFIED,

    // Constraint changes
    CONSTRAINT_ADDED,
    CONSTRAINT_REMOVED,
    CONSTRAINT_MODIFIED;

    /**
     * Check if this is an addition change.
     */
    public boolean isAddition() {
        return name().endsWith("_ADDED");
    }

    /**
     * Check if this is a removal change.
     */
    public boolean isRemoval() {
        return name().endsWith("_REMOVED");
    }

    /**
     * Check if this is a modification change.
     */
    public boolean isModification() {
        return name().endsWith("_MODIFIED") || name().endsWith("_CHANGED");
    }

    /**
     * Get severity level (for prioritization).
     */
    public int getSeverity() {
        return switch (this) {
            case TABLE_REMOVED, COLUMN_REMOVED, PRIMARY_KEY_REMOVED -> 3; // High severity
            case COLUMN_TYPE_CHANGED, COLUMN_NULLABILITY_CHANGED, FOREIGN_KEY_REMOVED -> 2; // Medium severity
            default -> 1; // Low severity
        };
    }
}
