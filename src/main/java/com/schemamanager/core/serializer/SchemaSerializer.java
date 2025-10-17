package com.schemamanager.core.serializer;

import com.schemamanager.core.model.Database;
import com.schemamanager.core.model.Schema;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Interface for serializing and deserializing database schemas.
 */
public interface SchemaSerializer {

    /**
     * Serialize a Database to a file.
     */
    void serialize(Database database, File file) throws IOException;

    /**
     * Serialize a Database to an output stream.
     */
    void serialize(Database database, OutputStream outputStream) throws IOException;

    /**
     * Serialize a Database to a string.
     */
    String serializeToString(Database database) throws IOException;

    /**
     * Deserialize a Database from a file.
     */
    Database deserialize(File file) throws IOException;

    /**
     * Deserialize a Database from an input stream.
     */
    Database deserialize(InputStream inputStream) throws IOException;

    /**
     * Deserialize a Database from a string.
     */
    Database deserializeFromString(String content) throws IOException;

    /**
     * Serialize a Schema to a file.
     */
    void serializeSchema(Schema schema, File file) throws IOException;

    /**
     * Serialize a Schema to an output stream.
     */
    void serializeSchema(Schema schema, OutputStream outputStream) throws IOException;

    /**
     * Serialize a Schema to a string.
     */
    String serializeSchemaToString(Schema schema) throws IOException;

    /**
     * Deserialize a Schema from a file.
     */
    Schema deserializeSchema(File file) throws IOException;

    /**
     * Deserialize a Schema from an input stream.
     */
    Schema deserializeSchema(InputStream inputStream) throws IOException;

    /**
     * Deserialize a Schema from a string.
     */
    Schema deserializeSchemaFromString(String content) throws IOException;

    /**
     * Get the file extension for this serializer (e.g., "json", "xml").
     */
    String getFileExtension();

    /**
     * Get the content type/MIME type for this serializer.
     */
    String getContentType();
}
