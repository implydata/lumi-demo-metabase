package io.imply.lumi;

import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LumiResultSetMetaData implements ResultSetMetaData {
    private final List<String> columnNames;
    private final List<Integer> columnTypes;
    private final List<String> columnTypeNames;
    private final List<String> columnClassNames;

    public LumiResultSetMetaData(List<String> columnNames) {
        this(columnNames, List.of());
    }

    public LumiResultSetMetaData(List<String> columnNames, List<List<Object>> sampleRows) {
        this.columnNames = columnNames != null ? columnNames : List.of();
        this.columnTypes = new ArrayList<>();
        this.columnTypeNames = new ArrayList<>();
        this.columnClassNames = new ArrayList<>();

        for (int c = 0; c < this.columnNames.size(); c++) {
            int detectedType = Types.VARCHAR;
            String typeName = "VARCHAR";
            String className = String.class.getName();

            // Infer from sample rows
            if (sampleRows != null && !sampleRows.isEmpty()) {
                for (List<Object> row : sampleRows) {
                    if (c < row.size() && row.get(c) != null) {
                        Object val = row.get(c);
                        if (val instanceof Long || val instanceof Integer) {
                            detectedType = Types.BIGINT;
                            typeName = "BIGINT";
                            className = Long.class.getName();
                            break;
                        } else if (val instanceof Double || val instanceof Float) {
                            detectedType = Types.DOUBLE;
                            typeName = "DOUBLE";
                            className = Double.class.getName();
                            break;
                        } else if (val instanceof Boolean) {
                            detectedType = Types.BOOLEAN;
                            typeName = "BOOLEAN";
                            className = Boolean.class.getName();
                            break;
                        } else if (val instanceof String) {
                            String s = (String) val;
                            if (s.length() >= 19 && s.contains("T") && (s.endsWith("Z") || s.contains("+") || s.contains("-"))) {
                                detectedType = Types.TIMESTAMP;
                                typeName = "TIMESTAMP";
                                className = java.sql.Timestamp.class.getName();
                                break;
                            }
                        }
                    }
                }
            }

            this.columnTypes.add(detectedType);
            this.columnTypeNames.add(typeName);
            this.columnClassNames.add(className);
        }
    }

    @Override
    public int getColumnCount() {
        return columnNames.size();
    }

    @Override
    public boolean isAutoIncrement(int column) { return false; }

    @Override
    public boolean isCaseSensitive(int column) { return true; }

    @Override
    public boolean isSearchable(int column) { return true; }

    @Override
    public boolean isCurrency(int column) { return false; }

    @Override
    public int isNullable(int column) { return columnNullable; }

    @Override
    public boolean isSigned(int column) {
        int t = getColumnType(column);
        return t == Types.BIGINT || t == Types.INTEGER || t == Types.DOUBLE || t == Types.FLOAT;
    }

    @Override
    public int getColumnDisplaySize(int column) { return 50; }

    @Override
    public String getColumnLabel(int column) throws SQLException {
        return getColumnName(column);
    }

    @Override
    public String getColumnName(int column) throws SQLException {
        if (column < 1 || column > columnNames.size()) {
            throw new SQLException("Invalid column index: " + column);
        }
        return columnNames.get(column - 1);
    }

    @Override
    public String getSchemaName(int column) { return "druid"; }

    @Override
    public int getPrecision(int column) { return 0; }

    @Override
    public int getScale(int column) { return 0; }

    @Override
    public String getTableName(int column) { return ""; }

    @Override
    public String getCatalogName(int column) { return "druid"; }

    @Override
    public int getColumnType(int column) {
        if (column >= 1 && column <= columnTypes.size()) {
            return columnTypes.get(column - 1);
        }
        return Types.VARCHAR;
    }

    @Override
    public String getColumnTypeName(int column) {
        if (column >= 1 && column <= columnTypeNames.size()) {
            return columnTypeNames.get(column - 1);
        }
        return "VARCHAR";
    }

    @Override
    public boolean isReadOnly(int column) { return true; }

    @Override
    public boolean isWritable(int column) { return false; }

    @Override
    public boolean isDefinitelyWritable(int column) { return false; }

    @Override
    public String getColumnClassName(int column) {
        if (column >= 1 && column <= columnClassNames.size()) {
            return columnClassNames.get(column - 1);
        }
        return String.class.getName();
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) return iface.cast(this);
        throw new SQLException("Cannot unwrap to " + iface.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) { return iface.isInstance(this); }
}
