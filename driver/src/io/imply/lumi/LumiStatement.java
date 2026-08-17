package io.imply.lumi;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class LumiStatement implements Statement {
    protected final LumiConnection connection;
    protected ResultSet currentResultSet;
    protected boolean closed = false;
    protected int maxRows = 0;
    protected int queryTimeout = 60;

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public LumiStatement(LumiConnection connection) {
        this.connection = connection;
    }

    @Override
    public ResultSet executeQuery(String sql) throws SQLException {
        checkClosed();
        try {
            String payload = "{\"query\":" + SimpleJson.quote(sql) + ",\"resultFormat\":\"array\",\"header\":true}";
            String auth = Base64.getEncoder().encodeToString(("lumi:" + connection.getApiKey()).getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(connection.getEndpointUrl()))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Basic " + auth)
                    .header("User-Agent", "Lumi-Metabase-Driver/1.0")
                    .timeout(Duration.ofSeconds(queryTimeout > 0 ? queryTimeout : 60))
                    .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (response.statusCode() != 200) {
                throw new SQLException("Lumi SQL query failed (HTTP " + response.statusCode() + "): " + response.body());
            }

            List<List<Object>> parsed = SimpleJson.parse2DArray(response.body());
            List<String> columnNames = new ArrayList<>();
            List<List<Object>> rows = new ArrayList<>();

            if (!parsed.isEmpty()) {
                for (Object o : parsed.get(0)) {
                    columnNames.add(o != null ? o.toString() : "");
                }
                for (int r = 1; r < parsed.size(); r++) {
                    if (maxRows > 0 && rows.size() >= maxRows) break;
                    rows.add(parsed.get(r));
                }
            }

            this.currentResultSet = new LumiResultSet(this, columnNames, rows);
            return this.currentResultSet;
        } catch (SQLException e) {
            throw e;
        } catch (Exception e) {
            throw new SQLException("Error executing query against Lumi: " + e.getMessage(), e);
        }
    }

    @Override
    public int executeUpdate(String sql) throws SQLException {
        throw new SQLFeatureNotSupportedException("Updates not supported on Lumi");
    }

    @Override
    public void close() {
        if (currentResultSet != null) {
            try {
                currentResultSet.close();
            } catch (SQLException ignored) {}
        }
        this.closed = true;
    }

    @Override
    public int getMaxFieldSize() { return 0; }

    @Override
    public void setMaxFieldSize(int max) {}

    @Override
    public int getMaxRows() { return maxRows; }

    @Override
    public void setMaxRows(int max) { this.maxRows = max; }

    @Override
    public void setEscapeProcessing(boolean enable) {}

    @Override
    public int getQueryTimeout() { return queryTimeout; }

    @Override
    public void setQueryTimeout(int seconds) { this.queryTimeout = seconds; }

    @Override
    public void cancel() {}

    @Override
    public SQLWarning getWarnings() { return null; }

    @Override
    public void clearWarnings() {}

    @Override
    public void setCursorName(String name) {}

    @Override
    public boolean execute(String sql) throws SQLException {
        executeQuery(sql);
        return true;
    }

    @Override
    public ResultSet getResultSet() { return currentResultSet; }

    @Override
    public int getUpdateCount() { return -1; }

    @Override
    public boolean getMoreResults() { return false; }

    @Override
    public void setFetchDirection(int direction) {}

    @Override
    public int getFetchDirection() { return ResultSet.FETCH_FORWARD; }

    @Override
    public void setFetchSize(int rows) {}

    @Override
    public int getFetchSize() { return 1000; }

    @Override
    public int getResultSetConcurrency() { return ResultSet.CONCUR_READ_ONLY; }

    @Override
    public int getResultSetType() { return ResultSet.TYPE_FORWARD_ONLY; }

    @Override
    public void addBatch(String sql) throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public void clearBatch() {}

    @Override
    public int[] executeBatch() throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public Connection getConnection() { return connection; }

    @Override
    public boolean getMoreResults(int current) { return false; }

    @Override
    public ResultSet getGeneratedKeys() throws SQLException {
        return new LumiResultSet(this, List.of(), List.of());
    }

    @Override
    public int executeUpdate(String sql, int autoGeneratedKeys) throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public int executeUpdate(String sql, int[] columnIndexes) throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public int executeUpdate(String sql, String[] columnNames) throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    @Override
    public boolean execute(String sql, int autoGeneratedKeys) throws SQLException {
        return execute(sql);
    }

    @Override
    public boolean execute(String sql, int[] columnIndexes) throws SQLException {
        return execute(sql);
    }

    @Override
    public boolean execute(String sql, String[] columnNames) throws SQLException {
        return execute(sql);
    }

    @Override
    public int getResultSetHoldability() { return ResultSet.HOLD_CURSORS_OVER_COMMIT; }

    @Override
    public boolean isClosed() { return closed; }

    @Override
    public void setPoolable(boolean poolable) {}

    @Override
    public boolean isPoolable() { return false; }

    @Override
    public void closeOnCompletion() {}

    @Override
    public boolean isCloseOnCompletion() { return false; }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) return iface.cast(this);
        throw new SQLException("Cannot unwrap to " + iface.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) { return iface.isInstance(this); }

    protected void checkClosed() throws SQLException {
        if (closed) throw new SQLException("Statement is closed");
    }
}
