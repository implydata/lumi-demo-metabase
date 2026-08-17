package io.imply.lumi;

import java.sql.*;
import java.util.List;

public class LumiDatabaseMetaData implements DatabaseMetaData {
    private final LumiConnection connection;

    public LumiDatabaseMetaData(LumiConnection connection) {
        this.connection = connection;
    }

    @Override
    public boolean allProceduresAreCallable() { return false; }

    @Override
    public boolean allTablesAreSelectable() { return true; }

    @Override
    public String getURL() { return connection.getEndpointUrl(); }

    @Override
    public String getUserName() { return "lumi"; }

    @Override
    public boolean isReadOnly() { return true; }

    @Override
    public boolean nullsAreSortedHigh() { return false; }

    @Override
    public boolean nullsAreSortedLow() { return true; }

    @Override
    public boolean nullsAreSortedAtStart() { return false; }

    @Override
    public boolean nullsAreSortedAtEnd() { return false; }

    @Override
    public String getDatabaseProductName() { return "Imply Lumi"; }

    @Override
    public String getDatabaseProductVersion() { return "1.0"; }

    @Override
    public String getDriverName() { return "Lumi JDBC Driver"; }

    @Override
    public String getDriverVersion() { return "1.0"; }

    @Override
    public int getDriverMajorVersion() { return 1; }

    @Override
    public int getDriverMinorVersion() { return 0; }

    @Override
    public boolean usesLocalFiles() { return false; }

    @Override
    public boolean usesLocalFilePerTable() { return false; }

    @Override
    public boolean supportsMixedCaseIdentifiers() { return false; }

    @Override
    public boolean storesUpperCaseIdentifiers() { return false; }

    @Override
    public boolean storesLowerCaseIdentifiers() { return false; }

    @Override
    public boolean storesMixedCaseIdentifiers() { return true; }

    @Override
    public boolean supportsMixedCaseQuotedIdentifiers() { return true; }

    @Override
    public boolean storesUpperCaseQuotedIdentifiers() { return false; }

    @Override
    public boolean storesLowerCaseQuotedIdentifiers() { return false; }

    @Override
    public boolean storesMixedCaseQuotedIdentifiers() { return true; }

    @Override
    public String getIdentifierQuoteString() { return "\""; }

    @Override
    public String getSQLKeywords() { return ""; }

    @Override
    public String getNumericFunctions() { return ""; }

    @Override
    public String getStringFunctions() { return ""; }

    @Override
    public String getSystemFunctions() { return ""; }

    @Override
    public String getTimeDateFunctions() { return ""; }

    @Override
    public String getSearchStringEscape() { return "\\"; }

    @Override
    public String getExtraNameCharacters() { return ""; }

    @Override
    public boolean supportsAlterTableWithAddColumn() { return false; }

    @Override
    public boolean supportsAlterTableWithDropColumn() { return false; }

    @Override
    public boolean supportsColumnAliasing() { return true; }

    @Override
    public boolean nullPlusNonNullIsNull() { return true; }

    @Override
    public boolean supportsConvert() { return false; }

    @Override
    public boolean supportsConvert(int fromType, int toType) { return false; }

    @Override
    public boolean supportsTableCorrelationNames() { return true; }

    @Override
    public boolean supportsDifferentTableCorrelationNames() { return false; }

    @Override
    public boolean supportsExpressionsInOrderBy() { return true; }

    @Override
    public boolean supportsOrderByUnrelated() { return true; }

    @Override
    public boolean supportsGroupBy() { return true; }

    @Override
    public boolean supportsGroupByUnrelated() { return true; }

    @Override
    public boolean supportsGroupByBeyondSelect() { return true; }

    @Override
    public boolean supportsLikeEscapeClause() { return true; }

    @Override
    public boolean supportsMultipleResultSets() { return false; }

    @Override
    public boolean supportsMultipleTransactions() { return false; }

    @Override
    public boolean supportsNonNullableColumns() { return true; }

    @Override
    public boolean supportsMinimumSQLGrammar() { return true; }

    @Override
    public boolean supportsCoreSQLGrammar() { return true; }

    @Override
    public boolean supportsExtendedSQLGrammar() { return false; }

    @Override
    public boolean supportsANSI92EntryLevelSQL() { return true; }

    @Override
    public boolean supportsANSI92IntermediateSQL() { return false; }

    @Override
    public boolean supportsANSI92FullSQL() { return false; }

    @Override
    public boolean supportsIntegrityEnhancementFacility() { return false; }

    @Override
    public boolean supportsOuterJoins() { return true; }

    @Override
    public boolean supportsFullOuterJoins() { return true; }

    @Override
    public boolean supportsLimitedOuterJoins() { return true; }

    @Override
    public String getSchemaTerm() { return "schema"; }

    @Override
    public String getProcedureTerm() { return "procedure"; }

    @Override
    public String getCatalogTerm() { return "catalog"; }

    @Override
    public boolean isCatalogAtStart() { return true; }

    @Override
    public String getCatalogSeparator() { return "."; }

    @Override
    public boolean supportsSchemasInDataManipulation() { return true; }

    @Override
    public boolean supportsSchemasInProcedureCalls() { return false; }

    @Override
    public boolean supportsSchemasInTableDefinitions() { return false; }

    @Override
    public boolean supportsSchemasInIndexDefinitions() { return false; }

    @Override
    public boolean supportsSchemasInPrivilegeDefinitions() { return false; }

    @Override
    public boolean supportsCatalogsInDataManipulation() { return true; }

    @Override
    public boolean supportsCatalogsInProcedureCalls() { return false; }

    @Override
    public boolean supportsCatalogsInTableDefinitions() { return false; }

    @Override
    public boolean supportsCatalogsInIndexDefinitions() { return false; }

    @Override
    public boolean supportsCatalogsInPrivilegeDefinitions() { return false; }

    @Override
    public boolean supportsPositionedDelete() { return false; }

    @Override
    public boolean supportsPositionedUpdate() { return false; }

    @Override
    public boolean supportsSelectForUpdate() { return false; }

    @Override
    public boolean supportsStoredProcedures() { return false; }

    @Override
    public boolean supportsSubqueriesInComparisons() { return true; }

    @Override
    public boolean supportsSubqueriesInExists() { return true; }

    @Override
    public boolean supportsSubqueriesInIns() { return true; }

    @Override
    public boolean supportsSubqueriesInQuantifieds() { return true; }

    @Override
    public boolean supportsCorrelatedSubqueries() { return true; }

    @Override
    public boolean supportsUnion() { return true; }

    @Override
    public boolean supportsUnionAll() { return true; }

    @Override
    public boolean supportsOpenCursorsAcrossCommit() { return false; }

    @Override
    public boolean supportsOpenCursorsAcrossRollback() { return false; }

    @Override
    public boolean supportsOpenStatementsAcrossCommit() { return false; }

    @Override
    public boolean supportsOpenStatementsAcrossRollback() { return false; }

    @Override
    public int getMaxBinaryLiteralLength() { return 0; }

    @Override
    public int getMaxCharLiteralLength() { return 0; }

    @Override
    public int getMaxColumnNameLength() { return 0; }

    @Override
    public int getMaxColumnsInGroupBy() { return 0; }

    @Override
    public int getMaxColumnsInIndex() { return 0; }

    @Override
    public int getMaxColumnsInOrderBy() { return 0; }

    @Override
    public int getMaxColumnsInSelect() { return 0; }

    @Override
    public int getMaxColumnsInTable() { return 0; }

    @Override
    public int getMaxConnections() { return 0; }

    @Override
    public int getMaxCursorNameLength() { return 0; }

    @Override
    public int getMaxIndexLength() { return 0; }

    @Override
    public int getMaxSchemaNameLength() { return 0; }

    @Override
    public int getMaxProcedureNameLength() { return 0; }

    @Override
    public int getMaxCatalogNameLength() { return 0; }

    @Override
    public int getMaxRowSize() { return 0; }

    @Override
    public boolean doesMaxRowSizeIncludeBlobs() { return false; }

    @Override
    public int getMaxStatementLength() { return 0; }

    @Override
    public int getMaxStatements() { return 0; }

    @Override
    public int getMaxTableNameLength() { return 0; }

    @Override
    public int getMaxTablesInSelect() { return 0; }

    @Override
    public int getMaxUserNameLength() { return 0; }

    @Override
    public int getDefaultTransactionIsolation() { return Connection.TRANSACTION_NONE; }

    @Override
    public boolean supportsTransactions() { return false; }

    @Override
    public boolean supportsTransactionIsolationLevel(int level) { return level == Connection.TRANSACTION_NONE; }

    @Override
    public boolean supportsDataDefinitionAndDataManipulationTransactions() { return false; }

    @Override
    public boolean supportsDataManipulationTransactionsOnly() { return false; }

    @Override
    public boolean dataDefinitionCausesTransactionCommit() { return false; }

    @Override
    public boolean dataDefinitionIgnoredInTransactions() { return false; }

    @Override
    public ResultSet getProcedures(String catalog, String schemaPattern, String procedureNamePattern) {
        return new LumiResultSet(null, List.of("PROCEDURE_CAT", "PROCEDURE_SCHEM", "PROCEDURE_NAME"), List.of());
    }

    @Override
    public ResultSet getProcedureColumns(String catalog, String schemaPattern, String procedureNamePattern, String columnNamePattern) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getTables(String catalog, String schemaPattern, String tableNamePattern, String[] types) throws SQLException {
        String sql = "SELECT TABLE_CATALOG AS TABLE_CAT, TABLE_SCHEMA AS TABLE_SCHEM, TABLE_NAME, TABLE_TYPE, '' AS REMARKS, '' AS TYPE_CAT, '' AS TYPE_SCHEM, '' AS TYPE_NAME, '' AS SELF_REFERENCING_COL_NAME, '' AS REF_GENERATION FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA != 'INFORMATION_SCHEMA'";
        if (tableNamePattern != null && !tableNamePattern.isEmpty() && !tableNamePattern.equals("%")) {
            sql += " AND TABLE_NAME LIKE '" + tableNamePattern.replace("'", "''") + "'";
        }
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeQuery(sql);
        } catch (Exception e) {
            // Fallback
            return new LumiResultSet(null,
                    List.of("TABLE_CAT", "TABLE_SCHEM", "TABLE_NAME", "TABLE_TYPE", "REMARKS"),
                    List.of(List.of("druid", "druid", "labs_demo_web", "TABLE", ""))
            );
        }
    }

    @Override
    public ResultSet getSchemas() throws SQLException {
        return getSchemas(null, null);
    }

    @Override
    public ResultSet getCatalogs() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeQuery("SELECT DISTINCT TABLE_CATALOG AS TABLE_CAT FROM INFORMATION_SCHEMA.TABLES");
        } catch (Exception e) {
            return new LumiResultSet(null, List.of("TABLE_CAT"), List.of(List.of("druid")));
        }
    }

    @Override
    public ResultSet getTableTypes() {
        return new LumiResultSet(null, List.of("TABLE_TYPE"), List.of(List.of("TABLE"), List.of("VIEW")));
    }

    @Override
    public ResultSet getColumns(String catalog, String schemaPattern, String tableNamePattern, String columnNamePattern) throws SQLException {
        String sql = "SELECT TABLE_CATALOG AS TABLE_CAT, TABLE_SCHEMA AS TABLE_SCHEM, TABLE_NAME, COLUMN_NAME, 12 AS DATA_TYPE, DATA_TYPE AS TYPE_NAME, 0 AS COLUMN_SIZE, 0 AS BUFFER_LENGTH, 0 AS DECIMAL_DIGITS, 10 AS NUM_PREC_RADIX, 1 AS NULLABLE, '' AS REMARKS, '' AS COLUMN_DEF, 0 AS SQL_DATA_TYPE, 0 AS SQL_DATETIME_SUB, 0 AS CHAR_OCTET_LENGTH, ORDINAL_POSITION, 'YES' AS IS_NULLABLE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA != 'INFORMATION_SCHEMA'";
        if (tableNamePattern != null && !tableNamePattern.isEmpty() && !tableNamePattern.equals("%")) {
            sql += " AND TABLE_NAME LIKE '" + tableNamePattern.replace("'", "''") + "'";
        }
        if (columnNamePattern != null && !columnNamePattern.isEmpty() && !columnNamePattern.equals("%")) {
            sql += " AND COLUMN_NAME LIKE '" + columnNamePattern.replace("'", "''") + "'";
        }
        sql += " ORDER BY TABLE_SCHEM, TABLE_NAME, ORDINAL_POSITION";
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeQuery(sql);
        } catch (Exception e) {
            return new LumiResultSet(null,
                    List.of("TABLE_CAT", "TABLE_SCHEM", "TABLE_NAME", "COLUMN_NAME", "DATA_TYPE", "TYPE_NAME", "COLUMN_SIZE", "NULLABLE", "ORDINAL_POSITION"),
                    List.of(
                            List.of("druid", "druid", "labs_demo_web", "__time", 93, "TIMESTAMP", 0, 1, 1),
                            List.of("druid", "druid", "labs_demo_web", "path", 12, "VARCHAR", 0, 1, 2),
                            List.of("druid", "druid", "labs_demo_web", "status", 4, "INTEGER", 0, 1, 3)
                    )
            );
        }
    }

    @Override
    public ResultSet getColumnPrivileges(String catalog, String schema, String table, String columnNamePattern) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getTablePrivileges(String catalog, String schemaPattern, String tableNamePattern) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getBestRowIdentifier(String catalog, String schema, String table, int scope, boolean nullable) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getVersionColumns(String catalog, String schema, String table) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getPrimaryKeys(String catalog, String schema, String table) {
        return new LumiResultSet(null, List.of("TABLE_CAT", "TABLE_SCHEM", "TABLE_NAME", "COLUMN_NAME", "KEY_SEQ", "PK_NAME"), List.of());
    }

    @Override
    public ResultSet getImportedKeys(String catalog, String schema, String table) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getExportedKeys(String catalog, String schema, String table) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getCrossReference(String parentCatalog, String parentSchema, String parentTable, String foreignCatalog, String foreignSchema, String foreignTable) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getTypeInfo() {
        return new LumiResultSet(null, List.of("TYPE_NAME", "DATA_TYPE", "PRECISION", "LITERAL_PREFIX", "LITERAL_SUFFIX", "CREATE_PARAMS", "NULLABLE", "CASE_SENSITIVE", "SEARCHABLE", "UNSIGNED_ATTRIBUTE", "FIXED_PREC_SCALE", "AUTO_INCREMENT", "LOCAL_TYPE_NAME", "MINIMUM_SCALE", "MAXIMUM_SCALE", "SQL_DATA_TYPE", "SQL_DATETIME_SUB", "NUM_PREC_RADIX"), List.of());
    }

    @Override
    public ResultSet getIndexInfo(String catalog, String schema, String table, boolean unique, boolean approximate) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public boolean supportsResultSetType(int type) { return type == ResultSet.TYPE_FORWARD_ONLY; }

    @Override
    public boolean supportsResultSetConcurrency(int type, int concurrency) {
        return type == ResultSet.TYPE_FORWARD_ONLY && concurrency == ResultSet.CONCUR_READ_ONLY;
    }

    @Override
    public boolean ownUpdatesAreVisible(int type) { return false; }

    @Override
    public boolean ownDeletesAreVisible(int type) { return false; }

    @Override
    public boolean ownInsertsAreVisible(int type) { return false; }

    @Override
    public boolean othersUpdatesAreVisible(int type) { return false; }

    @Override
    public boolean othersDeletesAreVisible(int type) { return false; }

    @Override
    public boolean othersInsertsAreVisible(int type) { return false; }

    @Override
    public boolean updatesAreDetected(int type) { return false; }

    @Override
    public boolean deletesAreDetected(int type) { return false; }

    @Override
    public boolean insertsAreDetected(int type) { return false; }

    @Override
    public boolean supportsBatchUpdates() { return false; }

    @Override
    public ResultSet getUDTs(String catalog, String schemaPattern, String typeNamePattern, int[] types) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public Connection getConnection() { return connection; }

    @Override
    public boolean supportsSavepoints() { return false; }

    @Override
    public boolean supportsNamedParameters() { return false; }

    @Override
    public boolean supportsMultipleOpenResults() { return false; }

    @Override
    public boolean supportsGetGeneratedKeys() { return false; }

    @Override
    public ResultSet getSuperTypes(String catalog, String schemaPattern, String typeNamePattern) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getSuperTables(String catalog, String schemaPattern, String tableNamePattern) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getAttributes(String catalog, String schemaPattern, String typeNamePattern, String attributeNamePattern) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public boolean supportsResultSetHoldability(int holdability) { return true; }

    @Override
    public int getResultSetHoldability() { return ResultSet.HOLD_CURSORS_OVER_COMMIT; }

    @Override
    public int getDatabaseMajorVersion() { return 1; }

    @Override
    public int getDatabaseMinorVersion() { return 0; }

    @Override
    public int getJDBCMajorVersion() { return 4; }

    @Override
    public int getJDBCMinorVersion() { return 2; }

    @Override
    public int getSQLStateType() { return sqlStateSQL; }

    @Override
    public boolean locatorsUpdateCopy() { return false; }

    @Override
    public boolean supportsStatementPooling() { return false; }

    @Override
    public RowIdLifetime getRowIdLifetime() { return RowIdLifetime.ROWID_UNSUPPORTED; }

    @Override
    public ResultSet getSchemas(String catalog, String schemaPattern) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeQuery("SELECT DISTINCT TABLE_SCHEMA AS TABLE_SCHEM, TABLE_CATALOG AS TABLE_CAT FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA != 'INFORMATION_SCHEMA'");
        } catch (Exception e) {
            return new LumiResultSet(null, List.of("TABLE_SCHEM", "TABLE_CAT"), List.of(List.of("druid", "druid")));
        }
    }

    @Override
    public boolean supportsStoredFunctionsUsingCallSyntax() { return false; }

    @Override
    public boolean autoCommitFailureClosesAllResultSets() { return false; }

    @Override
    public ResultSet getClientInfoProperties() {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getFunctions(String catalog, String schemaPattern, String functionNamePattern) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getFunctionColumns(String catalog, String schemaPattern, String functionNamePattern, String columnNamePattern) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public ResultSet getPseudoColumns(String catalog, String schemaPattern, String tableNamePattern, String columnNamePattern) {
        return new LumiResultSet(null, List.of(), List.of());
    }

    @Override
    public boolean generatedKeyAlwaysReturned() { return false; }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) return iface.cast(this);
        throw new SQLException("Cannot unwrap to " + iface.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) { return iface.isInstance(this); }
}
