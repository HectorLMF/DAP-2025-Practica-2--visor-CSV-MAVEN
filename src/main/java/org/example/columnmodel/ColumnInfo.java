package org.example.columnmodel;

public class ColumnInfo {
    private final String name;
    private final ColumnType type;

    public ColumnInfo(String name, ColumnType type) {
        this.name = name;
        this.type = type;
    }
    public String getName() { return name; }
    public ColumnType getType() { return type; }
}
