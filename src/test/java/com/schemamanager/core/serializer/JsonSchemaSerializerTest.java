package com.schemamanager.core.serializer;

import com.schemamanager.core.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JsonSchemaSerializer.
 */
class JsonSchemaSerializerTest {

    private JsonSchemaSerializer serializer;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        serializer = new JsonSchemaSerializer(true);
    }

    @Test
    void testSerializeAndDeserializeDatabase() throws IOException {
        // Create a sample database
        Database database = createSampleDatabase();

        // Serialize to string
        String json = serializer.serializeToString(database);

        assertNotNull(json);
        assertTrue(json.contains("test_database"));
        assertTrue(json.contains("users"));
        assertTrue(json.contains("id"));

        // Deserialize from string
        Database deserialized = serializer.deserializeFromString(json);

        assertNotNull(deserialized);
        assertEquals(database.getName(), deserialized.getName());
        assertEquals(database.getProductName(), deserialized.getProductName());
        assertEquals(database.getSchemas().size(), deserialized.getSchemas().size());
    }

    @Test
    void testSerializeAndDeserializeDatabaseToFile() throws IOException {
        Database database = createSampleDatabase();

        // Serialize to file
        File file = tempDir.resolve("database.json").toFile();
        serializer.serialize(database, file);

        assertTrue(file.exists());
        assertTrue(file.length() > 0);

        // Deserialize from file
        Database deserialized = serializer.deserialize(file);

        assertNotNull(deserialized);
        assertEquals(database.getName(), deserialized.getName());
        assertEquals(database.getTotalTableCount(), deserialized.getTotalTableCount());
    }

    @Test
    void testSerializeAndDeserializeSchema() throws IOException {
        Schema schema = createSampleSchema();

        // Serialize to string
        String json = serializer.serializeSchemaToString(schema);

        assertNotNull(json);
        assertTrue(json.contains("test_schema"));
        assertTrue(json.contains("users"));

        // Deserialize from string
        Schema deserialized = serializer.deserializeSchemaFromString(json);

        assertNotNull(deserialized);
        assertEquals(schema.getName(), deserialized.getName());
        assertEquals(schema.getTables().size(), deserialized.getTables().size());
    }

    @Test
    void testSerializeSchemaToFile() throws IOException {
        Schema schema = createSampleSchema();

        // Serialize to file
        File file = tempDir.resolve("schema.json").toFile();
        serializer.serializeSchema(schema, file);

        assertTrue(file.exists());

        // Deserialize from file
        Schema deserialized = serializer.deserializeSchema(file);

        assertNotNull(deserialized);
        assertEquals(schema.getName(), deserialized.getName());
        assertEquals(schema.getTableCount(), deserialized.getTableCount());
    }

    @Test
    void testSerializeCompleteTableStructure() throws IOException {
        Schema schema = createCompleteSchema();

        String json = serializer.serializeSchemaToString(schema);
        Schema deserialized = serializer.deserializeSchemaFromString(json);

        // Verify table
        Table originalTable = schema.getTables().get(0);
        Table deserializedTable = deserialized.getTables().get(0);

        assertEquals(originalTable.getName(), deserializedTable.getName());
        assertEquals(originalTable.getColumns().size(), deserializedTable.getColumns().size());

        // Verify columns
        Column originalColumn = originalTable.getColumns().get(0);
        Column deserializedColumn = deserializedTable.getColumns().get(0);

        assertEquals(originalColumn.getName(), deserializedColumn.getName());
        assertEquals(originalColumn.getType(), deserializedColumn.getType());
        assertEquals(originalColumn.isNullable(), deserializedColumn.isNullable());
        assertEquals(originalColumn.isAutoIncrement(), deserializedColumn.isAutoIncrement());

        // Verify primary key
        assertNotNull(deserializedTable.getPrimaryKey());
        assertEquals(originalTable.getPrimaryKey().getName(),
                    deserializedTable.getPrimaryKey().getName());

        // Verify foreign keys
        assertEquals(originalTable.getForeignKeys().size(),
                    deserializedTable.getForeignKeys().size());

        // Verify indexes
        assertEquals(originalTable.getIndexes().size(),
                    deserializedTable.getIndexes().size());
    }

    @Test
    void testSerializeWithOutputStream() throws IOException {
        Database database = createSampleDatabase();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        serializer.serialize(database, baos);

        assertTrue(baos.size() > 0);

        // Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        Database deserialized = serializer.deserialize(bais);

        assertNotNull(deserialized);
        assertEquals(database.getName(), deserialized.getName());
    }

    @Test
    void testFileExtensionAndContentType() {
        assertEquals("json", serializer.getFileExtension());
        assertEquals("application/json", serializer.getContentType());
    }

    @Test
    void testPrettyPrint() {
        JsonSchemaSerializer prettySerializer = new JsonSchemaSerializer(true);
        JsonSchemaSerializer compactSerializer = new JsonSchemaSerializer(false);

        Schema schema = createSampleSchema();

        try {
            String prettyJson = prettySerializer.serializeSchemaToString(schema);
            String compactJson = compactSerializer.serializeSchemaToString(schema);

            assertTrue(prettyJson.length() > compactJson.length());
            assertTrue(prettyJson.contains("\n"));
            assertFalse(compactJson.contains("\n  "));
        } catch (IOException e) {
            fail("Serialization failed: " + e.getMessage());
        }
    }

    @Test
    void testDeserializeNonExistentFile() {
        File nonExistentFile = new File("non_existent_file.json");

        assertThrows(FileNotFoundException.class, () -> {
            serializer.deserialize(nonExistentFile);
        });
    }

    @Test
    void testDeserializeNullString() {
        assertThrows(IllegalArgumentException.class, () -> {
            serializer.deserializeFromString(null);
        });
    }

    @Test
    void testDeserializeEmptyString() {
        assertThrows(IllegalArgumentException.class, () -> {
            serializer.deserializeFromString("");
        });
    }

    @Test
    void testLocalDateTimeSerialization() throws IOException {
        Database database = Database.builder()
                .name("test")
                .productName("MySQL")
                .capturedAt(LocalDateTime.of(2025, 1, 15, 10, 30, 0))
                .build();

        String json = serializer.serializeToString(database);

        assertTrue(json.contains("2025"));
        assertTrue(json.contains("capturedAt"));

        Database deserialized = serializer.deserializeFromString(json);
        assertEquals(database.getCapturedAt().getYear(), deserialized.getCapturedAt().getYear());
    }

    // Helper methods

    private Database createSampleDatabase() {
        Schema schema = createSampleSchema();

        return Database.builder()
                .name("test_database")
                .productName("MySQL")
                .productVersion("8.0.30")
                .driverName("MySQL Connector/J")
                .driverVersion("8.2.0")
                .url("jdbc:mysql://localhost:3306/test")
                .addSchema(schema)
                .capturedAt(LocalDateTime.now())
                .build();
    }

    private Schema createSampleSchema() {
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

        PrimaryKey pk = new PrimaryKey("pk_users", List.of("id"));

        Table usersTable = Table.builder()
                .name("users")
                .catalog("test_database")
                .schema("test_schema")
                .type("TABLE")
                .addColumn(idColumn)
                .addColumn(nameColumn)
                .primaryKey(pk)
                .build();

        return Schema.builder()
                .name("test_schema")
                .catalog("test_database")
                .addTable(usersTable)
                .build();
    }

    private Schema createCompleteSchema() {
        // Create columns
        Column idColumn = Column.builder()
                .name("id")
                .type(ColumnType.INTEGER)
                .typeName("INT")
                .nullable(false)
                .autoIncrement(true)
                .build();

        Column emailColumn = Column.builder()
                .name("email")
                .type(ColumnType.VARCHAR)
                .typeName("VARCHAR")
                .size(255)
                .nullable(false)
                .defaultValue("''")
                .build();

        // Create primary key
        PrimaryKey pk = new PrimaryKey("pk_users", List.of("id"));

        // Create foreign key
        ForeignKey fk = ForeignKey.builder()
                .name("fk_user_department")
                .tableName("users")
                .addColumn("department_id")
                .referencedTableName("departments")
                .addReferencedColumn("id")
                .updateRule(ForeignKey.ReferentialAction.CASCADE)
                .deleteRule(ForeignKey.ReferentialAction.RESTRICT)
                .build();

        // Create index
        Index idx = Index.builder()
                .name("idx_email")
                .tableName("users")
                .addColumn("email")
                .unique(true)
                .type(Index.IndexType.BTREE)
                .build();

        // Create table
        Table table = Table.builder()
                .name("users")
                .catalog("test_db")
                .schema("public")
                .type("TABLE")
                .addColumn(idColumn)
                .addColumn(emailColumn)
                .primaryKey(pk)
                .addForeignKey(fk)
                .addIndex(idx)
                .build();

        return Schema.builder()
                .name("public")
                .catalog("test_db")
                .addTable(table)
                .build();
    }
}
