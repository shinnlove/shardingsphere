/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.shardingsphere.driver.state.circuit.metadata;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.RowIdLifetime;

/**
 * 由 {@link org.apache.shardingsphere.driver.state.circuit.connection.CircuitBreakerConnection#getMetaData} 构造。
 * Circuit breaker meta data.
 */
public final class CircuitBreakerDatabaseMetaData implements DatabaseMetaData {
    
    @Override
    public boolean allProceduresAreCallable() {
        return false;
    }
    
    @Override
    public boolean allTablesAreSelectable() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getURL() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getUserName() {
        return null;
    }
    
    /**
     * 此实现对 {@code isReadOnly} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isReadOnly() {
        return false;
    }
    
    @Override
    public boolean nullsAreSortedHigh() {
        return false;
    }
    
    @Override
    public boolean nullsAreSortedLow() {
        return false;
    }
    
    @Override
    public boolean nullsAreSortedAtStart() {
        return false;
    }
    
    @Override
    public boolean nullsAreSortedAtEnd() {
        return false;
    }
    
    /**
     * 返回固定值 {@code "H2"}.
     */
    @Override
    public String getDatabaseProductName() {
        return "H2";
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getDatabaseProductVersion() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getDriverName() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getDriverVersion() {
        return null;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getDriverMajorVersion() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getDriverMinorVersion() {
        return 0;
    }
    
    @Override
    public boolean usesLocalFiles() {
        return false;
    }
    
    @Override
    public boolean usesLocalFilePerTable() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsMixedCaseIdentifiers} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsMixedCaseIdentifiers() {
        return false;
    }
    
    @Override
    public boolean storesUpperCaseIdentifiers() {
        return false;
    }
    
    @Override
    public boolean storesLowerCaseIdentifiers() {
        return false;
    }
    
    @Override
    public boolean storesMixedCaseIdentifiers() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsMixedCaseQuotedIdentifiers} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsMixedCaseQuotedIdentifiers() {
        return false;
    }
    
    @Override
    public boolean storesUpperCaseQuotedIdentifiers() {
        return false;
    }
    
    @Override
    public boolean storesLowerCaseQuotedIdentifiers() {
        return false;
    }
    
    @Override
    public boolean storesMixedCaseQuotedIdentifiers() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getIdentifierQuoteString() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getSQLKeywords() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getNumericFunctions() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getStringFunctions() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getSystemFunctions() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getTimeDateFunctions() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getSearchStringEscape() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getExtraNameCharacters() {
        return null;
    }
    
    /**
     * 此实现对 {@code supportsAlterTableWithAddColumn} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsAlterTableWithAddColumn() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsAlterTableWithDropColumn} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsAlterTableWithDropColumn() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsColumnAliasing} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsColumnAliasing() {
        return false;
    }
    
    @Override
    public boolean nullPlusNonNullIsNull() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsConvert} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsConvert() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsConvert} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsConvert(final int fromType, final int toType) {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsTableCorrelationNames} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsTableCorrelationNames() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsDifferentTableCorrelationNames} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsDifferentTableCorrelationNames() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsExpressionsInOrderBy} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsExpressionsInOrderBy() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsOrderByUnrelated} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsOrderByUnrelated() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsGroupBy} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsGroupBy() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsGroupByUnrelated} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsGroupByUnrelated() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsGroupByBeyondSelect} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsGroupByBeyondSelect() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsLikeEscapeClause} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsLikeEscapeClause() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsMultipleResultSets} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsMultipleResultSets() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsMultipleTransactions} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsMultipleTransactions() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsNonNullableColumns} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsNonNullableColumns() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsMinimumSQLGrammar} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsMinimumSQLGrammar() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsCoreSQLGrammar} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsCoreSQLGrammar() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsExtendedSQLGrammar} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsExtendedSQLGrammar() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsANSI92EntryLevelSQL} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsANSI92EntryLevelSQL() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsANSI92IntermediateSQL} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsANSI92IntermediateSQL() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsANSI92FullSQL} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsANSI92FullSQL() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsIntegrityEnhancementFacility} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsIntegrityEnhancementFacility() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsOuterJoins} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsOuterJoins() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsFullOuterJoins} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsFullOuterJoins() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsLimitedOuterJoins} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsLimitedOuterJoins() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getSchemaTerm() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getProcedureTerm() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getCatalogTerm() {
        return null;
    }
    
    /**
     * 此实现对 {@code isCatalogAtStart} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isCatalogAtStart() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public String getCatalogSeparator() {
        return null;
    }
    
    /**
     * 此实现对 {@code supportsSchemasInDataManipulation} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSchemasInDataManipulation() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsSchemasInProcedureCalls} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSchemasInProcedureCalls() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsSchemasInTableDefinitions} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSchemasInTableDefinitions() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsSchemasInIndexDefinitions} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSchemasInIndexDefinitions() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsSchemasInPrivilegeDefinitions} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSchemasInPrivilegeDefinitions() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsCatalogsInDataManipulation} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsCatalogsInDataManipulation() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsCatalogsInProcedureCalls} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsCatalogsInProcedureCalls() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsCatalogsInTableDefinitions} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsCatalogsInTableDefinitions() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsCatalogsInIndexDefinitions} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsCatalogsInIndexDefinitions() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsCatalogsInPrivilegeDefinitions} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsCatalogsInPrivilegeDefinitions() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsPositionedDelete} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsPositionedDelete() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsPositionedUpdate} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsPositionedUpdate() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsSelectForUpdate} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSelectForUpdate() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsStoredProcedures} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsStoredProcedures() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsSubqueriesInComparisons} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSubqueriesInComparisons() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsSubqueriesInExists} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSubqueriesInExists() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsSubqueriesInIns} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSubqueriesInIns() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsSubqueriesInQuantifieds} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSubqueriesInQuantifieds() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsCorrelatedSubqueries} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsCorrelatedSubqueries() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsUnion} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsUnion() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsUnionAll} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsUnionAll() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsOpenCursorsAcrossCommit} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsOpenCursorsAcrossCommit() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsOpenCursorsAcrossRollback} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsOpenCursorsAcrossRollback() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsOpenStatementsAcrossCommit} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsOpenStatementsAcrossCommit() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsOpenStatementsAcrossRollback} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsOpenStatementsAcrossRollback() {
        return false;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxBinaryLiteralLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxCharLiteralLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxColumnNameLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxColumnsInGroupBy() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxColumnsInIndex() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxColumnsInOrderBy() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxColumnsInSelect() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxColumnsInTable() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxConnections() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxCursorNameLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxIndexLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxSchemaNameLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxProcedureNameLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxCatalogNameLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxRowSize() {
        return 0;
    }
    
    @Override
    public boolean doesMaxRowSizeIncludeBlobs() {
        return false;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxStatementLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxStatements() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxTableNameLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxTablesInSelect() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getMaxUserNameLength() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getDefaultTransactionIsolation() {
        return 0;
    }
    
    /**
     * 此实现对 {@code supportsTransactions} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsTransactions() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsTransactionIsolationLevel} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsTransactionIsolationLevel(final int level) {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsDataDefinitionAndDataManipulationTransactions} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsDataDefinitionAndDataManipulationTransactions() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsDataManipulationTransactionsOnly} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsDataManipulationTransactionsOnly() {
        return false;
    }
    
    @Override
    public boolean dataDefinitionCausesTransactionCommit() {
        return false;
    }
    
    @Override
    public boolean dataDefinitionIgnoredInTransactions() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getProcedures(final String catalog, final String schemaPattern, final String procedureNamePattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getProcedureColumns(final String catalog, final String schemaPattern, final String procedureNamePattern, final String columnNamePattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getTables(final String catalog, final String schemaPattern, final String tableNamePattern, final String[] types) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getSchemas() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getSchemas(final String catalog, final String schemaPattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getCatalogs() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getTableTypes() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getColumns(final String catalog, final String schemaPattern, final String tableNamePattern, final String columnNamePattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getColumnPrivileges(final String catalog, final String schema, final String table, final String columnNamePattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getTablePrivileges(final String catalog, final String schemaPattern, final String tableNamePattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getBestRowIdentifier(final String catalog, final String schema, final String table, final int scope, final boolean nullable) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getVersionColumns(final String catalog, final String schema, final String table) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getPrimaryKeys(final String catalog, final String schema, final String table) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getImportedKeys(final String catalog, final String schema, final String table) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getExportedKeys(final String catalog, final String schema, final String table) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getCrossReference(final String parentCatalog, final String parentSchema, final String parentTable, final String foreignCatalog,
                                       final String foreignSchema, final String foreignTable) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getTypeInfo() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getIndexInfo(final String catalog, final String schema, final String table, final boolean unique, final boolean approximate) {
        return null;
    }
    
    /**
     * 此实现对 {@code supportsResultSetType} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsResultSetType(final int type) {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsResultSetConcurrency} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsResultSetConcurrency(final int type, final int concurrency) {
        return false;
    }
    
    @Override
    public boolean ownUpdatesAreVisible(final int type) {
        return false;
    }
    
    @Override
    public boolean ownDeletesAreVisible(final int type) {
        return false;
    }
    
    @Override
    public boolean ownInsertsAreVisible(final int type) {
        return false;
    }
    
    @Override
    public boolean othersUpdatesAreVisible(final int type) {
        return false;
    }
    
    @Override
    public boolean othersDeletesAreVisible(final int type) {
        return false;
    }
    
    @Override
    public boolean othersInsertsAreVisible(final int type) {
        return false;
    }
    
    @Override
    public boolean updatesAreDetected(final int type) {
        return false;
    }
    
    @Override
    public boolean deletesAreDetected(final int type) {
        return false;
    }
    
    @Override
    public boolean insertsAreDetected(final int type) {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsBatchUpdates} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsBatchUpdates() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getUDTs(final String catalog, final String schemaPattern, final String typeNamePattern, final int[] types) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public Connection getConnection() {
        return null;
    }
    
    /**
     * 此实现对 {@code supportsSavepoints} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsSavepoints() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsNamedParameters} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsNamedParameters() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsMultipleOpenResults} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsMultipleOpenResults() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsGetGeneratedKeys} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsGetGeneratedKeys() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getSuperTypes(final String catalog, final String schemaPattern, final String typeNamePattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getSuperTables(final String catalog, final String schemaPattern, final String tableNamePattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getAttributes(final String catalog, final String schemaPattern, final String typeNamePattern, final String attributeNamePattern) {
        return null;
    }
    
    /**
     * 此实现对 {@code supportsResultSetHoldability} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsResultSetHoldability(final int holdability) {
        return false;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getResultSetHoldability() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getDatabaseMajorVersion() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getDatabaseMinorVersion() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getJDBCMajorVersion() {
        return 0;
    }
    
    /**
     * 此实现返回固定数值 {@code 0}.
     */
    @Override
    public int getJDBCMinorVersion() {
        return 0;
    }
    
    /**
     * 取得SQL状态类型.
     */
    @Override
    public int getSQLStateType() {
        return sqlStateSQL;
    }
    
    @Override
    public boolean locatorsUpdateCopy() {
        return false;
    }
    
    /**
     * 此实现对 {@code supportsStatementPooling} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsStatementPooling() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public RowIdLifetime getRowIdLifetime() {
        return null;
    }
    
    /**
     * 此实现对 {@code supportsStoredFunctionsUsingCallSyntax} 的判断固定为 {@code false}.
     */
    @Override
    public boolean supportsStoredFunctionsUsingCallSyntax() {
        return false;
    }
    
    @Override
    public boolean autoCommitFailureClosesAllResultSets() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getClientInfoProperties() {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getFunctions(final String catalog, final String schemaPattern, final String functionNamePattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getFunctionColumns(final String catalog, final String schemaPattern, final String functionNamePattern, final String columnNamePattern) {
        return null;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public ResultSet getPseudoColumns(final String catalog, final String schemaPattern, final String tableNamePattern, final String columnNamePattern) {
        return null;
    }
    
    @Override
    public boolean generatedKeyAlwaysReturned() {
        return false;
    }
    
    /**
     * 此实现直接返回 null.
     */
    @Override
    public <T> T unwrap(final Class<T> iface) {
        return null;
    }
    
    /**
     * 此实现对 {@code isWrapperFor} 的判断固定为 {@code false}.
     */
    @Override
    public boolean isWrapperFor(final Class<?> iface) {
        return false;
    }
}
