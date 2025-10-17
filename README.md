# Schema Manager

A comprehensive Java utility for database schema inspection, comparison, and migration script generation.

## Features

- **Schema Inspection**: Extract complete database schemas using JDBC metadata
- **Multiple Database Support**: MySQL, PostgreSQL, and generic SQL databases
- **Schema Comparison**: Detect differences between schemas
- **Migration Scripts**: Generate DDL scripts for schema changes
- **Multiple Report Formats**: Text, HTML, Markdown, JSON
- **Connection Pooling**: Efficient connection management with HikariCP

## Project Structure

```
schema-manager/
├── src/main/java/com/schemamanager/
│   ├── core/
│   │   ├── model/              # Domain models (Database, Schema, Table, Column, etc.)
│   │   ├── inspector/          # Schema inspection (JdbcSchemaInspector)
│   │   ├── comparator/         # Schema comparison logic
│   │   └── serializer/         # JSON/XML serialization
│   ├── database/
│   │   ├── connection/         # Connection management (HikariCP)
│   │   └── dialect/            # Database-specific SQL dialects
│   ├── generator/
│   │   ├── report/             # Report generators
│   │   └── migration/          # Migration script generation
│   ├── cli/                    # Command-line interface
│   └── util/                   # Utilities
└── pom.xml                     # Maven configuration
```

## Components Implemented

### ✅ Phase 1: Foundation
- [x] Maven project structure with dependencies
- [x] Core model classes (Database, Schema, Table, Column, PrimaryKey, ForeignKey, Index, Constraint)
- [x] ColumnType enum with JDBC mappings

### ✅ Phase 2: Connection Layer
- [x] ConnectionConfig for database configuration
- [x] ConnectionFactory with HikariCP
- [x] DatabaseConnectionManager for managing multiple connections

### ✅ Phase 3: Database Dialects
- [x] DatabaseDialect interface
- [x] AbstractDatabaseDialect base class
- [x] MySQLDialect implementation
- [x] PostgreSQLDialect implementation
- [x] DialectFactory for dialect detection

### ✅ Phase 4: Schema Inspection
- [x] SchemaInspector interface
- [x] JdbcSchemaInspector with full metadata extraction
  - Tables and columns extraction
  - Primary keys and foreign keys
  - Indexes and constraints
  - Auto-increment detection
  - System schema filtering

### ✅ Phase 5: Schema Comparison
- [x] ChangeType enum with severity levels
- [x] ColumnDifference for tracking column changes
- [x] TableDifference for tracking table-level changes
- [x] SchemaDifference for complete comparison results
- [x] SchemaComparator with comprehensive diff algorithm
  - Table additions/removals/modifications
  - Column changes (type, nullability, default, auto-increment)
  - Primary key changes
  - Foreign key changes
  - Index changes
  - Constraint changes
  - Configurable comparison options (case-insensitive, etc.)
- [x] ComparisonFormatter utility for text output
- [x] Comprehensive unit tests

### ✅ Phase 6: Schema Serialization
- [x] SchemaSerializer interface for pluggable serializers
- [x] JsonSchemaSerializer using Jackson
  - Pretty print and compact modes
  - File, stream, and string serialization
  - LocalDateTime support (Java 8 date/time)
  - UTF-8 encoding
- [x] Comprehensive unit tests with 13+ test cases
- [x] Support for Database and Schema objects

### ✅ Phase 7: Report Generators
- [x] ReportGenerator interface for pluggable formats
- [x] AbstractReportGenerator base class with file-saving logic
- [x] TextReportGenerator with formatted plain text output
  - 80-character line width
  - Centered headers and separator lines
  - Hierarchical schema/table/column display
- [x] MarkdownReportGenerator with GitHub-flavored Markdown
  - Heading levels for hierarchy
  - Tables for structured data
  - Code blocks for identifiers
- [x] HtmlReportGenerator with professional styling
  - Responsive design with embedded CSS
  - Clean, modern UI
  - Print-friendly styling
  - Semantic HTML5 structure

### ✅ Phase 8: Migration Script Generator
- [x] MigrationScript model class with builder pattern
- [x] MigrationScriptGenerator with configurable options
  - Forward migration DDL statements
  - Rollback migration DDL statements
  - Transaction wrapping support
  - Comment generation with metadata
  - Prevent data loss mode
- [x] Comprehensive DDL generation
  - CREATE/DROP tables
  - ADD/DROP/MODIFY columns
  - ADD/DROP primary keys
  - ADD/DROP foreign keys
  - CREATE/DROP indexes
  - Safe migration ordering (FKs, tables, columns, indexes)
- [x] MigrationOptions for customization
  - useTransactions flag
  - includeComments flag
  - preventDataLoss flag

### 🚧 In Progress
- [ ] CLI interface

## Usage Examples

### Schema Inspection

```java
// Connect to database
ConnectionConfig config = ConnectionConfig.builder()
    .url("jdbc:mysql://localhost:3306/mydb")
    .username("user")
    .password("pass")
    .build();

ConnectionFactory factory = new ConnectionFactory(config);

// Inspect schema
SchemaInspector inspector = new JdbcSchemaInspector();
try (Connection conn = factory.getConnection()) {
    Database database = inspector.inspectDatabase(conn);
    System.out.println("Found " + database.getTotalTableCount() + " tables");
}
```

### Schema Comparison

```java
// Connect to two databases
ConnectionFactory sourceFactory = new ConnectionFactory(sourceConfig);
ConnectionFactory targetFactory = new ConnectionFactory(targetConfig);

// Inspect both schemas
SchemaInspector inspector = new JdbcSchemaInspector();
Schema sourceSchema = inspector.inspectSchema(sourceFactory.getConnection(), null, "myschema");
Schema targetSchema = inspector.inspectSchema(targetFactory.getConnection(), null, "myschema");

// Compare schemas
SchemaComparator comparator = new SchemaComparator();
SchemaDifference difference = comparator.compare(sourceSchema, targetSchema);

// Print results
if (difference.isIdentical()) {
    System.out.println("Schemas are identical");
} else {
    System.out.println("Found " + difference.getTotalChangeCount() + " changes");
    System.out.println(ComparisonFormatter.formatDetailed(difference));
}
```

### Schema Serialization

```java
// Create serializer
JsonSchemaSerializer serializer = new JsonSchemaSerializer(true); // pretty print

// Save schema snapshot to file
Schema schema = inspector.inspectSchema(connection, null, "myschema");
File schemaFile = new File("schema-v1.0.json");
serializer.serializeSchema(schema, schemaFile);

// Load schema from file (no database needed!)
Schema loadedSchema = serializer.deserializeSchema(schemaFile);

// Save complete database snapshot
Database database = inspector.inspectDatabase(connection);
serializer.serialize(database, new File("database-snapshot.json"));

// Compare saved snapshots
Schema oldSchema = serializer.deserializeSchema(new File("schema-v1.0.json"));
Schema newSchema = serializer.deserializeSchema(new File("schema-v2.0.json"));
SchemaDifference diff = comparator.compare(oldSchema, newSchema);
```

### Report Generation

```java
// Generate reports in multiple formats
Database database = inspector.inspectDatabase(connection);
Schema schema = inspector.inspectSchema(connection, null, "myschema");
SchemaDifference difference = comparator.compare(sourceSchema, targetSchema);

// Plain text report
TextReportGenerator textGenerator = new TextReportGenerator();
textGenerator.saveDatabaseReport(database, new File("database-report.txt"));
textGenerator.saveSchemaReport(schema, new File("schema-report.txt"));
textGenerator.saveComparisonReport(difference, new File("comparison-report.txt"));

// Markdown report (GitHub-flavored)
MarkdownReportGenerator mdGenerator = new MarkdownReportGenerator();
mdGenerator.saveDatabaseReport(database, new File("database-report.md"));
mdGenerator.saveComparisonReport(difference, new File("comparison-report.md"));

// HTML report with professional styling
HtmlReportGenerator htmlGenerator = new HtmlReportGenerator();
htmlGenerator.saveDatabaseReport(database, new File("database-report.html"));
htmlGenerator.saveSchemaReport(schema, new File("schema-report.html"));
htmlGenerator.saveComparisonReport(difference, new File("comparison-report.html"));

// Or generate report as string for custom processing
String reportContent = textGenerator.generateDatabaseReport(database);
System.out.println(reportContent);
```

### Generate Migration Scripts

```java
// Compare schemas and generate migration
SchemaDifference difference = comparator.compare(sourceSchema, targetSchema);

// Create generator with dialect
DatabaseDialect dialect = DialectFactory.detectDialect(connection);
MigrationScriptGenerator generator = new MigrationScriptGenerator(dialect);

// Generate migration with default options
MigrationScript migration = generator.generate(difference);

// Print forward migration script
System.out.println("Forward migration:");
System.out.println(migration.getForwardScript());

// Print rollback script
System.out.println("\nRollback script:");
System.out.println(migration.getRollbackScript());

// Save to file
generator.saveToFile(migration, new File("migrations/V001__migration.sql"));

// Or save both scripts separately
generator.saveBothScripts(
    migration,
    new File("migrations/forward/V001__migration.sql"),
    new File("migrations/rollback/R001__rollback.sql")
);

// Generate migration with custom options
MigrationScriptGenerator.MigrationOptions options =
    MigrationScriptGenerator.MigrationOptions.builder()
        .useTransactions(true)
        .includeComments(true)
        .preventDataLoss(true)  // Skip DROP TABLE and DROP COLUMN
        .build();

MigrationScriptGenerator customGenerator = new MigrationScriptGenerator(dialect, options);
MigrationScript safeMigration = customGenerator.generate(difference);

// Inspect migration details
System.out.println("Migration name: " + safeMigration.getName());
System.out.println("Change count: " + safeMigration.getChangeCount());
System.out.println("Statement count: " + safeMigration.getForwardStatements().size());
```

## Building

```bash
mvn clean package
```

## Requirements

- Java 17 or higher
- Maven 3.6+
- JDBC drivers for target databases (included for MySQL, PostgreSQL, H2)

## Dependencies

- **HikariCP**: Connection pooling
- **Jackson**: JSON serialization
- **Picocli**: CLI framework
- **Freemarker**: Template engine
- **SLF4J/Logback**: Logging
- **JUnit 5**: Testing
- **Testcontainers**: Integration testing

## License

Copyright © 2025 Schema Manager Project

## Next Steps

1. Implement JSON/XML serialization
2. Build schema comparator
3. Create report generators
4. Implement migration script generator
5. Build CLI interface
6. Add comprehensive tests
7. Write user documentation
