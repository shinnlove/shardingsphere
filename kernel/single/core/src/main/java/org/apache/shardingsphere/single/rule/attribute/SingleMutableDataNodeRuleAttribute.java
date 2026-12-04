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

package org.apache.shardingsphere.single.rule.attribute;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.attribute.datanode.MutableDataNodeRuleAttribute;
import org.apache.shardingsphere.single.config.SingleRuleConfiguration;
import org.apache.shardingsphere.single.rule.SingleRule;
import org.apache.shardingsphere.single.util.SingleTableLoadUtils;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

/**
 * 单表规则中的{@code SingleMutableDataNodeRuleAttribute}，保存{@code singleRule}、{@code configuration}、数据源名称集合。
 * Single mutable data node rule attribute.
 */
@RequiredArgsConstructor
public final class SingleMutableDataNodeRuleAttribute implements MutableDataNodeRuleAttribute {
    
    private final SingleRule singleRule;
    
    private final SingleRuleConfiguration configuration;
    
    private final Collection<String> dataSourceNames;
    
    private final Map<String, Collection<DataNode>> singleTableDataNodes;
    
    private final DatabaseType protocolType;
    
    private final SingleTableMapperRuleAttribute tableMapperRuleAttribute;
    
    /**
     * 取 {@code singleRule.copyAndPut} 的返回值作为本次调用结果.
     *
     * @see MutableDataNodeRuleAttribute#copyRuleAndPut
     */
    @Override
    public ShardingSphereRule copyRuleAndPut(final String dataSourceName, final String schemaName, final String tableName) {
        return singleRule.copyAndPut(dataSourceName, schemaName, tableName);
    }
    
    /**
     * 取 {@code singleRule.copyAndRemove} 的返回值作为本次调用结果.
     *
     * @see MutableDataNodeRuleAttribute#copyRuleAndRemove
     */
    @Override
    public ShardingSphereRule copyRuleAndRemove(final String schemaName, final String tableName) {
        return singleRule.copyAndRemove(schemaName, tableName);
    }
    
    /**
     * 在此实现中调用 {@code contains}.
     *
     * @see MutableDataNodeRuleAttribute#put
     */
    @SuppressWarnings("CollectionWithoutInitialCapacity")
    @Override
    public void put(final String dataSourceName, final String schemaName, final String tableName) {
        if (dataSourceNames.contains(dataSourceName)) {
            Collection<DataNode> dataNodes = singleTableDataNodes.computeIfAbsent(tableName, key -> new LinkedHashSet<>());
            dataNodes.add(new DataNode(dataSourceName, schemaName, tableName));
            tableMapperRuleAttribute.getLogicTableNames().add(tableName);
            addTableConfiguration(dataSourceName, schemaName, tableName);
        }
    }
    
    /**
     * 添加表配置.
     *
     * @param dataSourceName 数据源名称
     * @param schemaName Schema 名称
     * @param tableName 表名
     */
    private void addTableConfiguration(final String dataSourceName, final String schemaName, final String tableName) {
        Collection<String> splitTables = SingleTableLoadUtils.splitTableLines(configuration.getTables());
        if (splitTables.contains(SingleTableLoadUtils.getAllTablesNodeStr(protocolType))
                || splitTables.contains(SingleTableLoadUtils.getAllTablesNodeStrFromDataSource(protocolType, dataSourceName, schemaName))) {
            return;
        }
        String dataNodeString = SingleTableLoadUtils.getDataNodeString(protocolType, dataSourceName, schemaName, tableName);
        if (!configuration.getTables().contains(dataNodeString)) {
            configuration.getTables().add(dataNodeString);
        }
    }
    
    /**
     * 实现中调用 {@code remove}.
     */
    @Override
    public void remove(final String schemaName, final String tableName) {
        remove(Collections.singleton(schemaName), tableName);
    }
    
    /**
     * 实现中调用 {@code findMatchedTableKeys}.
     */
    @Override
    public void remove(final Collection<String> schemaNames, final String tableName) {
        for (String each : findMatchedTableKeys(tableName)) {
            removeTableDataNodes(schemaNames, each);
        }
    }
    
    /**
     * 实际数据节点集合为空时提前结束本次处理.
     *
     * @param schemaNames Schema名称集合
     * @param tableName 表名
     */
    private void removeTableDataNodes(final Collection<String> schemaNames, final String tableName) {
        Collection<DataNode> dataNodes = singleTableDataNodes.get(tableName);
        if (null == dataNodes) {
            return;
        }
        Collection<String> removedDataNodeStrings = new LinkedList<>();
        Iterator<DataNode> iterator = dataNodes.iterator();
        while (iterator.hasNext()) {
            DataNode dataNode = iterator.next();
            if (schemaNames.contains(dataNode.getSchemaName())) {
                iterator.remove();
                removedDataNodeStrings.add(getDataNodeString(dataNode, tableName));
            }
        }
        if (!removedDataNodeStrings.isEmpty()) {
            Collection<String> retainedDataNodeStrings = new LinkedHashSet<>(dataNodes.size(), 1F);
            for (DataNode each : dataNodes) {
                retainedDataNodeStrings.add(getDataNodeString(each, tableName));
            }
            removedDataNodeStrings.removeAll(retainedDataNodeStrings);
            for (String each : removedDataNodeStrings) {
                configuration.getTables().remove(each);
            }
        }
        if (dataNodes.isEmpty()) {
            singleTableDataNodes.remove(tableName);
            tableMapperRuleAttribute.getLogicTableNames().remove(tableName);
        }
    }
    
    /**
     * 取得实际数据节点字符串.
     *
     * @param dataNode 实际数据节点
     * @param tableName 表名
     * @return 实际数据节点字符串
     */
    private String getDataNodeString(final DataNode dataNode, final String tableName) {
        return SingleTableLoadUtils.getDataNodeString(protocolType, dataNode.getDataSourceName(), dataNode.getSchemaName(), tableName);
    }
    
    /**
     * 查找表实际数据节点.
     *
     * @see MutableDataNodeRuleAttribute#findTableDataNode
     */
    @SuppressWarnings("CollectionWithoutInitialCapacity")
    @Override
    public Optional<DataNode> findTableDataNode(final String schemaName, final String tableName) {
        Collection<DataNode> dataNodes = findTableDataNodes(tableName);
        for (DataNode each : dataNodes) {
            if (schemaName.equalsIgnoreCase(each.getSchemaName())) {
                return Optional.of(each);
            }
        }
        return Optional.empty();
    }
    
    /**
     * 查找表实际数据节点集合。
     * Find table data nodes.
     *
     * @param tableName 表名 (table name)
     * @return table data nodes
     */
    public Collection<DataNode> findTableDataNodes(final String tableName) {
        for (String each : findMatchedTableKeys(tableName)) {
            Collection<DataNode> dataNodes = singleTableDataNodes.get(each);
            if (null != dataNodes) {
                return dataNodes;
            }
        }
        return Collections.emptyList();
    }
    
    /**
     * 上层入口见 {@link #findTableDataNodes}.
     *
     * @param tableName 表名
     * @return 结果
     */
    private Collection<String> findMatchedTableKeys(final String tableName) {
        Collection<String> result = new LinkedList<>();
        if (singleTableDataNodes.containsKey(tableName)) {
            result.add(tableName);
            return result;
        }
        for (Entry<String, Collection<DataNode>> entry : singleTableDataNodes.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(tableName)) {
                result.add(entry.getKey());
            }
        }
        return result;
    }
    
    /**
     * 创建 {@link SingleRule} 作为返回值.
     *
     * @see MutableDataNodeRuleAttribute#reloadRule
     */
    @Override
    public ShardingSphereRule reloadRule(final RuleConfiguration ruleConfig, final String databaseName, final Map<String, DataSource> dataSourceMap,
                                         final Collection<ShardingSphereRule> builtRules) {
        return new SingleRule((SingleRuleConfiguration) ruleConfig, databaseName, protocolType, dataSourceMap, builtRules);
    }
}
