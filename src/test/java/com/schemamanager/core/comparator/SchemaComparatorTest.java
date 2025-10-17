package com.schemamanager.core.comparator;

import com.schemamanager.core.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SchemaComparator.
 */
class SchemaComparatorTest {

    private SchemaComparator comparator;

    @BeforeEach
    void setUp() {
        comparator = new SchemaComparator();
    }

    @Test
    void testIdenticalSchemas() {
        // Create identical schemas
        Schema source = createSampleSchema("test_schema");
        Schema target = createSampleSchema("test_schema");

        SchemaDifference diff = comparator.compare(source, target);

        assertTrue(diff.isIdentical(), "Schemas should be identical");
        assertEquals(0, diff.getTotalChangeCount(), "Should have no changes");
    }

    @Test
    void testTableAdded() {
        Schema source = createSampleSchema("test_schema");
        Schema target = createSampleSchema("test_schema");

        // Add a table to target
        Table newTable = Table.builder()
                .name("new_table")
                .addColumn(Column.builder()
                        .name("id")
                        .type(ColumnType.INTEGER)
                        .typeName("INT")
                        .nullable(false)
                        .build())
                .build();
        target.getTables().add(newTable);

        SchemaDifference diff = comparator.compare(source, target);

        assertFalse(diff.isIdentical(), "Schemas should differ");
        assertEquals(1, diff.getAddedTables().size(), "Should have 1 added table");
        assertEquals("new_table", diff.getAddedTables().get(0).getTableName());
    }

    @Test
    void testTableRemoved() {
        Schema source = createSampleSchema("test_schema");
        Schema target = Schema.builder()
                .name("test_schema")
                .build(); // Empty schema

        SchemaDifference diff = comparator.compare(source, target);

        assertFalse(diff.isIdentical(), "Schemas should differ");
        assertEquals(1, diff.getRemovedTables().size(), "Should have 1 removed table");
    }

    @Test
    void testColumnAdded() {
        Schema source = createSampleSchema("test_schema");
        Schema target = createSampleSchema("test_schema");

        // Add a column to the table in target
        Table targetTable = target.getTables().get(0);
        targetTable.getColumns().add(Column.builder()
                .name("new_column")
                .type(ColumnType.VARCHAR)
                .typeName("VARCHAR")
                .size(100)
                .nullable(true)
                .build());

        SchemaDifference diff = comparator.compare(source, target);

        assertFalse(diff.isIdentical(), "Schemas should differ");
        assertEquals(1, diff.getModifiedTables().size(), "Should have 1 modified table");

        TableDifference tableDiff = diff.getModifiedTables().get(0);
        assertEquals(1, tableDiff.getAddedColumns().size(), "Should have 1 added column");
        assertEquals("new_column", tableDiff.getAddedColumns().get(0).getColumnName());
    }

    @Test
    void testColumnTypeChanged() {
        Schema source = createSampleSchema("test_schema");
        Schema target = createSampleSchema("test_schema");

        // Change column type in target
        Table targetTable = target.getTables().get(0);
        Column emailColumn = targetTable.getColumn("email");
        emailColumn.setType(ColumnType.TEXT);
        emailColumn.setTypeName("TEXT");
        emailColumn.setSize(null);

        SchemaDifference diff = comparator.compare(source, target);

        assertFalse(diff.isIdentical(), "Schemas should differ");
        assertEquals(1, diff.getModifiedTables().size(), "Should have 1 modified table");

        TableDifference tableDiff = diff.getModifiedTables().get(0);
        List<ColumnDifference> modifiedColumns = tableDiff.getModifiedColumns();

        assertEquals(1, modifiedColumns.size(), "Should have 1 modified column");
        assertEquals(ChangeType.COLUMN_TYPE_CHANGED, modifiedColumns.get(0).getChangeType());
    }

    @Test
    void testColumnNullabilityChanged() {
        Schema source = createSampleSchema("test_schema");
        Schema target = createSampleSchema("test_schema");

        // Change nullability in target
        Table targetTable = target.getTables().get(0);
        Column emailColumn = targetTable.getColumn("email");
        emailColumn.setNullable(false);

        SchemaDifference diff = comparator.compare(source, target);

        assertFalse(diff.isIdentical(), "Schemas should differ");

        TableDifference tableDiff = diff.getModifiedTables().get(0);
        List<ColumnDifference> modifiedColumns = tableDiff.getModifiedColumns();

        assertEquals(1, modifiedColumns.size(), "Should have 1 modified column");
        assertTrue(modifiedColumns.get(0).getChangeType().isModification());
    }

    @Test
    void testPrimaryKeyAdded() {
        Schema source = createSampleSchema("test_schema");
        Schema target = createSampleSchema("test_schema");

        // Remove primary key from source
        source.getTables().get(0).setPrimaryKey(null);

        SchemaDifference diff = comparator.compare(source, target);

        assertFalse(diff.isIdentical(), "Schemas should differ");

        TableDifference tableDiff = diff.getModifiedTables().get(0);
        assertEquals(ChangeType.PRIMARY_KEY_ADDED, tableDiff.getPrimaryKeyChangeType());
    }

    @Test
    void testForeignKeyAdded() {
        Schema source = createSampleSchema("test_schema");
        Schema target = createSampleSchema("test_schema");

        // Add foreign key to target
        ForeignKey fk = ForeignKey.builder()
                .name("fk_user_department")
                .tableName("users")
                .addColumn("department_id")
                .referencedTableName("departments")
                .addReferencedColumn("id")
                .build();
        target.getTables().get(0).getForeignKeys().add(fk);

        SchemaDifference diff = comparator.compare(source, target);

        assertFalse(diff.isIdentical(), "Schemas should differ");

        TableDifference tableDiff = diff.getModifiedTables().get(0);
        assertEquals(1, tableDiff.getAddedForeignKeys().size(), "Should have 1 added foreign key");
    }

    @Test
    void testIndexAdded() {
        Schema source = createSampleSchema("test_schema");
        Schema target = createSampleSchema("test_schema");

        // Add index to target
        Index index = Index.builder()
                .name("idx_email")
                .tableName("users")
                .addColumn("email")
                .unique(true)
                .build();
        target.getTables().get(0).getIndexes().add(index);

        SchemaDifference diff = comparator.compare(source, target);

        assertFalse(diff.isIdentical(), "Schemas should differ");

        TableDifference tableDiff = diff.getModifiedTables().get(0);
        assertEquals(1, tableDiff.getAddedIndexes().size(), "Should have 1 added index");
    }

    @Test
    void testChangeSummary() {
        Schema source = createSampleSchema("test_schema");
        Schema target = createSampleSchema("test_schema");

        // Make multiple changes
        // 1. Add a column
        target.getTables().get(0).getColumns().add(Column.builder()
                .name("created_at")
                .type(ColumnType.TIMESTAMP)
                .typeName("TIMESTAMP")
                .build());

        // 2. Change column type
        target.getTables().get(0).getColumn("email").setType(ColumnType.TEXT);

        // 3. Add an index
        target.getTables().get(0).getIndexes().add(Index.builder()
                .name("idx_email")
                .tableName("users")
                .addColumn("email")
                .build());

        SchemaDifference diff = comparator.compare(source, target);

        assertFalse(diff.isIdentical(), "Schemas should differ");
        assertTrue(diff.getTotalChangeCount() >= 3, "Should have at least 3 changes");

        // Test summary string
        String summary = diff.getSummaryString();
        assertNotNull(summary);
        assertTrue(summary.contains("Modified"), "Summary should mention modified tables");
    }

    /**
     * Helper method to create a sample schema for testing.
     */
    private Schema createSampleSchema(String name) {
        // Create a simple users table
        Column idColumn = Column.builder()
                .name("id")
                .type(ColumnType.INTEGER)
                .typeName("INT")
                .nullable(false)
                .autoIncrement(true)
                .ordinalPosition(1)
                .build();

        Column nameColumn = Column.builder()
                .name("name")
                .type(ColumnType.VARCHAR)
                .typeName("VARCHAR")
                .size(100)
                .nullable(false)
                .ordinalPosition(2)
                .build();

        Column emailColumn = Column.builder()
                .name("email")
                .type(ColumnType.VARCHAR)
                .typeName("VARCHAR")
                .size(255)
                .nullable(true)
                .ordinalPosition(3)
                .build();

        PrimaryKey pk = new PrimaryKey("pk_users", List.of("id"));

        Table usersTable = Table.builder()
                .name("users")
                .addColumn(idColumn)
                .addColumn(nameColumn)
                .addColumn(emailColumn)
                .primaryKey(pk)
                .build();

        return Schema.builder()
                .name(name)
                .addTable(usersTable)
                .build();
    }
}
