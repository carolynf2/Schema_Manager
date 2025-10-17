package com.schemamanager.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Objects;

/**
 * Represents a database column with its metadata.
 */
public class Column {
    private String name;
    private ColumnType type;
    private String typeName; // Database-specific type name
    private Integer size;
    private Integer decimalDigits;
    private boolean nullable;
    private String defaultValue;
    private String remarks;
    private boolean autoIncrement;
    private Integer ordinalPosition;

    public Column() {
    }

    public Column(String name, ColumnType type) {
        this.name = name;
        this.type = type;
    }

    // Builder pattern for easy construction
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Column column = new Column();

        public Builder name(String name) {
            column.name = name;
            return this;
        }

        public Builder type(ColumnType type) {
            column.type = type;
            return this;
        }

        public Builder typeName(String typeName) {
            column.typeName = typeName;
            return this;
        }

        public Builder size(Integer size) {
            column.size = size;
            return this;
        }

        public Builder decimalDigits(Integer decimalDigits) {
            column.decimalDigits = decimalDigits;
            return this;
        }

        public Builder nullable(boolean nullable) {
            column.nullable = nullable;
            return this;
        }

        public Builder defaultValue(String defaultValue) {
            column.defaultValue = defaultValue;
            return this;
        }

        public Builder remarks(String remarks) {
            column.remarks = remarks;
            return this;
        }

        public Builder autoIncrement(boolean autoIncrement) {
            column.autoIncrement = autoIncrement;
            return this;
        }

        public Builder ordinalPosition(Integer ordinalPosition) {
            column.ordinalPosition = ordinalPosition;
            return this;
        }

        public Column build() {
            return column;
        }
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ColumnType getType() {
        return type;
    }

    public void setType(ColumnType type) {
        this.type = type;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public Integer getDecimalDigits() {
        return decimalDigits;
    }

    public void setDecimalDigits(Integer decimalDigits) {
        this.decimalDigits = decimalDigits;
    }

    public boolean isNullable() {
        return nullable;
    }

    public void setNullable(boolean nullable) {
        this.nullable = nullable;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public boolean isAutoIncrement() {
        return autoIncrement;
    }

    public void setAutoIncrement(boolean autoIncrement) {
        this.autoIncrement = autoIncrement;
    }

    public Integer getOrdinalPosition() {
        return ordinalPosition;
    }

    public void setOrdinalPosition(Integer ordinalPosition) {
        this.ordinalPosition = ordinalPosition;
    }

    /**
     * Get full type definition including size and decimals.
     */
    @JsonIgnore
    public String getFullTypeName() {
        StringBuilder sb = new StringBuilder(typeName != null ? typeName : type.getTypeName());

        if (size != null && size > 0) {
            sb.append("(").append(size);
            if (decimalDigits != null && decimalDigits > 0) {
                sb.append(",").append(decimalDigits);
            }
            sb.append(")");
        }

        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Column column = (Column) o;
        return nullable == column.nullable &&
                autoIncrement == column.autoIncrement &&
                Objects.equals(name, column.name) &&
                type == column.type &&
                Objects.equals(typeName, column.typeName) &&
                Objects.equals(size, column.size) &&
                Objects.equals(decimalDigits, column.decimalDigits) &&
                Objects.equals(defaultValue, column.defaultValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, type, typeName, size, decimalDigits, nullable, defaultValue, autoIncrement);
    }

    @Override
    public String toString() {
        return "Column{" +
                "name='" + name + '\'' +
                ", type=" + getFullTypeName() +
                ", nullable=" + nullable +
                (autoIncrement ? ", AUTO_INCREMENT" : "") +
                (defaultValue != null ? ", default='" + defaultValue + '\'' : "") +
                '}';
    }
}
