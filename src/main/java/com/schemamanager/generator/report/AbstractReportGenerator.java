package com.schemamanager.generator.report;

import com.schemamanager.core.comparator.SchemaDifference;
import com.schemamanager.core.model.Database;
import com.schemamanager.core.model.Schema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * Abstract base class for report generators with common file-saving logic.
 */
public abstract class AbstractReportGenerator implements ReportGenerator {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void saveDatabaseReport(Database database, File file) throws IOException {
        logger.info("Saving database report to: {}", file.getAbsolutePath());
        String report = generateDatabaseReport(database);
        saveToFile(report, file);
    }

    @Override
    public void saveSchemaReport(Schema schema, File file) throws IOException {
        logger.info("Saving schema report to: {}", file.getAbsolutePath());
        String report = generateSchemaReport(schema);
        saveToFile(report, file);
    }

    @Override
    public void saveComparisonReport(SchemaDifference difference, File file) throws IOException {
        logger.info("Saving comparison report to: {}", file.getAbsolutePath());
        String report = generateComparisonReport(difference);
        saveToFile(report, file);
    }

    /**
     * Save content to a file with UTF-8 encoding.
     */
    protected void saveToFile(String content, File file) throws IOException {
        // Ensure parent directory exists
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            writer.write(content);
            logger.debug("Successfully saved {} bytes to {}", content.length(), file.getName());
        }
    }

    /**
     * Create a section separator line.
     */
    protected String createSeparator(char character, int length) {
        return String.valueOf(character).repeat(length);
    }

    /**
     * Format a header with optional separator.
     */
    protected String formatHeader(String title, int level) {
        return title;
    }
}
