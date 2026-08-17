package io.imply.lumi;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.*;
import java.sql.Date;
import java.time.Instant;
import java.util.*;

public class LumiResultSet implements ResultSet {
    private final Statement statement;
    private final List<String> columnNames;
    private final List<List<Object>> rows;
    private int cursor = -1;
    private boolean wasNull = false;
    private boolean closed = false;

    public LumiResultSet(Statement statement, List<String> columnNames, List<List<Object>> rows) {
        this.statement = statement;
        this.columnNames = columnNames != null ? columnNames : List.of();
        this.rows = rows != null ? rows : List.of();
    }

    @Override
    public boolean next() {
        if (cursor + 1 < rows.size()) {
            cursor++;
            return true;
        }
        cursor = rows.size();
        return false;
    }

    @Override
    public void close() {
        this.closed = true;
    }


    @Override
    public boolean wasNull() {
        return wasNull;
    }

    private Object getVal(int columnIndex) throws SQLException {
        if (cursor < 0 || cursor >= rows.size()) {
            throw new SQLException("Cursor out of range");
        }
        if (columnIndex < 1 || columnIndex > columnNames.size()) {
            throw new SQLException("Column index out of range: " + columnIndex);
        }
        List<Object> row = rows.get(cursor);
        if (columnIndex - 1 >= row.size()) {
            wasNull = true;
            return null;
        }
        Object val = row.get(columnIndex - 1);
        wasNull = (val == null);
        return val;
    }

    private int findColumnIndex(String columnLabel) throws SQLException {
        for (int i = 0; i < columnNames.size(); i++) {
            if (columnNames.get(i).equalsIgnoreCase(columnLabel)) {
                return i + 1;
            }
        }
        throw new SQLException("Column not found: " + columnLabel);
    }

    @Override
    public String getString(int columnIndex) throws SQLException {
        Object val = getVal(columnIndex);
        return val != null ? val.toString() : null;
    }

    @Override
    public boolean getBoolean(int columnIndex) throws SQLException {
        Object val = getVal(columnIndex);
        if (val == null) return false;
        if (val instanceof Boolean) return (Boolean) val;
        return "true".equalsIgnoreCase(val.toString()) || "1".equals(val.toString());
    }

    @Override
    public byte getByte(int columnIndex) throws SQLException {
        return (byte) getInt(columnIndex);
    }

    @Override
    public short getShort(int columnIndex) throws SQLException {
        return (short) getInt(columnIndex);
    }

    @Override
    public int getInt(int columnIndex) throws SQLException {
        Object val = getVal(columnIndex);
        if (val == null) return 0;
        if (val instanceof Number) return ((Number) val).intValue();
        try {
            return Integer.parseInt(val.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public long getLong(int columnIndex) throws SQLException {
        Object val = getVal(columnIndex);
        if (val == null) return 0L;
        if (val instanceof Number) return ((Number) val).longValue();
        try {
            return Long.parseLong(val.toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    @Override
    public float getFloat(int columnIndex) throws SQLException {
        return (float) getDouble(columnIndex);
    }

    @Override
    public double getDouble(int columnIndex) throws SQLException {
        Object val = getVal(columnIndex);
        if (val == null) return 0.0;
        if (val instanceof Number) return ((Number) val).doubleValue();
        try {
            return Double.parseDouble(val.toString());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    @Override
    public BigDecimal getBigDecimal(int columnIndex, int scale) throws SQLException {
        return getBigDecimal(columnIndex);
    }

    @Override
    public byte[] getBytes(int columnIndex) throws SQLException {
        String s = getString(columnIndex);
        return s != null ? s.getBytes() : null;
    }

    @Override
    public Date getDate(int columnIndex) throws SQLException {
        String s = getString(columnIndex);
        if (s == null) return null;
        try {
            if (s.contains("T")) s = s.substring(0, s.indexOf('T'));
            return Date.valueOf(s);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Time getTime(int columnIndex) throws SQLException {
        String s = getString(columnIndex);
        if (s == null) return null;
        try {
            if (s.contains("T")) s = s.substring(s.indexOf('T') + 1);
            if (s.contains("Z")) s = s.substring(0, s.indexOf('Z'));
            return Time.valueOf(s);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Timestamp getTimestamp(int columnIndex) throws SQLException {
        String s = getString(columnIndex);
        if (s == null) return null;
        try {
            if (s.contains("T")) {
                String iso = s;
                if (!iso.endsWith("Z") && !iso.contains("+") && !iso.substring(iso.indexOf('T')).contains("-")) {
                    iso = iso + "Z";
                }
                return Timestamp.from(Instant.parse(iso));
            }
            s = s.replace("T", " ").replace("Z", "");
            if (s.length() == 10) s += " 00:00:00";
            return Timestamp.valueOf(s);
        } catch (Exception e) {
            try {
                long epoch = Long.parseLong(s);
                return new Timestamp(epoch);
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    @Override
    public InputStream getAsciiStream(int columnIndex) { return null; }

    @Override
    public InputStream getUnicodeStream(int columnIndex) { return null; }

    @Override
    public InputStream getBinaryStream(int columnIndex) { return null; }

    @Override
    public String getString(String columnLabel) throws SQLException {
        return getString(findColumnIndex(columnLabel));
    }

    @Override
    public boolean getBoolean(String columnLabel) throws SQLException {
        return getBoolean(findColumnIndex(columnLabel));
    }

    @Override
    public byte getByte(String columnLabel) throws SQLException {
        return getByte(findColumnIndex(columnLabel));
    }

    @Override
    public short getShort(String columnLabel) throws SQLException {
        return getShort(findColumnIndex(columnLabel));
    }

    @Override
    public int getInt(String columnLabel) throws SQLException {
        return getInt(findColumnIndex(columnLabel));
    }

    @Override
    public long getLong(String columnLabel) throws SQLException {
        return getLong(findColumnIndex(columnLabel));
    }

    @Override
    public float getFloat(String columnLabel) throws SQLException {
        return getFloat(findColumnIndex(columnLabel));
    }

    @Override
    public double getDouble(String columnLabel) throws SQLException {
        return getDouble(findColumnIndex(columnLabel));
    }

    @Override
    public BigDecimal getBigDecimal(String columnLabel, int scale) throws SQLException {
        return getBigDecimal(findColumnIndex(columnLabel));
    }

    @Override
    public byte[] getBytes(String columnLabel) throws SQLException {
        return getBytes(findColumnIndex(columnLabel));
    }

    @Override
    public Date getDate(String columnLabel) throws SQLException {
        return getDate(findColumnIndex(columnLabel));
    }

    @Override
    public Time getTime(String columnLabel) throws SQLException {
        return getTime(findColumnIndex(columnLabel));
    }

    @Override
    public Timestamp getTimestamp(String columnLabel) throws SQLException {
        return getTimestamp(findColumnIndex(columnLabel));
    }

    @Override
    public InputStream getAsciiStream(String columnLabel) { return null; }

    @Override
    public InputStream getUnicodeStream(String columnLabel) { return null; }

    @Override
    public InputStream getBinaryStream(String columnLabel) { return null; }

    @Override
    public SQLWarning getWarnings() { return null; }

    @Override
    public void clearWarnings() {}

    @Override
    public String getCursorName() { return null; }

    @Override
    public ResultSetMetaData getMetaData() throws SQLException {
        return new LumiResultSetMetaData(columnNames, rows);
    }

    @Override
    public Object getObject(int columnIndex) throws SQLException {
        Object val = getVal(columnIndex);
        if (val == null) return null;
        int type = getMetaData().getColumnType(columnIndex);
        if (type == Types.TIMESTAMP) {
            Timestamp ts = getTimestamp(columnIndex);
            if (ts != null) return ts;
        }
        return val;
    }

    @Override
    public <T> T getObject(int columnIndex, Class<T> type) throws SQLException {
        Object val = getObject(columnIndex);
        if (val == null) return null;
        if (type.isInstance(val)) return type.cast(val);

        String s = val.toString();
        try {
            if (type == java.time.OffsetDateTime.class) {
                if (!s.contains("T")) s = s.replace(" ", "T");
                if (!s.endsWith("Z") && !s.contains("+") && !s.substring(s.indexOf('T')).contains("-")) s += "Z";
                return type.cast(java.time.OffsetDateTime.parse(s));
            }
            if (type == java.time.LocalDateTime.class) {
                if (s.endsWith("Z")) s = s.substring(0, s.length() - 1);
                if (!s.contains("T")) s = s.replace(" ", "T");
                return type.cast(java.time.LocalDateTime.parse(s));
            }
            if (type == java.time.Instant.class) {
                if (!s.contains("T")) s = s.replace(" ", "T");
                if (!s.endsWith("Z") && !s.contains("+") && !s.substring(s.indexOf('T')).contains("-")) s += "Z";
                return type.cast(java.time.Instant.parse(s));
            }
            if (type == java.time.ZonedDateTime.class) {
                if (!s.contains("T")) s = s.replace(" ", "T");
                if (!s.endsWith("Z") && !s.contains("+") && !s.substring(s.indexOf('T')).contains("-")) s += "Z";
                return type.cast(java.time.ZonedDateTime.parse(s));
            }
            if (type == java.time.LocalDate.class) {
                if (s.contains("T")) s = s.substring(0, s.indexOf('T'));
                if (s.contains(" ")) s = s.substring(0, s.indexOf(' '));
                return type.cast(java.time.LocalDate.parse(s));
            }
            if (type == java.time.LocalTime.class) {
                if (s.contains("T")) s = s.substring(s.indexOf('T') + 1);
                if (s.endsWith("Z")) s = s.substring(0, s.length() - 1);
                return type.cast(java.time.LocalTime.parse(s));
            }
            if (type == String.class) {
                return type.cast(s);
            }
            if (type == Long.class) {
                return type.cast(getLong(columnIndex));
            }
            if (type == Integer.class) {
                return type.cast(getInt(columnIndex));
            }
            if (type == Double.class) {
                return type.cast(getDouble(columnIndex));
            }
        } catch (Exception ignored) {}

        return null;
    }

    @Override
    public Object getObject(String columnLabel) throws SQLException {
        return getObject(findColumnIndex(columnLabel));
    }

    @Override
    public <T> T getObject(String columnLabel, Class<T> type) throws SQLException {
        return getObject(findColumnIndex(columnLabel), type);
    }

    @Override
    public int findColumn(String columnLabel) throws SQLException {
        return findColumnIndex(columnLabel);
    }

    @Override
    public Reader getCharacterStream(int columnIndex) { return null; }

    @Override
    public Reader getCharacterStream(String columnLabel) { return null; }

    @Override
    public BigDecimal getBigDecimal(int columnIndex) throws SQLException {
        Object val = getVal(columnIndex);
        if (val == null) return null;
        try {
            return new BigDecimal(val.toString());
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public BigDecimal getBigDecimal(String columnLabel) throws SQLException {
        return getBigDecimal(findColumnIndex(columnLabel));
    }

    @Override
    public boolean isBeforeFirst() { return cursor < 0; }

    @Override
    public boolean isAfterLast() { return cursor >= rows.size(); }

    @Override
    public boolean isFirst() { return cursor == 0 && !rows.isEmpty(); }

    @Override
    public boolean isLast() { return cursor == rows.size() - 1 && !rows.isEmpty(); }

    @Override
    public void beforeFirst() { cursor = -1; }

    @Override
    public void afterLast() { cursor = rows.size(); }

    @Override
    public boolean first() {
        if (!rows.isEmpty()) {
            cursor = 0;
            return true;
        }
        return false;
    }

    @Override
    public boolean last() {
        if (!rows.isEmpty()) {
            cursor = rows.size() - 1;
            return true;
        }
        return false;
    }

    @Override
    public int getRow() { return cursor + 1; }

    @Override
    public boolean absolute(int row) {
        if (row >= 1 && row <= rows.size()) {
            cursor = row - 1;
            return true;
        }
        return false;
    }

    @Override
    public boolean relative(int rows) {
        return absolute(cursor + 1 + rows);
    }

    @Override
    public boolean previous() {
        if (cursor > 0) {
            cursor--;
            return true;
        }
        return false;
    }

    @Override
    public void setFetchDirection(int direction) {}

    @Override
    public int getFetchDirection() { return ResultSet.FETCH_FORWARD; }

    @Override
    public void setFetchSize(int rows) {}

    @Override
    public int getFetchSize() { return 1000; }

    @Override
    public int getType() { return ResultSet.TYPE_FORWARD_ONLY; }

    @Override
    public int getConcurrency() { return ResultSet.CONCUR_READ_ONLY; }

    @Override
    public boolean rowUpdated() { return false; }

    @Override
    public boolean rowInserted() { return false; }

    @Override
    public boolean rowDeleted() { return false; }

    @Override
    public void updateNull(int columnIndex) {}

    @Override
    public void updateBoolean(int columnIndex, boolean x) {}

    @Override
    public void updateByte(int columnIndex, byte x) {}

    @Override
    public void updateShort(int columnIndex, short x) {}

    @Override
    public void updateInt(int columnIndex, int x) {}

    @Override
    public void updateLong(int columnIndex, long x) {}

    @Override
    public void updateFloat(int columnIndex, float x) {}

    @Override
    public void updateDouble(int columnIndex, double x) {}

    @Override
    public void updateBigDecimal(int columnIndex, BigDecimal x) {}

    @Override
    public void updateString(int columnIndex, String x) {}

    @Override
    public void updateBytes(int columnIndex, byte[] x) {}

    @Override
    public void updateDate(int columnIndex, Date x) {}

    @Override
    public void updateTime(int columnIndex, Time x) {}

    @Override
    public void updateTimestamp(int columnIndex, Timestamp x) {}

    @Override
    public void updateAsciiStream(int columnIndex, InputStream x, int length) {}

    @Override
    public void updateBinaryStream(int columnIndex, InputStream x, int length) {}

    @Override
    public void updateCharacterStream(int columnIndex, Reader x, int length) {}

    @Override
    public void updateObject(int columnIndex, Object x, int scaleOrLength) {}

    @Override
    public void updateObject(int columnIndex, Object x) {}

    @Override
    public void updateNull(String columnLabel) {}

    @Override
    public void updateBoolean(String columnLabel, boolean x) {}

    @Override
    public void updateByte(String columnLabel, byte x) {}

    @Override
    public void updateShort(String columnLabel, short x) {}

    @Override
    public void updateInt(String columnLabel, int x) {}

    @Override
    public void updateLong(String columnLabel, long x) {}

    @Override
    public void updateFloat(String columnLabel, float x) {}

    @Override
    public void updateDouble(String columnLabel, double x) {}

    @Override
    public void updateBigDecimal(String columnLabel, BigDecimal x) {}

    @Override
    public void updateString(String columnLabel, String x) {}

    @Override
    public void updateBytes(String columnLabel, byte[] x) {}

    @Override
    public void updateDate(String columnLabel, Date x) {}

    @Override
    public void updateTime(String columnLabel, Time x) {}

    @Override
    public void updateTimestamp(String columnLabel, Timestamp x) {}

    @Override
    public void updateAsciiStream(String columnLabel, InputStream x, int length) {}

    @Override
    public void updateBinaryStream(String columnLabel, InputStream x, int length) {}

    @Override
    public void updateCharacterStream(String columnLabel, Reader reader, int length) {}

    @Override
    public void updateObject(String columnLabel, Object x, int scaleOrLength) {}

    @Override
    public void updateObject(String columnLabel, Object x) {}

    @Override
    public void insertRow() {}

    @Override
    public void updateRow() {}

    @Override
    public void deleteRow() {}

    @Override
    public void refreshRow() {}

    @Override
    public void cancelRowUpdates() {}

    @Override
    public void moveToInsertRow() {}

    @Override
    public void moveToCurrentRow() {}

    @Override
    public Statement getStatement() { return statement; }

    @Override
    public Object getObject(int columnIndex, Map<String, Class<?>> map) throws SQLException {
        return getObject(columnIndex);
    }

    @Override
    public Ref getRef(int columnIndex) { return null; }

    @Override
    public Blob getBlob(int columnIndex) { return null; }

    @Override
    public Clob getClob(int columnIndex) { return null; }

    @Override
    public Array getArray(int columnIndex) { return null; }

    @Override
    public Object getObject(String columnLabel, Map<String, Class<?>> map) throws SQLException {
        return getObject(columnLabel);
    }

    @Override
    public Ref getRef(String columnLabel) { return null; }

    @Override
    public Blob getBlob(String columnLabel) { return null; }

    @Override
    public Clob getClob(String columnLabel) { return null; }

    @Override
    public Array getArray(String columnLabel) { return null; }

    @Override
    public Date getDate(int columnIndex, Calendar cal) throws SQLException {
        return getDate(columnIndex);
    }

    @Override
    public Date getDate(String columnLabel, Calendar cal) throws SQLException {
        return getDate(columnLabel);
    }

    @Override
    public Time getTime(int columnIndex, Calendar cal) throws SQLException {
        return getTime(columnIndex);
    }

    @Override
    public Time getTime(String columnLabel, Calendar cal) throws SQLException {
        return getTime(columnLabel);
    }

    @Override
    public Timestamp getTimestamp(int columnIndex, Calendar cal) throws SQLException {
        return getTimestamp(columnIndex);
    }

    @Override
    public Timestamp getTimestamp(String columnLabel, Calendar cal) throws SQLException {
        return getTimestamp(columnLabel);
    }

    @Override
    public URL getURL(int columnIndex) { return null; }

    @Override
    public URL getURL(String columnLabel) { return null; }

    @Override
    public void updateRef(int columnIndex, Ref x) {}

    @Override
    public void updateRef(String columnLabel, Ref x) {}

    @Override
    public void updateBlob(int columnIndex, Blob x) {}

    @Override
    public void updateBlob(String columnLabel, Blob x) {}

    @Override
    public void updateClob(int columnIndex, Clob x) {}

    @Override
    public void updateClob(String columnLabel, Clob x) {}

    @Override
    public void updateArray(int columnIndex, Array x) {}

    @Override
    public void updateArray(String columnLabel, Array x) {}

    @Override
    public RowId getRowId(int columnIndex) { return null; }

    @Override
    public RowId getRowId(String columnLabel) { return null; }

    @Override
    public void updateRowId(int columnIndex, RowId x) {}

    @Override
    public void updateRowId(String columnLabel, RowId x) {}

    @Override
    public int getHoldability() { return ResultSet.HOLD_CURSORS_OVER_COMMIT; }

    @Override
    public boolean isClosed() { return closed; }

    @Override
    public void updateNString(int columnIndex, String nString) {}

    @Override
    public void updateNString(String columnLabel, String nString) {}

    @Override
    public void updateNClob(int columnIndex, NClob nClob) {}

    @Override
    public void updateNClob(String columnLabel, NClob nClob) {}

    @Override
    public NClob getNClob(int columnIndex) { return null; }

    @Override
    public NClob getNClob(String columnLabel) { return null; }

    @Override
    public SQLXML getSQLXML(int columnIndex) { return null; }

    @Override
    public SQLXML getSQLXML(String columnLabel) { return null; }

    @Override
    public void updateSQLXML(int columnIndex, SQLXML xmlObject) {}

    @Override
    public void updateSQLXML(String columnLabel, SQLXML xmlObject) {}

    @Override
    public String getNString(int columnIndex) throws SQLException {
        return getString(columnIndex);
    }

    @Override
    public String getNString(String columnLabel) throws SQLException {
        return getString(columnLabel);
    }

    @Override
    public Reader getNCharacterStream(int columnIndex) { return null; }

    @Override
    public Reader getNCharacterStream(String columnLabel) { return null; }

    @Override
    public void updateNCharacterStream(int columnIndex, Reader x, long length) {}

    @Override
    public void updateNCharacterStream(String columnLabel, Reader reader, long length) {}

    @Override
    public void updateAsciiStream(int columnIndex, InputStream x, long length) {}

    @Override
    public void updateBinaryStream(int columnIndex, InputStream x, long length) {}

    @Override
    public void updateCharacterStream(int columnIndex, Reader x, long length) {}

    @Override
    public void updateAsciiStream(String columnLabel, InputStream x, long length) {}

    @Override
    public void updateBinaryStream(String columnLabel, InputStream x, long length) {}

    @Override
    public void updateCharacterStream(String columnLabel, Reader reader, long length) {}

    @Override
    public void updateBlob(int columnIndex, InputStream inputStream, long length) {}

    @Override
    public void updateBlob(String columnLabel, InputStream inputStream, long length) {}

    @Override
    public void updateClob(int columnIndex, Reader reader, long length) {}

    @Override
    public void updateClob(String columnLabel, Reader reader, long length) {}

    @Override
    public void updateNClob(int columnIndex, Reader reader, long length) {}

    @Override
    public void updateNClob(String columnLabel, Reader reader, long length) {}

    @Override
    public void updateNCharacterStream(int columnIndex, Reader x) {}

    @Override
    public void updateNCharacterStream(String columnLabel, Reader reader) {}

    @Override
    public void updateAsciiStream(int columnIndex, InputStream x) {}

    @Override
    public void updateBinaryStream(int columnIndex, InputStream x) {}

    @Override
    public void updateCharacterStream(int columnIndex, Reader x) {}

    @Override
    public void updateAsciiStream(String columnLabel, InputStream x) {}

    @Override
    public void updateBinaryStream(String columnLabel, InputStream x) {}

    @Override
    public void updateCharacterStream(String columnLabel, Reader reader) {}

    @Override
    public void updateBlob(int columnIndex, InputStream inputStream) {}

    @Override
    public void updateBlob(String columnLabel, InputStream inputStream) {}

    @Override
    public void updateClob(int columnIndex, Reader reader) {}

    @Override
    public void updateClob(String columnLabel, Reader reader) {}

    @Override
    public void updateNClob(int columnIndex, Reader reader) {}

    @Override
    public void updateNClob(String columnLabel, Reader reader) {}

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) return iface.cast(this);
        throw new SQLException("Cannot unwrap to " + iface.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) { return iface.isInstance(this); }
}
