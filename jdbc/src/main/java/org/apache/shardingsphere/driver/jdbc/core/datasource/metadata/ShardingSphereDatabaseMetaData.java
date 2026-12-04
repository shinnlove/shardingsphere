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

package org.apache.shardingsphere.driver.jdbc.core.datasource.metadata;

import com.google.common.base.Strings;
import org.apache.shardingsphere.database.connector.core.jdbcurl.parser.ConnectionProperties;
import org.apache.shardingsphere.driver.jdbc.adapter.AdaptedDatabaseMetaData;
import org.apache.shardingsphere.driver.jdbc.core.connection.ShardingSphereConnection;
import org.apache.shardingsphere.driver.jdbc.core.resultset.DatabaseMetaDataResultSet;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

/**
 * 由 {@link ShardingSphereConnection#getMetaData} 构造。调用方可通过 {@link AdaptedDatabaseMetaData} 的契约使用该实现。
 * ShardingSphere database meta data.
 */
public final class ShardingSphereDatabaseMetaData extends AdaptedDatabaseMetaData {
    
    private final ShardingSphereConnection connection;
    
    private final Collection<ShardingSphereRule> rules;
    
    private String currentPhysicalDataSourceName;
    
    private Connection currentPhysicalConnection;
    
    private DatabaseMetaData currentDatabaseMetaData;
    
    public ShardingSphereDatabaseMetaData(final ShardingSphereConnection connection) throws SQLException {
        super(connection.getDatabaseConnectionManager().getRandomConnection().getMetaData());
        this.connection = connection;
        rules = connection.getContextManager().getDatabase(connection.getCurrentDatabaseName()).getRuleMetaData().getRules();
    }
    
    /**
     * 取得连接.
     */
    @Override
    public Connection getConnection() throws SQLException {
        if (null == currentPhysicalConnection) {
            currentPhysicalConnection = connection.getDatabaseConnectionManager().getRandomConnection();
        }
        return currentPhysicalConnection;
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getSuperTypes(final String catalog, final String schemaPattern, final String typeNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getSuperTypes(getActualCatalog(catalog), getActualSchema(schemaPattern), typeNamePattern));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getSuperTables(final String catalog, final String schemaPattern, final String tableNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getSuperTables(getActualCatalog(catalog), getActualSchema(schemaPattern), getActualTableNamePattern(tableNamePattern)));
    }
    
    /**
     * 取得属性集合.
     */
    @Override
    public ResultSet getAttributes(final String catalog, final String schemaPattern, final String typeNamePattern, final String attributeNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getAttributes(getActualCatalog(catalog), getActualSchema(schemaPattern), typeNamePattern, attributeNamePattern));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getProcedures(final String catalog, final String schemaPattern, final String procedureNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getProcedures(getActualCatalog(catalog), getActualSchema(schemaPattern), procedureNamePattern));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getProcedureColumns(final String catalog, final String schemaPattern, final String procedureNamePattern, final String columnNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getProcedureColumns(getActualCatalog(catalog), getActualSchema(schemaPattern), procedureNamePattern, columnNamePattern));
    }
    
    /**
     * 取得表集合.
     */
    @Override
    public ResultSet getTables(final String catalog, final String schemaPattern, final String tableNamePattern, final String[] types) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getTables(getActualCatalog(catalog), getActualSchema(schemaPattern), getActualTableNamePattern(tableNamePattern), types));
    }
    
    /**
     * 取得Schema集合.
     */
    @Override
    public ResultSet getSchemas() throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getSchemas());
    }
    
    /**
     * 取得Schema集合.
     */
    @Override
    public ResultSet getSchemas(final String catalog, final String schemaPattern) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getSchemas(getActualCatalog(catalog), getActualSchema(schemaPattern)));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getCatalogs() throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getCatalogs());
    }
    
    /**
     * 取得表类型集合.
     */
    @Override
    public ResultSet getTableTypes() throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getTableTypes());
    }
    
    /**
     * 取得各列.
     */
    @Override
    public ResultSet getColumns(final String catalog, final String schemaPattern, final String tableNamePattern, final String columnNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(
                getDatabaseMetaData().getColumns(getActualCatalog(catalog), getActualSchema(schemaPattern), getActualTableNamePattern(tableNamePattern), columnNamePattern));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getColumnPrivileges(final String catalog, final String schema, final String table, final String columnNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(
                getDatabaseMetaData().getColumnPrivileges(getActualCatalog(catalog), getActualSchema(schema), getActualTable(getActualCatalog(catalog), table), columnNamePattern));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getTablePrivileges(final String catalog, final String schemaPattern, final String tableNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getTablePrivileges(getActualCatalog(catalog), getActualSchema(schemaPattern), getActualTableNamePattern(tableNamePattern)));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getBestRowIdentifier(final String catalog, final String schema, final String table, final int scope, final boolean nullable) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getBestRowIdentifier(getActualCatalog(catalog), getActualSchema(schema),
                getActualTable(getActualCatalog(catalog), table), scope, nullable));
    }
    
    /**
     * 取得版本各列.
     */
    @Override
    public ResultSet getVersionColumns(final String catalog, final String schema, final String table) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getVersionColumns(getActualCatalog(catalog), getActualSchema(schema), getActualTable(getActualCatalog(catalog), table)));
    }
    
    /**
     * 取得主键键集合.
     */
    @Override
    public ResultSet getPrimaryKeys(final String catalog, final String schema, final String table) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getPrimaryKeys(getActualCatalog(catalog), getActualSchema(schema), getActualTable(getActualCatalog(catalog), table)));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getImportedKeys(final String catalog, final String schema, final String table) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getImportedKeys(getActualCatalog(catalog), getActualSchema(schema), getActualTable(getActualCatalog(catalog), table)));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getExportedKeys(final String catalog, final String schema, final String table) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getExportedKeys(getActualCatalog(catalog), getActualSchema(schema), getActualTable(getActualCatalog(catalog), table)));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getCrossReference(final String parentCatalog,
                                       final String parentSchema, final String parentTable, final String foreignCatalog, final String foreignSchema, final String foreignTable) throws SQLException {
        return createDatabaseMetaDataResultSet(
                getDatabaseMetaData().getCrossReference(getActualCatalog(parentCatalog), getActualSchema(parentSchema), parentTable, foreignCatalog, foreignSchema, foreignTable));
    }
    
    /**
     * 取得类型信息.
     */
    @Override
    public ResultSet getTypeInfo() throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getTypeInfo());
    }
    
    /**
     * 取得索引信息.
     */
    @Override
    public ResultSet getIndexInfo(final String catalog, final String schema, final String table, final boolean unique, final boolean approximate) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getIndexInfo(getActualCatalog(catalog), getActualSchema(schema),
                getActualTable(getActualCatalog(catalog), table), unique, approximate));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getUDTs(final String catalog, final String schemaPattern, final String typeNamePattern, final int[] types) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getUDTs(getActualCatalog(catalog), getActualSchema(schemaPattern), typeNamePattern, types));
    }
    
    /**
     * 取得客户端信息属性集合.
     */
    @Override
    public ResultSet getClientInfoProperties() throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getClientInfoProperties());
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getFunctions(final String catalog, final String schemaPattern, final String functionNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getFunctions(getActualCatalog(catalog), getActualSchema(schemaPattern), functionNamePattern));
    }
    
    /**
     * 取得函数各列.
     */
    @Override
    public ResultSet getFunctionColumns(final String catalog, final String schemaPattern, final String functionNamePattern, final String columnNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(getDatabaseMetaData().getFunctionColumns(getActualCatalog(catalog), getActualSchema(schemaPattern), functionNamePattern, columnNamePattern));
    }
    
    /**
     * 实现中调用 {@code createDatabaseMetaDataResultSet}.
     */
    @Override
    public ResultSet getPseudoColumns(final String catalog, final String schemaPattern, final String tableNamePattern, final String columnNamePattern) throws SQLException {
        return createDatabaseMetaDataResultSet(
                getDatabaseMetaData().getPseudoColumns(getActualCatalog(catalog), getActualSchema(schemaPattern), getActualTableNamePattern(tableNamePattern), columnNamePattern));
    }
    
    /**
     * 取得实际表名匹配模式.
     *
     * @param tableNamePattern 表名匹配模式
     * @return 实际表名匹配模式
     */
    private String getActualTableNamePattern(final String tableNamePattern) {
        return null == tableNamePattern
                ? null
                : findDataNodeRuleAttribute().filter(optional -> optional.findFirstActualTable(tableNamePattern).isPresent()).map(optional -> "%" + tableNamePattern + "%").orElse(tableNamePattern);
    }
    
    /**
     * 取得实际表.
     *
     * @param catalog catalog
     * @param table 表
     * @return 实际表
     */
    private String getActualTable(final String catalog, final String table) {
        return null == table ? null : findDataNodeRuleAttribute().map(each -> findActualTable(each, catalog, table).orElse(table)).orElse(table);
    }
    
    /**
     * 查找实际表.
     *
     * @param ruleAttribute 规则属性
     * @param catalog catalog
     * @param table 表
     * @return 本次调用返回的 {@code Optional<String>}
     */
    private Optional<String> findActualTable(final DataNodeRuleAttribute ruleAttribute, final String catalog, final String table) {
        return Strings.isNullOrEmpty(catalog) ? ruleAttribute.findFirstActualTable(table) : ruleAttribute.findActualTableByCatalog(catalog, table);
    }
    
    /**
     * 查找实际数据节点规则属性.
     *
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<DataNodeRuleAttribute> findDataNodeRuleAttribute() {
        for (ShardingSphereRule each : rules) {
            Optional<DataNodeRuleAttribute> ruleAttribute = each.getAttributes().findAttribute(DataNodeRuleAttribute.class);
            if (ruleAttribute.isPresent()) {
                return ruleAttribute;
            }
        }
        return Optional.empty();
    }
    
    /**
     * 创建 {@link DatabaseMetaDataResultSet} 作为返回值.
     *
     * @param resultSet JDBC 结果集
     * @return JDBC 结果集
     * @throws SQLException 处理过程中抛出此异常
     */
    private ResultSet createDatabaseMetaDataResultSet(final ResultSet resultSet) throws SQLException {
        return new DatabaseMetaDataResultSet(resultSet, rules);
    }
    
    /**
     * {@code catalog}为空时返回 {@code null}.
     *
     * @param catalog catalog
     * @return {@code String} 类型的结果
     */
    private String getActualCatalog(final String catalog) {
        if (null == catalog) {
            return null;
        }
        // TODO consider get actual catalog by logic catalog rather than random physical datasource's catalog.
        ConnectionProperties connectionProps = connection.getContextManager().getStorageUnits(connection.getCurrentDatabaseName()).get(getDataSourceName()).getConnectionProperties();
        return connectionProps.getCatalog();
    }
    
    /**
     * Schema为空时返回 {@code null}.
     *
     * @param schema Schema
     * @return 实际Schema
     */
    private String getActualSchema(final String schema) {
        if (null == schema) {
            return null;
        }
        // TODO consider get actual schema by logic catalog rather than random physical datasource's schema.
        ConnectionProperties connectionProps = connection.getContextManager().getStorageUnits(connection.getCurrentDatabaseName()).get(getDataSourceName()).getConnectionProperties();
        return Optional.ofNullable(connectionProps.getSchema()).map(String::toUpperCase).orElse(null);
    }
    
    /**
     * 取得数据源名.
     *
     * @return 数据源名
     */
    private String getDataSourceName() {
        if (null == currentPhysicalDataSourceName) {
            currentPhysicalDataSourceName = connection.getDatabaseConnectionManager().getRandomPhysicalDataSourceName();
        }
        return currentPhysicalDataSourceName;
    }
    
    /**
     * 取得数据库元数据.
     *
     * @return 数据库元数据
     * @throws SQLException 处理过程中抛出此异常
     */
    private DatabaseMetaData getDatabaseMetaData() throws SQLException {
        if (null == currentDatabaseMetaData) {
            currentDatabaseMetaData = getConnection().getMetaData();
        }
        return currentDatabaseMetaData;
    }
}
