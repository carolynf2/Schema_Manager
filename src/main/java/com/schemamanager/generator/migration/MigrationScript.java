package com.schemamanager.generator.migration;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a database migration script with forward and rollback statements.
 */
public class MigrationScript {
    private final String name;
    private final String description;
    private final LocalDateTime generatedAt;
    private final List<String> forwardStatements;
    private final List<String> rollbackStatements;
    private final int changeCount;

    private MigrationScript(Builder builder) {
        this.name = builder.name;
        this.description = builder.description;
        this.generatedAt = builder.generatedAt;
        this.forwardStatements = Collections.unmodifiableList(new ArrayList<>(builder.forwardStatements));
        this.rollbackStatements = Collections.unmodifiableList(new ArrayList<>(builder.rollbackStatements));
        this.changeCount = builder.changeCount;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public List<String> getForwardStatements() {
        return forwardStatements;
    }

    public List<String> getRollbackStatements() {
        return rollbackStatements;
    }

    public int getChangeCount() {
        return changeCount;
    }

    public boolean isEmpty() {
        return forwardStatements.isEmpty();
    }

    /**
     * Get the forward migration script as a single string.
     */
    public String getForwardScript() {
        return String.join("\n", forwardStatements);
    }

    /**
     * Get the rollback migration script as a single string.
     */
    public String getRollbackScript() {
        return String.join("\n", rollbackStatements);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private String description;
        private LocalDateTime generatedAt = LocalDateTime.now();
        private List<String> forwardStatements = new ArrayList<>();
        private List<String> rollbackStatements = new ArrayList<>();
        private int changeCount = 0;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder generatedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
            return this;
        }

        public Builder addForwardStatement(String statement) {
            this.forwardStatements.add(statement);
            return this;
        }

        public Builder addRollbackStatement(String statement) {
            this.rollbackStatements.add(statement);
            return this;
        }

        public Builder forwardStatements(List<String> statements) {
            this.forwardStatements = new ArrayList<>(statements);
            return this;
        }

        public Builder rollbackStatements(List<String> statements) {
            this.rollbackStatements = new ArrayList<>(statements);
            return this;
        }

        public Builder changeCount(int count) {
            this.changeCount = count;
            return this;
        }

        public MigrationScript build() {
            return new MigrationScript(this);
        }
    }

    @Override
    public String toString() {
        return String.format("MigrationScript{name='%s', changes=%d, statements=%d}",
                name, changeCount, forwardStatements.size());
    }
}
