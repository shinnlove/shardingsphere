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

package org.apache.shardingsphere.driver.jdbc.adapter;

import lombok.RequiredArgsConstructor;

import java.sql.DatabaseMetaData;
import java.sql.RowIdLifetime;
import java.sql.SQLException;

/**
 * JDBC 驱动中的{@code AdaptedDatabaseMetaData}，保存{@code databaseMetaData}。
 * Adapted database meta data.
 */
@RequiredArgsConstructor
public abstract class AdaptedDatabaseMetaData extends WrapperAdapter implements DatabaseMetaData {
    
    private final DatabaseMetaData databaseMetaData;
    
    /**
     * 取 {@code databaseMetaData.getURL} 的返回值作为本次调用结果.
     */
    @Override
    public final String getURL() throws SQLException {
        return databaseMetaData.getURL();
    }
    
    /**
     * 取 {@code databaseMetaData.getUserName} 的返回值作为本次调用结果.
     */
    @Override
    public final String getUserName() throws SQLException {
        return databaseMetaData.getUserName();
    }
    
    /**
     * 取 {@code databaseMetaData.getDatabaseProductName} 的返回值作为本次调用结果.
     */
    @Override
    public final String getDatabaseProductName() throws SQLException {
        return databaseMetaData.getDatabaseProductName();
    }
    
    /**
     * 取 {@code databaseMetaData.getDatabaseProductVersion} 的返回值作为本次调用结果.
     */
    @Override
    public final String getDatabaseProductVersion() throws SQLException {
        return databaseMetaData.getDatabaseProductVersion();
    }
    
    /**
     * 取 {@code databaseMetaData.getDriverName} 的返回值作为本次调用结果.
     */
    @Override
    public final String getDriverName() throws SQLException {
        return databaseMetaData.getDriverName();
    }
    
    /**
     * 取 {@code databaseMetaData.getDriverVersion} 的返回值作为本次调用结果.
     */
    @Override
    public final String getDriverVersion() throws SQLException {
        return databaseMetaData.getDriverVersion();
    }
    
    /**
     * 取 {@code databaseMetaData.getDriverMajorVersion} 的返回值作为本次调用结果.
     */
    @Override
    public final int getDriverMajorVersion() {
        return databaseMetaData.getDriverMajorVersion();
    }
    
    /**
     * 取 {@code databaseMetaData.getDriverMinorVersion} 的返回值作为本次调用结果.
     */
    @Override
    public final int getDriverMinorVersion() {
        return databaseMetaData.getDriverMinorVersion();
    }
    
    /**
     * 取 {@code databaseMetaData.getDatabaseMajorVersion} 的返回值作为本次调用结果.
     */
    @Override
    public final int getDatabaseMajorVersion() throws SQLException {
        return databaseMetaData.getDatabaseMajorVersion();
    }
    
    /**
     * 取 {@code databaseMetaData.getDatabaseMinorVersion} 的返回值作为本次调用结果.
     */
    @Override
    public final int getDatabaseMinorVersion() throws SQLException {
        return databaseMetaData.getDatabaseMinorVersion();
    }
    
    /**
     * 取 {@code databaseMetaData.getJDBCMajorVersion} 的返回值作为本次调用结果.
     */
    @Override
    public final int getJDBCMajorVersion() throws SQLException {
        return databaseMetaData.getJDBCMajorVersion();
    }
    
    /**
     * 取 {@code databaseMetaData.getJDBCMinorVersion} 的返回值作为本次调用结果.
     */
    @Override
    public final int getJDBCMinorVersion() throws SQLException {
        return databaseMetaData.getJDBCMinorVersion();
    }
    
    /**
     * 取 {@code databaseMetaData.isReadOnly} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean isReadOnly() throws SQLException {
        return databaseMetaData.isReadOnly();
    }
    
    /**
     * 取 {@code databaseMetaData.allProceduresAreCallable} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean allProceduresAreCallable() throws SQLException {
        return databaseMetaData.allProceduresAreCallable();
    }
    
    /**
     * 取 {@code databaseMetaData.allTablesAreSelectable} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean allTablesAreSelectable() throws SQLException {
        return databaseMetaData.allTablesAreSelectable();
    }
    
    /**
     * 取 {@code databaseMetaData.nullsAreSortedHigh} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean nullsAreSortedHigh() throws SQLException {
        return databaseMetaData.nullsAreSortedHigh();
    }
    
    /**
     * 取 {@code databaseMetaData.nullsAreSortedLow} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean nullsAreSortedLow() throws SQLException {
        return databaseMetaData.nullsAreSortedLow();
    }
    
    /**
     * 取 {@code databaseMetaData.nullsAreSortedAtStart} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean nullsAreSortedAtStart() throws SQLException {
        return databaseMetaData.nullsAreSortedAtStart();
    }
    
    /**
     * 取 {@code databaseMetaData.nullsAreSortedAtEnd} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean nullsAreSortedAtEnd() throws SQLException {
        return databaseMetaData.nullsAreSortedAtEnd();
    }
    
    /**
     * 取 {@code databaseMetaData.usesLocalFiles} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean usesLocalFiles() throws SQLException {
        return databaseMetaData.usesLocalFiles();
    }
    
    /**
     * 取 {@code databaseMetaData.usesLocalFilePerTable} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean usesLocalFilePerTable() throws SQLException {
        return databaseMetaData.usesLocalFilePerTable();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsMixedCaseIdentifiers} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsMixedCaseIdentifiers() throws SQLException {
        return databaseMetaData.supportsMixedCaseIdentifiers();
    }
    
    /**
     * 取 {@code databaseMetaData.storesUpperCaseIdentifiers} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean storesUpperCaseIdentifiers() throws SQLException {
        return databaseMetaData.storesUpperCaseIdentifiers();
    }
    
    /**
     * 取 {@code databaseMetaData.storesLowerCaseIdentifiers} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean storesLowerCaseIdentifiers() throws SQLException {
        return databaseMetaData.storesLowerCaseIdentifiers();
    }
    
    /**
     * 取 {@code databaseMetaData.storesMixedCaseIdentifiers} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean storesMixedCaseIdentifiers() throws SQLException {
        return databaseMetaData.storesMixedCaseIdentifiers();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsMixedCaseQuotedIdentifiers} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsMixedCaseQuotedIdentifiers() throws SQLException {
        return databaseMetaData.supportsMixedCaseQuotedIdentifiers();
    }
    
    /**
     * 取 {@code databaseMetaData.storesUpperCaseQuotedIdentifiers} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean storesUpperCaseQuotedIdentifiers() throws SQLException {
        return databaseMetaData.storesUpperCaseQuotedIdentifiers();
    }
    
    /**
     * 取 {@code databaseMetaData.storesLowerCaseQuotedIdentifiers} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean storesLowerCaseQuotedIdentifiers() throws SQLException {
        return databaseMetaData.storesLowerCaseQuotedIdentifiers();
    }
    
    /**
     * 取 {@code databaseMetaData.storesMixedCaseQuotedIdentifiers} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean storesMixedCaseQuotedIdentifiers() throws SQLException {
        return databaseMetaData.storesMixedCaseQuotedIdentifiers();
    }
    
    /**
     * 取 {@code databaseMetaData.getIdentifierQuoteString} 的返回值作为本次调用结果.
     */
    @Override
    public final String getIdentifierQuoteString() throws SQLException {
        return databaseMetaData.getIdentifierQuoteString();
    }
    
    /**
     * 取 {@code databaseMetaData.getSQLKeywords} 的返回值作为本次调用结果.
     */
    @Override
    public final String getSQLKeywords() throws SQLException {
        return databaseMetaData.getSQLKeywords();
    }
    
    /**
     * 取 {@code databaseMetaData.getNumericFunctions} 的返回值作为本次调用结果.
     */
    @Override
    public final String getNumericFunctions() throws SQLException {
        return databaseMetaData.getNumericFunctions();
    }
    
    /**
     * 取 {@code databaseMetaData.getStringFunctions} 的返回值作为本次调用结果.
     */
    @Override
    public final String getStringFunctions() throws SQLException {
        return databaseMetaData.getStringFunctions();
    }
    
    /**
     * 取 {@code databaseMetaData.getSystemFunctions} 的返回值作为本次调用结果.
     */
    @Override
    public final String getSystemFunctions() throws SQLException {
        return databaseMetaData.getSystemFunctions();
    }
    
    /**
     * 取 {@code databaseMetaData.getTimeDateFunctions} 的返回值作为本次调用结果.
     */
    @Override
    public final String getTimeDateFunctions() throws SQLException {
        return databaseMetaData.getTimeDateFunctions();
    }
    
    /**
     * 取 {@code databaseMetaData.getSearchStringEscape} 的返回值作为本次调用结果.
     */
    @Override
    public final String getSearchStringEscape() throws SQLException {
        return databaseMetaData.getSearchStringEscape();
    }
    
    /**
     * 取 {@code databaseMetaData.getExtraNameCharacters} 的返回值作为本次调用结果.
     */
    @Override
    public final String getExtraNameCharacters() throws SQLException {
        return databaseMetaData.getExtraNameCharacters();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsAlterTableWithAddColumn} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsAlterTableWithAddColumn() throws SQLException {
        return databaseMetaData.supportsAlterTableWithAddColumn();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsAlterTableWithDropColumn} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsAlterTableWithDropColumn() throws SQLException {
        return databaseMetaData.supportsAlterTableWithDropColumn();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsColumnAliasing} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsColumnAliasing() throws SQLException {
        return databaseMetaData.supportsColumnAliasing();
    }
    
    /**
     * 取 {@code databaseMetaData.nullPlusNonNullIsNull} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean nullPlusNonNullIsNull() throws SQLException {
        return databaseMetaData.nullPlusNonNullIsNull();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsConvert} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsConvert() throws SQLException {
        return databaseMetaData.supportsConvert();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsConvert} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsConvert(final int fromType, final int toType) throws SQLException {
        return databaseMetaData.supportsConvert(fromType, toType);
    }
    
    /**
     * 取 {@code databaseMetaData.supportsTableCorrelationNames} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsTableCorrelationNames() throws SQLException {
        return databaseMetaData.supportsTableCorrelationNames();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsDifferentTableCorrelationNames} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsDifferentTableCorrelationNames() throws SQLException {
        return databaseMetaData.supportsDifferentTableCorrelationNames();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsExpressionsInOrderBy} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsExpressionsInOrderBy() throws SQLException {
        return databaseMetaData.supportsExpressionsInOrderBy();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsOrderByUnrelated} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsOrderByUnrelated() throws SQLException {
        return databaseMetaData.supportsOrderByUnrelated();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsGroupBy} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsGroupBy() throws SQLException {
        return databaseMetaData.supportsGroupBy();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsGroupByUnrelated} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsGroupByUnrelated() throws SQLException {
        return databaseMetaData.supportsGroupByUnrelated();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsGroupByBeyondSelect} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsGroupByBeyondSelect() throws SQLException {
        return databaseMetaData.supportsGroupByBeyondSelect();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsLikeEscapeClause} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsLikeEscapeClause() throws SQLException {
        return databaseMetaData.supportsLikeEscapeClause();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsMultipleResultSets} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsMultipleResultSets() throws SQLException {
        return databaseMetaData.supportsMultipleResultSets();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsMultipleTransactions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsMultipleTransactions() throws SQLException {
        return databaseMetaData.supportsMultipleTransactions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsNonNullableColumns} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsNonNullableColumns() throws SQLException {
        return databaseMetaData.supportsNonNullableColumns();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsMinimumSQLGrammar} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsMinimumSQLGrammar() throws SQLException {
        return databaseMetaData.supportsMinimumSQLGrammar();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsCoreSQLGrammar} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsCoreSQLGrammar() throws SQLException {
        return databaseMetaData.supportsCoreSQLGrammar();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsExtendedSQLGrammar} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsExtendedSQLGrammar() throws SQLException {
        return databaseMetaData.supportsExtendedSQLGrammar();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsANSI92EntryLevelSQL} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsANSI92EntryLevelSQL() throws SQLException {
        return databaseMetaData.supportsANSI92EntryLevelSQL();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsANSI92IntermediateSQL} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsANSI92IntermediateSQL() throws SQLException {
        return databaseMetaData.supportsANSI92IntermediateSQL();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsANSI92FullSQL} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsANSI92FullSQL() throws SQLException {
        return databaseMetaData.supportsANSI92FullSQL();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsIntegrityEnhancementFacility} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsIntegrityEnhancementFacility() throws SQLException {
        return databaseMetaData.supportsIntegrityEnhancementFacility();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsOuterJoins} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsOuterJoins() throws SQLException {
        return databaseMetaData.supportsOuterJoins();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsFullOuterJoins} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsFullOuterJoins() throws SQLException {
        return databaseMetaData.supportsFullOuterJoins();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsLimitedOuterJoins} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsLimitedOuterJoins() throws SQLException {
        return databaseMetaData.supportsLimitedOuterJoins();
    }
    
    /**
     * 取 {@code databaseMetaData.getSchemaTerm} 的返回值作为本次调用结果.
     */
    @Override
    public final String getSchemaTerm() throws SQLException {
        return databaseMetaData.getSchemaTerm();
    }
    
    /**
     * 取 {@code databaseMetaData.getProcedureTerm} 的返回值作为本次调用结果.
     */
    @Override
    public final String getProcedureTerm() throws SQLException {
        return databaseMetaData.getProcedureTerm();
    }
    
    /**
     * 取 {@code databaseMetaData.getCatalogTerm} 的返回值作为本次调用结果.
     */
    @Override
    public final String getCatalogTerm() throws SQLException {
        return databaseMetaData.getCatalogTerm();
    }
    
    /**
     * 取 {@code databaseMetaData.isCatalogAtStart} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean isCatalogAtStart() throws SQLException {
        return databaseMetaData.isCatalogAtStart();
    }
    
    /**
     * 取 {@code databaseMetaData.getCatalogSeparator} 的返回值作为本次调用结果.
     */
    @Override
    public final String getCatalogSeparator() throws SQLException {
        return databaseMetaData.getCatalogSeparator();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSchemasInDataManipulation} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSchemasInDataManipulation() throws SQLException {
        return databaseMetaData.supportsSchemasInDataManipulation();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSchemasInProcedureCalls} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSchemasInProcedureCalls() throws SQLException {
        return databaseMetaData.supportsSchemasInProcedureCalls();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSchemasInTableDefinitions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSchemasInTableDefinitions() throws SQLException {
        return databaseMetaData.supportsSchemasInTableDefinitions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSchemasInIndexDefinitions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSchemasInIndexDefinitions() throws SQLException {
        return databaseMetaData.supportsSchemasInIndexDefinitions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSchemasInPrivilegeDefinitions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSchemasInPrivilegeDefinitions() throws SQLException {
        return databaseMetaData.supportsSchemasInPrivilegeDefinitions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsCatalogsInDataManipulation} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsCatalogsInDataManipulation() throws SQLException {
        return databaseMetaData.supportsCatalogsInDataManipulation();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsCatalogsInProcedureCalls} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsCatalogsInProcedureCalls() throws SQLException {
        return databaseMetaData.supportsCatalogsInProcedureCalls();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsCatalogsInTableDefinitions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsCatalogsInTableDefinitions() throws SQLException {
        return databaseMetaData.supportsCatalogsInTableDefinitions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsCatalogsInIndexDefinitions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsCatalogsInIndexDefinitions() throws SQLException {
        return databaseMetaData.supportsCatalogsInIndexDefinitions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsCatalogsInPrivilegeDefinitions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsCatalogsInPrivilegeDefinitions() throws SQLException {
        return databaseMetaData.supportsCatalogsInPrivilegeDefinitions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsPositionedDelete} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsPositionedDelete() throws SQLException {
        return databaseMetaData.supportsPositionedDelete();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsPositionedUpdate} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsPositionedUpdate() throws SQLException {
        return databaseMetaData.supportsPositionedUpdate();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSelectForUpdate} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSelectForUpdate() throws SQLException {
        return databaseMetaData.supportsSelectForUpdate();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsStoredProcedures} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsStoredProcedures() throws SQLException {
        return databaseMetaData.supportsStoredProcedures();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSubqueriesInComparisons} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSubqueriesInComparisons() throws SQLException {
        return databaseMetaData.supportsSubqueriesInComparisons();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSubqueriesInExists} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSubqueriesInExists() throws SQLException {
        return databaseMetaData.supportsSubqueriesInExists();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSubqueriesInIns} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSubqueriesInIns() throws SQLException {
        return databaseMetaData.supportsSubqueriesInIns();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSubqueriesInQuantifieds} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSubqueriesInQuantifieds() throws SQLException {
        return databaseMetaData.supportsSubqueriesInQuantifieds();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsCorrelatedSubqueries} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsCorrelatedSubqueries() throws SQLException {
        return databaseMetaData.supportsCorrelatedSubqueries();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsUnion} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsUnion() throws SQLException {
        return databaseMetaData.supportsUnion();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsUnionAll} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsUnionAll() throws SQLException {
        return databaseMetaData.supportsUnionAll();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsOpenCursorsAcrossCommit} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsOpenCursorsAcrossCommit() throws SQLException {
        return databaseMetaData.supportsOpenCursorsAcrossCommit();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsOpenCursorsAcrossRollback} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsOpenCursorsAcrossRollback() throws SQLException {
        return databaseMetaData.supportsOpenCursorsAcrossRollback();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsOpenStatementsAcrossCommit} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsOpenStatementsAcrossCommit() throws SQLException {
        return databaseMetaData.supportsOpenStatementsAcrossCommit();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsOpenStatementsAcrossRollback} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsOpenStatementsAcrossRollback() throws SQLException {
        return databaseMetaData.supportsOpenStatementsAcrossRollback();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxBinaryLiteralLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxBinaryLiteralLength() throws SQLException {
        return databaseMetaData.getMaxBinaryLiteralLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxCharLiteralLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxCharLiteralLength() throws SQLException {
        return databaseMetaData.getMaxCharLiteralLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxColumnNameLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxColumnNameLength() throws SQLException {
        return databaseMetaData.getMaxColumnNameLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxColumnsInGroupBy} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxColumnsInGroupBy() throws SQLException {
        return databaseMetaData.getMaxColumnsInGroupBy();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxColumnsInIndex} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxColumnsInIndex() throws SQLException {
        return databaseMetaData.getMaxColumnsInIndex();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxColumnsInOrderBy} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxColumnsInOrderBy() throws SQLException {
        return databaseMetaData.getMaxColumnsInOrderBy();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxColumnsInSelect} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxColumnsInSelect() throws SQLException {
        return databaseMetaData.getMaxColumnsInSelect();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxColumnsInTable} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxColumnsInTable() throws SQLException {
        return databaseMetaData.getMaxColumnsInTable();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxConnections} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxConnections() throws SQLException {
        return databaseMetaData.getMaxConnections();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxCursorNameLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxCursorNameLength() throws SQLException {
        return databaseMetaData.getMaxCursorNameLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxIndexLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxIndexLength() throws SQLException {
        return databaseMetaData.getMaxIndexLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxSchemaNameLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxSchemaNameLength() throws SQLException {
        return databaseMetaData.getMaxSchemaNameLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxProcedureNameLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxProcedureNameLength() throws SQLException {
        return databaseMetaData.getMaxProcedureNameLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxCatalogNameLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxCatalogNameLength() throws SQLException {
        return databaseMetaData.getMaxCatalogNameLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxRowSize} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxRowSize() throws SQLException {
        return databaseMetaData.getMaxRowSize();
    }
    
    /**
     * 取 {@code databaseMetaData.doesMaxRowSizeIncludeBlobs} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean doesMaxRowSizeIncludeBlobs() throws SQLException {
        return databaseMetaData.doesMaxRowSizeIncludeBlobs();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxStatementLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxStatementLength() throws SQLException {
        return databaseMetaData.getMaxStatementLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxStatements} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxStatements() throws SQLException {
        return databaseMetaData.getMaxStatements();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxTableNameLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxTableNameLength() throws SQLException {
        return databaseMetaData.getMaxTableNameLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxTablesInSelect} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxTablesInSelect() throws SQLException {
        return databaseMetaData.getMaxTablesInSelect();
    }
    
    /**
     * 取 {@code databaseMetaData.getMaxUserNameLength} 的返回值作为本次调用结果.
     */
    @Override
    public final int getMaxUserNameLength() throws SQLException {
        return databaseMetaData.getMaxUserNameLength();
    }
    
    /**
     * 取 {@code databaseMetaData.getDefaultTransactionIsolation} 的返回值作为本次调用结果.
     */
    @Override
    public final int getDefaultTransactionIsolation() throws SQLException {
        return databaseMetaData.getDefaultTransactionIsolation();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsTransactions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsTransactions() throws SQLException {
        return databaseMetaData.supportsTransactions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsDataDefinitionAndDataManipulationTransactions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsDataDefinitionAndDataManipulationTransactions() throws SQLException {
        return databaseMetaData.supportsDataDefinitionAndDataManipulationTransactions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsDataManipulationTransactionsOnly} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsDataManipulationTransactionsOnly() throws SQLException {
        return databaseMetaData.supportsDataManipulationTransactionsOnly();
    }
    
    /**
     * 取 {@code databaseMetaData.dataDefinitionCausesTransactionCommit} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean dataDefinitionCausesTransactionCommit() throws SQLException {
        return databaseMetaData.dataDefinitionCausesTransactionCommit();
    }
    
    /**
     * 取 {@code databaseMetaData.dataDefinitionIgnoredInTransactions} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean dataDefinitionIgnoredInTransactions() throws SQLException {
        return databaseMetaData.dataDefinitionIgnoredInTransactions();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsBatchUpdates} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsBatchUpdates() throws SQLException {
        return databaseMetaData.supportsBatchUpdates();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsSavepoints} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsSavepoints() throws SQLException {
        return databaseMetaData.supportsSavepoints();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsNamedParameters} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsNamedParameters() throws SQLException {
        return databaseMetaData.supportsNamedParameters();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsMultipleOpenResults} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsMultipleOpenResults() throws SQLException {
        return databaseMetaData.supportsMultipleOpenResults();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsGetGeneratedKeys} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsGetGeneratedKeys() throws SQLException {
        return databaseMetaData.supportsGetGeneratedKeys();
    }
    
    /**
     * 取 {@code databaseMetaData.getResultSetHoldability} 的返回值作为本次调用结果.
     */
    @Override
    public final int getResultSetHoldability() throws SQLException {
        return databaseMetaData.getResultSetHoldability();
    }
    
    /**
     * 取 {@code databaseMetaData.getSQLStateType} 的返回值作为本次调用结果.
     */
    @Override
    public final int getSQLStateType() throws SQLException {
        return databaseMetaData.getSQLStateType();
    }
    
    /**
     * 取 {@code databaseMetaData.locatorsUpdateCopy} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean locatorsUpdateCopy() throws SQLException {
        return databaseMetaData.locatorsUpdateCopy();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsStatementPooling} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsStatementPooling() throws SQLException {
        return databaseMetaData.supportsStatementPooling();
    }
    
    /**
     * 取 {@code databaseMetaData.supportsStoredFunctionsUsingCallSyntax} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsStoredFunctionsUsingCallSyntax() throws SQLException {
        return databaseMetaData.supportsStoredFunctionsUsingCallSyntax();
    }
    
    /**
     * 取 {@code databaseMetaData.autoCommitFailureClosesAllResultSets} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean autoCommitFailureClosesAllResultSets() throws SQLException {
        return databaseMetaData.autoCommitFailureClosesAllResultSets();
    }
    
    /**
     * 取 {@code databaseMetaData.getRowIdLifetime} 的返回值作为本次调用结果.
     */
    @Override
    public final RowIdLifetime getRowIdLifetime() throws SQLException {
        return databaseMetaData.getRowIdLifetime();
    }
    
    /**
     * 取 {@code databaseMetaData.generatedKeyAlwaysReturned} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean generatedKeyAlwaysReturned() throws SQLException {
        return databaseMetaData.generatedKeyAlwaysReturned();
    }
    
    /**
     * 取 {@code databaseMetaData.ownInsertsAreVisible} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean ownInsertsAreVisible(final int type) throws SQLException {
        return databaseMetaData.ownInsertsAreVisible(type);
    }
    
    /**
     * 取 {@code databaseMetaData.ownUpdatesAreVisible} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean ownUpdatesAreVisible(final int type) throws SQLException {
        return databaseMetaData.ownUpdatesAreVisible(type);
    }
    
    /**
     * 取 {@code databaseMetaData.ownDeletesAreVisible} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean ownDeletesAreVisible(final int type) throws SQLException {
        return databaseMetaData.ownDeletesAreVisible(type);
    }
    
    /**
     * 取 {@code databaseMetaData.othersInsertsAreVisible} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean othersInsertsAreVisible(final int type) throws SQLException {
        return databaseMetaData.othersInsertsAreVisible(type);
    }
    
    /**
     * 取 {@code databaseMetaData.othersUpdatesAreVisible} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean othersUpdatesAreVisible(final int type) throws SQLException {
        return databaseMetaData.othersUpdatesAreVisible(type);
    }
    
    /**
     * 取 {@code databaseMetaData.othersDeletesAreVisible} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean othersDeletesAreVisible(final int type) throws SQLException {
        return databaseMetaData.othersDeletesAreVisible(type);
    }
    
    /**
     * 取 {@code databaseMetaData.insertsAreDetected} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean insertsAreDetected(final int type) throws SQLException {
        return databaseMetaData.insertsAreDetected(type);
    }
    
    /**
     * 取 {@code databaseMetaData.updatesAreDetected} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean updatesAreDetected(final int type) throws SQLException {
        return databaseMetaData.updatesAreDetected(type);
    }
    
    /**
     * 取 {@code databaseMetaData.deletesAreDetected} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean deletesAreDetected(final int type) throws SQLException {
        return databaseMetaData.deletesAreDetected(type);
    }
    
    /**
     * 取 {@code databaseMetaData.supportsResultSetType} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsResultSetType(final int type) throws SQLException {
        return databaseMetaData.supportsResultSetType(type);
    }
    
    /**
     * 取 {@code databaseMetaData.supportsResultSetConcurrency} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsResultSetConcurrency(final int type, final int concurrency) throws SQLException {
        return databaseMetaData.supportsResultSetConcurrency(type, concurrency);
    }
    
    /**
     * 取 {@code databaseMetaData.supportsResultSetHoldability} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsResultSetHoldability(final int holdability) throws SQLException {
        return databaseMetaData.supportsResultSetHoldability(holdability);
    }
    
    /**
     * 取 {@code databaseMetaData.supportsTransactionIsolationLevel} 的返回值作为本次调用结果.
     */
    @Override
    public final boolean supportsTransactionIsolationLevel(final int level) throws SQLException {
        return databaseMetaData.supportsTransactionIsolationLevel(level);
    }
}
