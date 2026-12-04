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

package org.apache.shardingsphere.single.rule;

import com.cedarsoftware.util.CaseInsensitiveSet;
import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.resource.PhysicalDataSourceAggregator;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.metadata.database.schema.QualifiedTable;
import org.apache.shardingsphere.infra.metadata.database.schema.util.IndexMetaDataUtils;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContext;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.attribute.RuleAttributes;
import org.apache.shardingsphere.infra.rule.attribute.datasource.aggregate.AggregatedDataSourceRuleAttribute;
import org.apache.shardingsphere.infra.rule.scope.DatabaseRule;
import org.apache.shardingsphere.single.config.SingleRuleConfiguration;
import org.apache.shardingsphere.single.constant.SingleOrder;
import org.apache.shardingsphere.single.datanode.SingleTableDataNodeLoader;
import org.apache.shardingsphere.single.rule.attribute.SingleDataNodeRuleAttribute;
import org.apache.shardingsphere.single.rule.attribute.SingleExportableRuleAttribute;
import org.apache.shardingsphere.single.rule.attribute.SingleMutableDataNodeRuleAttribute;
import org.apache.shardingsphere.single.rule.attribute.SingleTableMapperRuleAttribute;
import org.apache.shardingsphere.single.rule.attribute.SingleUnregisterStorageUnitRuleAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.IndexSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 由 {@link org.apache.shardingsphere.single.rule.builder.SingleRuleBuilder#build} 构造。调用方可通过 {@link DatabaseRule} 的契约使用该实现。
 * Single rule.
 */
public final class SingleRule implements DatabaseRule {
    
    @Getter
    private final SingleRuleConfiguration configuration;
    
    private final String defaultDataSource;
    
    @Getter
    private final Collection<String> dataSourceNames;
    
    @Getter
    private final Map<String, Collection<DataNode>> singleTableDataNodes;
    
    private final DatabaseType protocolType;
    
    private final SingleMutableDataNodeRuleAttribute mutableDataNodeRuleAttribute;
    
    @Getter
    private final RuleAttributes attributes;
    
    /**
     * 初始化 {@code dataSourceNames}，由 {@code CaseInsensitiveSet<>} 承担该对象内的相应职责.
     *
     * @param ruleConfig 规则配置
     * @param databaseName 逻辑数据库名称
     * @param protocolType 对外使用的数据库协议类型
     * @param dataSources 数据源集合
     * @param builtRules built rules
     */
    public SingleRule(final SingleRuleConfiguration ruleConfig, final String databaseName,
                      final DatabaseType protocolType, final Map<String, DataSource> dataSources, final Collection<ShardingSphereRule> builtRules) {
        configuration = ruleConfig;
        defaultDataSource = ruleConfig.getDefaultDataSource().orElse(null);
        Map<String, DataSource> aggregatedDataSources = new RuleMetaData(builtRules).findAttribute(AggregatedDataSourceRuleAttribute.class)
                .map(AggregatedDataSourceRuleAttribute::getAggregatedDataSources).orElseGet(() -> PhysicalDataSourceAggregator.getAggregatedDataSources(dataSources, builtRules));
        dataSourceNames = new CaseInsensitiveSet<>(aggregatedDataSources.keySet());
        this.protocolType = protocolType;
        singleTableDataNodes = SingleTableDataNodeLoader.load(databaseName, protocolType, aggregatedDataSources, builtRules, configuration.getTables());
        SingleTableMapperRuleAttribute tableMapperRuleAttribute = new SingleTableMapperRuleAttribute(singleTableDataNodes.values());
        mutableDataNodeRuleAttribute = new SingleMutableDataNodeRuleAttribute(this, configuration, dataSourceNames, singleTableDataNodes, protocolType, tableMapperRuleAttribute);
        attributes = createAttributes(tableMapperRuleAttribute, new AggregatedDataSourceRuleAttribute(aggregatedDataSources));
    }
    
    /**
     * 初始化 {@code dataSourceNames}，由 {@code CaseInsensitiveSet<>} 承担该对象内的相应职责.
     *
     * @param original 原始
     */
    private SingleRule(final SingleRule original) {
        configuration = new SingleRuleConfiguration(new LinkedList<>(original.configuration.getTables()), original.defaultDataSource);
        defaultDataSource = original.defaultDataSource;
        dataSourceNames = new CaseInsensitiveSet<>(original.dataSourceNames);
        singleTableDataNodes = new LinkedHashMap<>(original.singleTableDataNodes.size(), 1F);
        for (Entry<String, Collection<DataNode>> entry : original.singleTableDataNodes.entrySet()) {
            singleTableDataNodes.put(entry.getKey(), new LinkedHashSet<>(entry.getValue()));
        }
        protocolType = original.protocolType;
        SingleTableMapperRuleAttribute tableMapperRuleAttribute = new SingleTableMapperRuleAttribute(singleTableDataNodes.values());
        mutableDataNodeRuleAttribute = new SingleMutableDataNodeRuleAttribute(this, configuration, dataSourceNames, singleTableDataNodes, protocolType, tableMapperRuleAttribute);
        attributes = createAttributes(tableMapperRuleAttribute, original.attributes.getAttribute(AggregatedDataSourceRuleAttribute.class));
    }
    
    /**
     * 创建属性集合.构造过程使用 {@link RuleAttributes}.
     *
     * @param tableMapperRuleAttribute table mapper rule attribute
     * @param aggregatedDataSourceRuleAttribute aggregated data source rule attribute
     * @return {@code RuleAttributes} 类型的结果
     */
    private RuleAttributes createAttributes(final SingleTableMapperRuleAttribute tableMapperRuleAttribute, final AggregatedDataSourceRuleAttribute aggregatedDataSourceRuleAttribute) {
        return new RuleAttributes(new SingleDataNodeRuleAttribute(singleTableDataNodes), tableMapperRuleAttribute,
                new SingleExportableRuleAttribute(tableMapperRuleAttribute), mutableDataNodeRuleAttribute, aggregatedDataSourceRuleAttribute, new SingleUnregisterStorageUnitRuleAttribute());
    }
    
    /**
     * Copy rule and add data node.
     *
     * @param dataSourceName data source name
     * @param schemaName schema name
     * @param tableName table name
     * @return copied rule with added data node
     */
    public SingleRule copyAndPut(final String dataSourceName, final String schemaName, final String tableName) {
        SingleRule result = new SingleRule(this);
        result.mutableDataNodeRuleAttribute.put(dataSourceName, schemaName, tableName);
        return result;
    }
    
    /**
     * Copy rule and remove data node.
     *
     * @param schemaName schema name
     * @param tableName table name
     * @return copied rule with removed data node
     */
    public SingleRule copyAndRemove(final String schemaName, final String tableName) {
        SingleRule result = new SingleRule(this);
        result.mutableDataNodeRuleAttribute.remove(schemaName, tableName);
        return result;
    }
    
    /**
     * Assign new data source name.
     *
     * @return assigned data source name
     */
    public String assignNewDataSourceName() {
        return null == defaultDataSource ? new ArrayList<>(dataSourceNames).get(ThreadLocalRandom.current().nextInt(dataSourceNames.size())) : defaultDataSource;
    }
    
    /**
     * 满足 {@code !isSingleTablesInSameComputeNode(singleTables, database)}时返回 {@code false}。
     * Judge whether all tables are in same compute node or not.
     *
     * @param dataNodes 实际数据节点集合 (data nodes)
     * @param singleTables single tables
     * @param database 数据库 (database)
     * @return whether all tables are in same compute node or not
     */
    public boolean isAllTablesInSameComputeNode(final Collection<DataNode> dataNodes, final Collection<QualifiedTable> singleTables, final ShardingSphereDatabase database) {
        if (!isSingleTablesInSameComputeNode(singleTables, database)) {
            return false;
        }
        QualifiedTable sampleTable = singleTables.iterator().next();
        Optional<DataNode> sampleDataNode = findTableDataNode(database, sampleTable);
        if (sampleDataNode.isPresent()) {
            for (DataNode each : dataNodes) {
                if (isDifferentComputeNode(sampleDataNode.get().getDataSourceName(), each.getDataSourceName())) {
                    return false;
                }
            }
        }
        return true;
    }
    
    /**
     * 上层入口见 {@link #isAllTablesInSameComputeNode}.
     *
     * @param singleTables single tables
     * @param database 数据库
     * @return 条件满足时返回 true
     */
    private boolean isSingleTablesInSameComputeNode(final Collection<QualifiedTable> singleTables, final ShardingSphereDatabase database) {
        String sampleDataSourceName = null;
        for (QualifiedTable each : singleTables) {
            Optional<DataNode> dataNode = findTableDataNode(database, each);
            if (!dataNode.isPresent()) {
                continue;
            }
            if (null == sampleDataSourceName) {
                sampleDataSourceName = dataNode.get().getDataSourceName();
                continue;
            }
            if (isDifferentComputeNode(sampleDataSourceName, dataNode.get().getDataSourceName())) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 由 {@link #isAllTablesInSameComputeNode} 和 {@link #isSingleTablesInSameComputeNode} 复用该处理步骤.
     *
     * @param sampleDataSourceName sample data source name
     * @param dataSourceName 数据源名称
     * @return 条件满足时返回 true
     */
    private boolean isDifferentComputeNode(final String sampleDataSourceName, final String dataSourceName) {
        return !sampleDataSourceName.equalsIgnoreCase(dataSourceName);
    }
    
    /**
     * Get single table names.
     *
     * @param qualifiedTables qualified tables
     * @param database database
     * @return single table names
     */
    public Collection<QualifiedTable> getSingleTables(final Collection<QualifiedTable> qualifiedTables, final ShardingSphereDatabase database) {
        Collection<QualifiedTable> result = new LinkedList<>();
        for (QualifiedTable each : qualifiedTables) {
            Collection<DataNode> dataNodes = mutableDataNodeRuleAttribute.findTableDataNodes(each.getTableName());
            if (!dataNodes.isEmpty() && containsDataNode(each, dataNodes, database.getIdentifierContext())) {
                result.add(each);
            }
        }
        return result;
    }
    
    /**
     * 检查是否包含数据节点.
     *
     * @param qualifiedTable qualified table
     * @param dataNodes 实际数据节点集合
     * @param identifierContext 标识符上下文
     * @return 条件满足时返回 true
     */
    private boolean containsDataNode(final QualifiedTable qualifiedTable, final Collection<DataNode> dataNodes, final DatabaseIdentifierContext identifierContext) {
        for (DataNode each : dataNodes) {
            if (identifierContext.matchesMetaData(IdentifierScope.SCHEMA, each.getSchemaName(), new IdentifierValue(qualifiedTable.getSchemaName()))) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 结果非空时返回 {@code result}。
     * Get qualified tables.
     *
     * @param sqlStatementContext 已绑定的语句上下文 (sql statement context)
     * @param database 数据库 (database)
     * @return qualified tables
     */
    public Collection<QualifiedTable> getQualifiedTables(final SQLStatementContext sqlStatementContext, final ShardingSphereDatabase database) {
        Collection<SimpleTableSegment> tables = sqlStatementContext.getTablesContext().getSimpleTables();
        Collection<QualifiedTable> result = getQualifiedTables(database, tables);
        if (!result.isEmpty()) {
            return result;
        }
        return sqlStatementContext.getSqlStatement().getAttributes().findAttribute(IndexSQLStatementAttribute.class)
                .map(optional -> IndexMetaDataUtils.getTableNames(database, optional.getIndexes())).orElse(result);
    }
    
    /**
     * 处理 {@code getQualifiedTables} 时使用 {@link QualifiedTable}.
     *
     * @param database 数据库
     * @param tableSegments 表片段集合
     * @return 结果
     */
    private Collection<QualifiedTable> getQualifiedTables(final ShardingSphereDatabase database, final Collection<SimpleTableSegment> tableSegments) {
        Collection<QualifiedTable> result = new ArrayList<>(tableSegments.size());
        String schemaName = database.getDefaultSchemaName();
        for (SimpleTableSegment each : tableSegments) {
            String actualSchemaName = each.getOwner().map(optional -> optional.getIdentifier().getValue()).orElse(schemaName);
            result.add(new QualifiedTable(actualSchemaName, each.getTableName().getIdentifier().getValue()));
        }
        return result;
    }
    
    /**
     * 查找表实际数据节点。
     * Find table data node with identifier rules.
     *
     * @param database 数据库 (database)
     * @param qualifiedTable qualified table
     * @return matched data node
     */
    public Optional<DataNode> findTableDataNode(final ShardingSphereDatabase database, final QualifiedTable qualifiedTable) {
        Collection<DataNode> dataNodes = mutableDataNodeRuleAttribute.findTableDataNodes(qualifiedTable.getTableName());
        for (DataNode each : dataNodes) {
            if (database.getIdentifierContext().matchesMetaData(IdentifierScope.SCHEMA, each.getSchemaName(), new IdentifierValue(qualifiedTable.getSchemaName()))) {
                return Optional.of(each);
            }
        }
        return Optional.empty();
    }
    
    /**
     * 排序值为 {@code SingleOrder.ORDER}.
     *
     * @see ShardingSphereRule#getOrder
     */
    @Override
    public int getOrder() {
        return SingleOrder.ORDER;
    }
}
