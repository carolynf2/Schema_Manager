package com.schemamanager.cli;

import com.schemamanager.cli.command.*;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/**
 * Main CLI entry point for Schema Manager.
 */
@Command(
    name = "schema-manager",
    description = "Database schema inspection, comparison, and migration tool",
    version = "Schema Manager 1.0.0",
    mixinStandardHelpOptions = true,
    subcommands = {
        InspectCommand.class,
        SnapshotCommand.class,
        CompareCommand.class,
        DiffCommand.class,
        MigrateCommand.class,
        ReportCommand.class
    }
)
public class SchemaManagerCLI implements Runnable {

    @Option(names = {"-v", "--verbose"}, description = "Enable verbose output")
    private boolean verbose;

    @Option(names = {"--version"}, versionHelp = true, description = "Display version information")
    private boolean versionRequested;

    @Option(names = {"-h", "--help"}, usageHelp = true, description = "Display this help message")
    private boolean helpRequested;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new SchemaManagerCLI())
                .setUsageHelpWidth(120)
                .execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        // When run without subcommands, show usage
        CommandLine.usage(this, System.out);
    }

    public boolean isVerbose() {
        return verbose;
    }
}
