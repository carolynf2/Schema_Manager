package com.schemamanager.core.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.schemamanager.core.model.Database;
import com.schemamanager.core.model.Schema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * JSON implementation of SchemaSerializer using Jackson.
 */
public class JsonSchemaSerializer implements SchemaSerializer {
    private static final Logger logger = LoggerFactory.getLogger(JsonSchemaSerializer.class);

    private final ObjectMapper objectMapper;
    private final boolean prettyPrint;

    public JsonSchemaSerializer() {
        this(true);
    }

    public JsonSchemaSerializer(boolean prettyPrint) {
        this.prettyPrint = prettyPrint;
        this.objectMapper = createObjectMapper();
    }

    /**
     * Create and configure ObjectMapper.
     */
    private ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // Register Java 8 date/time module for LocalDateTime support
        mapper.registerModule(new JavaTimeModule());

        // Disable writing dates as timestamps
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Enable pretty printing if requested
        if (prettyPrint) {
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
        }

        // Ignore empty collections and null values
        mapper.configure(SerializationFeature.WRITE_EMPTY_JSON_ARRAYS, false);

        return mapper;
    }

    @Override
    public void serialize(Database database, File file) throws IOException {
        logger.info("Serializing database to JSON file: {}", file.getAbsolutePath());

        // Ensure parent directory exists
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            objectMapper.writeValue(writer, database);
            logger.info("Successfully serialized database with {} schemas",
                       database.getSchemas().size());
        }
    }

    @Override
    public void serialize(Database database, OutputStream outputStream) throws IOException {
        logger.debug("Serializing database to output stream");
        objectMapper.writeValue(outputStream, database);
    }

    @Override
    public String serializeToString(Database database) throws IOException {
        logger.debug("Serializing database to string");
        return objectMapper.writeValueAsString(database);
    }

    @Override
    public Database deserialize(File file) throws IOException {
        logger.info("Deserializing database from JSON file: {}", file.getAbsolutePath());

        if (!file.exists()) {
            throw new FileNotFoundException("File not found: " + file.getAbsolutePath());
        }

        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            Database database = objectMapper.readValue(reader, Database.class);
            logger.info("Successfully deserialized database with {} schemas",
                       database.getSchemas().size());
            return database;
        }
    }

    @Override
    public Database deserialize(InputStream inputStream) throws IOException {
        logger.debug("Deserializing database from input stream");
        return objectMapper.readValue(inputStream, Database.class);
    }

    @Override
    public Database deserializeFromString(String content) throws IOException {
        logger.debug("Deserializing database from string");
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Content cannot be null or empty");
        }
        return objectMapper.readValue(content, Database.class);
    }

    @Override
    public void serializeSchema(Schema schema, File file) throws IOException {
        logger.info("Serializing schema to JSON file: {}", file.getAbsolutePath());

        // Ensure parent directory exists
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            objectMapper.writeValue(writer, schema);
            logger.info("Successfully serialized schema {} with {} tables",
                       schema.getName(), schema.getTables().size());
        }
    }

    @Override
    public void serializeSchema(Schema schema, OutputStream outputStream) throws IOException {
        logger.debug("Serializing schema to output stream");
        objectMapper.writeValue(outputStream, schema);
    }

    @Override
    public String serializeSchemaToString(Schema schema) throws IOException {
        logger.debug("Serializing schema to string");
        return objectMapper.writeValueAsString(schema);
    }

    @Override
    public Schema deserializeSchema(File file) throws IOException {
        logger.info("Deserializing schema from JSON file: {}", file.getAbsolutePath());

        if (!file.exists()) {
            throw new FileNotFoundException("File not found: " + file.getAbsolutePath());
        }

        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            Schema schema = objectMapper.readValue(reader, Schema.class);
            logger.info("Successfully deserialized schema {} with {} tables",
                       schema.getName(), schema.getTables().size());
            return schema;
        }
    }

    @Override
    public Schema deserializeSchema(InputStream inputStream) throws IOException {
        logger.debug("Deserializing schema from input stream");
        return objectMapper.readValue(inputStream, Schema.class);
    }

    @Override
    public Schema deserializeSchemaFromString(String content) throws IOException {
        logger.debug("Deserializing schema from string");
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Content cannot be null or empty");
        }
        return objectMapper.readValue(content, Schema.class);
    }

    @Override
    public String getFileExtension() {
        return "json";
    }

    @Override
    public String getContentType() {
        return "application/json";
    }

    /**
     * Get the underlying ObjectMapper for advanced customization.
     */
    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    /**
     * Check if pretty printing is enabled.
     */
    public boolean isPrettyPrint() {
        return prettyPrint;
    }
}
