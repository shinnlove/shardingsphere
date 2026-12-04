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

package org.apache.shardingsphere.single.distsql.handler.update;

import lombok.Setter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierCasePolicy;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierNormalizeEngine;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.database.exception.core.exception.syntax.table.TableExistsException;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.type.DatabaseRuleCreateExecutor;
import org.apache.shardingsphere.infra.database.DatabaseTypeEngine;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.metadata.TableNotFoundException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.datanode.InvalidDataNodeFormatException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.resource.storageunit.EmptyStorageUnitException;
import org.apache.shardingsphere.infra.exception.kernel.metadata.resource.storageunit.InvalidStorageUnitStatusException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.resource.PhysicalDataSourceAggregator;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.single.config.SingleRuleConfiguration;
import org.apache.shardingsphere.single.constant.SingleTableConstants;
import org.apache.shardingsphere.single.datanode.SingleTableDataNodeLoader;
import org.apache.shardingsphere.single.distsql.segment.SingleTableSegment;
import org.apache.shardingsphere.single.distsql.statement.rdl.LoadSingleTableStatement;
import org.apache.shardingsphere.single.rule.SingleRule;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

/**
 * 执行与 {@link LoadSingleTableStatement} 对应的 DistSQL 更新操作。通过 {@link org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor} 的 SPI 描述文件注册。
 * Load single table statement executor.
 */
@Setter
public final class LoadSingleTableExecutor implements DatabaseRuleCreateExecutor<LoadSingleTableStatement, SingleRule, SingleRuleConfiguration> {
    
    private ShardingSphereDatabase database;
    
    private SingleRule rule;
    
    /**
     * 执行更新前的规则约束检查.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor#checkBeforeUpdate
     */
    @Override
    public void checkBeforeUpdate(final LoadSingleTableStatement sqlStatement) {
        Collection<String> storageUnitNames = getStorageUnitNames(sqlStatement);
        if (!storageUnitNames.isEmpty()) {
            ShardingSpherePreconditions.checkNotEmpty(database.getResourceMetaData().getStorageUnits(), () -> new EmptyStorageUnitException(database.getName()));
            database.checkStorageUnitsExisted(storageUnitNames);
        }
        String defaultSchemaName = database.getDefaultSchemaName();
        DialectDatabaseMetaData dialectDatabaseMetaData = new DatabaseTypeRegistry(database.getProtocolType()).getDialectDatabaseMetaData();
        boolean isSchemaAvailable = dialectDatabaseMetaData.getSchemaOption().isSchemaAvailable();
        checkShouldNotExistLogicTables(sqlStatement, defaultSchemaName, isSchemaAvailable);
        if (!storageUnitNames.isEmpty()) {
            boolean isSchemaWildcard = !isSchemaAvailable && dialectDatabaseMetaData.getSchemaOption().getDefaultSchema().isPresent();
            checkShouldExistActualTables(sqlStatement, storageUnitNames, defaultSchemaName, isSchemaWildcard);
        }
    }
    
    /**
     * 取得存储单元名称集合.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 存储单元名称集合
     */
    private Collection<String> getStorageUnitNames(final LoadSingleTableStatement sqlStatement) {
        return sqlStatement.getTables().stream().map(SingleTableSegment::getStorageUnitName).filter(each -> !SingleTableConstants.ASTERISK.equals(each)).collect(Collectors.toSet());
    }
    
    /**
     * 校验失败的分支使用 {@code TableExistsException} 说明失败原因.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param defaultSchemaName 默认Schema 名称
     * @param isSchemaAvailable is schema available
     */
    private void checkShouldNotExistLogicTables(final LoadSingleTableStatement sqlStatement, final String defaultSchemaName, final boolean isSchemaAvailable) {
        Collection<SingleTableSegment> tableSegments = sqlStatement.getTables();
        ShardingSphereSchema schema = database.getSchema(defaultSchemaName);
        for (SingleTableSegment each : tableSegments) {
            checkTableNodeFormat(isSchemaAvailable, each);
            if (!SingleTableConstants.ASTERISK.equals(each.getTableName())) {
                ShardingSpherePreconditions.checkState(!schema.containsTable(each.getTableName()), () -> new TableExistsException(each.getTableName()));
            }
        }
    }
    
    /**
     * 检查表节点格式.
     *
     * @param isSchemaAvailable is schema available
     * @param singleTableSegment single table segment
     */
    private void checkTableNodeFormat(final boolean isSchemaAvailable, final SingleTableSegment singleTableSegment) {
        if (SingleTableConstants.ALL_TABLES.equals(singleTableSegment.toString()) || SingleTableConstants.ALL_SCHEMA_TABLES.equals(singleTableSegment.toString())) {
            return;
        }
        if (isSchemaAvailable) {
            ShardingSpherePreconditions.checkState(singleTableSegment.getSchemaName().isPresent(),
                    () -> new InvalidDataNodeFormatException(singleTableSegment.toString(), "Current database is schema required, please use format `db.schema.table`"));
        } else {
            ShardingSpherePreconditions.checkState(!singleTableSegment.getSchemaName().isPresent(),
                    () -> new InvalidDataNodeFormatException(singleTableSegment.toString(), "Current database does not support schema, please use format `db.table`"));
        }
    }
    
    /**
     * 上层入口见 {@link #checkBeforeUpdate}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @param storageUnitNames 存储单元名称集合
     * @param defaultSchemaName 默认Schema 名称
     * @param isSchemaWildcard is schema wildcard
     */
    private void checkShouldExistActualTables(final LoadSingleTableStatement sqlStatement, final Collection<String> storageUnitNames, final String defaultSchemaName,
                                              final boolean isSchemaWildcard) {
        Map<String, DataSource> dataSourceMap = database.getResourceMetaData().getStorageUnits().entrySet()
                .stream().collect(Collectors.toMap(Entry::getKey, entry -> entry.getValue().getDataSource()));
        Map<String, DataSource> aggregatedDataSourceMap = PhysicalDataSourceAggregator.getAggregatedDataSources(dataSourceMap, database.getRuleMetaData().getRules());
        Collection<String> invalidDataSources = storageUnitNames.stream().filter(each -> !aggregatedDataSourceMap.containsKey(each)).collect(Collectors.toList());
        ShardingSpherePreconditions.checkState(invalidDataSources.isEmpty(), () -> new InvalidStorageUnitStatusException(String.format("`%s` is invalid, please use `%s`",
                String.join(",", invalidDataSources), String.join(",", aggregatedDataSourceMap.keySet()))));
        Map<String, DatabaseType> storageUnitDatabaseTypes = getStorageUnitDatabaseTypes(storageUnitNames, aggregatedDataSourceMap);
        Map<String, Map<String, Collection<String>>> actualTableNodes = getActualTableNodes(storageUnitNames, aggregatedDataSourceMap, storageUnitDatabaseTypes);
        Map<String, IdentifierCasePolicy> schemaPolicies = new LinkedHashMap<>(actualTableNodes.size());
        for (SingleTableSegment each : sqlStatement.getTables()) {
            String tableName = each.getTableName();
            if (!SingleTableConstants.ASTERISK.equals(tableName)) {
                String storageUnitName = each.getStorageUnitName();
                ShardingSpherePreconditions.checkState(actualTableNodes.containsKey(storageUnitName),
                        () -> new TableNotFoundException(tableName, storageUnitName));
                DatabaseType storageUnitDatabaseType = storageUnitDatabaseTypes.get(storageUnitName);
                Map<String, Collection<String>> schemaTableNames = actualTableNodes.get(storageUnitName);
                boolean tableExists = each.getSchemaName().map(schemaName -> schemaTableNames.getOrDefault(schemaName, Collections.emptySet()).contains(tableName))
                        .orElseGet(() -> isSchemaWildcard
                                ? schemaTableNames.values().stream().anyMatch(tableNames -> tableNames.contains(tableName))
                                : getDefaultSchemaTableNames(schemaTableNames, defaultSchemaName, storageUnitName, storageUnitDatabaseType,
                                        aggregatedDataSourceMap.get(storageUnitName), schemaPolicies).contains(tableName));
                ShardingSpherePreconditions.checkState(tableExists, () -> new TableNotFoundException(tableName, storageUnitName));
            }
        }
    }
    
    /**
     * 取得默认Schema参与语句的表名集合.
     *
     * @param schemaTableNames Schema参与语句的表名集合
     * @param schemaName Schema 名称
     * @param storageUnitName 存储单元名称
     * @param storageUnitDatabaseType 存储单元数据库方言类型
     * @param dataSource 数据源
     * @param schemaPolicies schema policies
     * @return 默认Schema参与语句的表名集合
     */
    private Collection<String> getDefaultSchemaTableNames(final Map<String, Collection<String>> schemaTableNames, final String schemaName, final String storageUnitName,
                                                          final DatabaseType storageUnitDatabaseType, final DataSource dataSource,
                                                          final Map<String, IdentifierCasePolicy> schemaPolicies) {
        if (isSameDatabaseType(database.getProtocolType(), storageUnitDatabaseType)) {
            return schemaTableNames.getOrDefault(schemaName, Collections.emptySet());
        }
        IdentifierCasePolicy schemaPolicy =
                schemaPolicies.computeIfAbsent(storageUnitName, ignored -> IdentifierNormalizeEngine.resolvePolicy(storageUnitDatabaseType, dataSource, IdentifierScope.SCHEMA));
        return IdentifierNormalizeEngine.findMatchedIdentifier(schemaTableNames.keySet(), schemaPolicy, schemaName).map(schemaTableNames::get).orElseGet(Collections::emptySet);
    }
    
    /**
     * 取得实际表节点集合.
     *
     * @param storageUnitNames 存储单元名称集合
     * @param aggregatedDataSourceMap aggregated data source map
     * @param storageUnitDatabaseTypes 存储单元数据库类型集合
     * @return 实际表节点集合
     */
    private Map<String, Map<String, Collection<String>>> getActualTableNodes(final Collection<String> storageUnitNames, final Map<String, DataSource> aggregatedDataSourceMap,
                                                                             final Map<String, DatabaseType> storageUnitDatabaseTypes) {
        Map<String, Map<String, Collection<String>>> result = new LinkedHashMap<>(storageUnitNames.size(), 1F);
        for (String each : storageUnitNames) {
            DataSource dataSource = aggregatedDataSourceMap.get(each);
            Map<String, Collection<String>> schemaTableNames = SingleTableDataNodeLoader.loadSchemaTableNames(database.getName(), storageUnitDatabaseTypes.get(each),
                    dataSource, each, Collections.emptySet(), Collections.emptySet());
            if (!schemaTableNames.isEmpty()) {
                result.put(each, schemaTableNames);
            }
        }
        return result;
    }
    
    /**
     * 取得存储单元数据库类型集合.
     *
     * @param storageUnitNames 存储单元名称集合
     * @param aggregatedDataSourceMap aggregated data source map
     * @return 存储单元数据库类型集合
     */
    private Map<String, DatabaseType> getStorageUnitDatabaseTypes(final Collection<String> storageUnitNames, final Map<String, DataSource> aggregatedDataSourceMap) {
        Map<String, DatabaseType> result = new LinkedHashMap<>(storageUnitNames.size(), 1F);
        for (String each : storageUnitNames) {
            result.put(each, DatabaseTypeEngine.getStorageType(aggregatedDataSourceMap.get(each)));
        }
        return result;
    }
    
    private boolean isSameDatabaseType(final DatabaseType protocolType, final DatabaseType storageUnitDatabaseType) {
        return protocolType.getType().equalsIgnoreCase(storageUnitDatabaseType.getType());
    }
    
    /**
     * 处理 {@code buildToBeCreatedRuleConfiguration} 时使用 {@link SingleRuleConfiguration}.
     *
     * @see DatabaseRuleCreateExecutor#buildToBeCreatedRuleConfiguration
     */
    @Override
    public SingleRuleConfiguration buildToBeCreatedRuleConfiguration(final LoadSingleTableStatement sqlStatement) {
        SingleRuleConfiguration result = new SingleRuleConfiguration();
        if (null != rule) {
            result.getTables().addAll(rule.getConfiguration().getTables());
        }
        result.getTables().addAll(getRequiredTables(sqlStatement));
        return result;
    }
    
    /**
     * 取得必需表集合.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 必需表集合
     */
    private Collection<String> getRequiredTables(final LoadSingleTableStatement sqlStatement) {
        if (null != rule) {
            return sqlStatement.getTables().stream().map(SingleTableSegment::toString).filter(each -> !rule.getConfiguration().getTables().contains(each)).collect(Collectors.toSet());
        }
        return sqlStatement.getTables().stream().map(SingleTableSegment::toString).collect(Collectors.toSet());
    }
    
    /**
     * 适用的规则类型为 {@code SingleRule.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<SingleRule> getRuleClass() {
        return SingleRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code LoadSingleTableStatement.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor#getType
     */
    @Override
    public Class<LoadSingleTableStatement> getType() {
        return LoadSingleTableStatement.class;
    }
}
