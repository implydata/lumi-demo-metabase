package io.imply.lumi;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.*;
import java.sql.Date;
import java.util.*;

public class LumiPreparedStatement extends LumiStatement implements PreparedStatement {
    private final String rawSql;
    private final Map<Integer, Object> parameters = new HashMap<>();

    public LumiPreparedStatement(LumiConnection connection, String sql) {
        super(connection);
        this.rawSql = sql;
    }

    private String buildSql() {
        if (parameters.isEmpty()) {
            return rawSql;
        }
        StringBuilder sb = new StringBuilder();
        int paramIdx = 1;
        boolean inString = false;
        for (int i = 0; i < rawSql.length(); i++) {
            char c = rawSql.charAt(i);
            if (c == '\'' && (i == 0 || rawSql.charAt(i - 1) != '\\')) {
                inString = !inString;
                sb.append(c);
            } else if (c == '?' && !inString) {
                Object val = parameters.get(paramIdx++);
                if (val == null) {
                    sb.append("NULL");
                } else if (val instanceof Number || val instanceof Boolean) {
                    sb.append(val);
                } else {
                    sb.append("'").append(val.toString().replace("'", "''")).append("'");
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    @Override
    public ResultSet executeQuery() throws SQLException {
        return executeQuery(buildSql());
    }

    @Override
    public int executeUpdate() throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public void setNull(int parameterIndex, int sqlType) {
        parameters.put(parameterIndex, null);
    }

    @Override
    public void setBoolean(int parameterIndex, boolean x) {
        parameters.put(parameterIndex, x);
    }

    @Override
    public void setByte(int parameterIndex, byte x) {
        parameters.put(parameterIndex, (int) x);
    }

    @Override
    public void setShort(int parameterIndex, short x) {
        parameters.put(parameterIndex, (int) x);
    }

    @Override
    public void setInt(int parameterIndex, int x) {
        parameters.put(parameterIndex, x);
    }

    @Override
    public void setLong(int parameterIndex, long x) {
        parameters.put(parameterIndex, x);
    }

    @Override
    public void setFloat(int parameterIndex, float x) {
        parameters.put(parameterIndex, x);
    }

    @Override
    public void setDouble(int parameterIndex, double x) {
        parameters.put(parameterIndex, x);
    }

    @Override
    public void setBigDecimal(int parameterIndex, BigDecimal x) {
        parameters.put(parameterIndex, x);
    }

    @Override
    public void setString(int parameterIndex, String x) {
        parameters.put(parameterIndex, x);
    }

    @Override
    public void setBytes(int parameterIndex, byte[] x) {
        parameters.put(parameterIndex, Base64.getEncoder().encodeToString(x));
    }

    @Override
    public void setDate(int parameterIndex, Date x) {
        parameters.put(parameterIndex, x != null ? x.toString() : null);
    }

    @Override
    public void setTime(int parameterIndex, Time x) {
        parameters.put(parameterIndex, x != null ? x.toString() : null);
    }

    @Override
    public void setTimestamp(int parameterIndex, Timestamp x) {
        parameters.put(parameterIndex, x != null ? x.toString() : null);
    }

    @Override
    public void setAsciiStream(int parameterIndex, InputStream x, int length) {}

    @Override
    public void setUnicodeStream(int parameterIndex, InputStream x, int length) {}

    @Override
    public void setBinaryStream(int parameterIndex, InputStream x, int length) {}

    @Override
    public void clearParameters() {
        parameters.clear();
    }

    @Override
    public void setObject(int parameterIndex, Object x, int targetSqlType) {
        parameters.put(parameterIndex, x);
    }

    @Override
    public void setObject(int parameterIndex, Object x) {
        parameters.put(parameterIndex, x);
    }

    @Override
    public boolean execute() throws SQLException {
        return execute(buildSql());
    }

    @Override
    public void addBatch() throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public void setCharacterStream(int parameterIndex, Reader reader, int length) {}

    @Override
    public void setRef(int parameterIndex, Ref x) {}

    @Override
    public void setBlob(int parameterIndex, Blob x) {}

    @Override
    public void setClob(int parameterIndex, Clob x) {}

    @Override
    public void setArray(int parameterIndex, Array x) {}

    @Override
    public ResultSetMetaData getMetaData() throws SQLException {
        if (currentResultSet != null) {
            return currentResultSet.getMetaData();
        }
        return new LumiResultSetMetaData(List.of());
    }

    @Override
    public void setDate(int parameterIndex, Date x, Calendar cal) {
        setDate(parameterIndex, x);
    }

    @Override
    public void setTime(int parameterIndex, Time x, Calendar cal) {
        setTime(parameterIndex, x);
    }

    @Override
    public void setTimestamp(int parameterIndex, Timestamp x, Calendar cal) {
        setTimestamp(parameterIndex, x);
    }

    @Override
    public void setNull(int parameterIndex, int sqlType, String typeName) {
        setNull(parameterIndex, sqlType);
    }

    @Override
    public void setURL(int parameterIndex, URL x) {
        parameters.put(parameterIndex, x != null ? x.toString() : null);
    }

    @Override
    public ParameterMetaData getParameterMetaData() {
        return null;
    }

    @Override
    public void setRowId(int parameterIndex, RowId x) {}

    @Override
    public void setNString(int parameterIndex, String value) {
        setString(parameterIndex, value);
    }

    @Override
    public void setNCharacterStream(int parameterIndex, Reader value, long length) {}

    @Override
    public void setNClob(int parameterIndex, NClob value) {}

    @Override
    public void setClob(int parameterIndex, Reader reader, long length) {}

    @Override
    public void setBlob(int parameterIndex, InputStream inputStream, long length) {}

    @Override
    public void setNClob(int parameterIndex, Reader reader, long length) {}

    @Override
    public void setSQLXML(int parameterIndex, SQLXML xmlObject) {}

    @Override
    public void setObject(int parameterIndex, Object x, int targetSqlType, int scaleOrLength) {
        setObject(parameterIndex, x);
    }

    @Override
    public void setAsciiStream(int parameterIndex, InputStream x, long length) {}

    @Override
    public void setBinaryStream(int parameterIndex, InputStream x, long length) {}

    @Override
    public void setCharacterStream(int parameterIndex, Reader reader, long length) {}

    @Override
    public void setAsciiStream(int parameterIndex, InputStream x) {}

    @Override
    public void setBinaryStream(int parameterIndex, InputStream x) {}

    @Override
    public void setCharacterStream(int parameterIndex, Reader reader) {}

    @Override
    public void setNCharacterStream(int parameterIndex, Reader value) {}

    @Override
    public void setClob(int parameterIndex, Reader reader) {}

    @Override
    public void setBlob(int parameterIndex, InputStream inputStream) {}

    @Override
    public void setNClob(int parameterIndex, Reader reader) {}
}
