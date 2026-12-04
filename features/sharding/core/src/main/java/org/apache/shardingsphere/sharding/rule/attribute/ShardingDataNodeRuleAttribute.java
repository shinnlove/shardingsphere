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

package org.apache.shardingsphere.sharding.rule.attribute;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.google.common.base.Strings;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;
import org.apache.shardingsphere.sharding.rule.ShardingTable;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 数据分片中的{@code ShardingDataNodeRuleAttribute}，保存{@code shardingTables}、{@code tableDataNodes}。
 * Sharding data node rule attribute.
 */
public final class ShardingDataNodeRuleAttribute implements DataNodeRuleAttribute {
    
    private final Map<String, ShardingTable> shardingTables;
    
    private final Map<String, Collection<DataNode>> tableDataNodes;
    
    /**
     * 由 {@code createShardingTableDataNodes(shardingTables)} 初始化 {@code tableDataNodes}.
     *
     * @param shardingTables 分片表集合
     */
    public ShardingDataNodeRuleAttribute(final Map<String, ShardingTable> shardingTables) {
        this.shardingTables = shardingTables;
        tableDataNodes = createShardingTableDataNodes(shardingTables);
    }
    
    /**
     * 创建逻辑表的分片拓扑实际数据节点集合.
     *
     * @param shardingTables 分片表集合
     * @return 结果
     */
    private Map<String, Collection<DataNode>> createShardingTableDataNodes(final Map<String, ShardingTable> shardingTables) {
        Map<String, Collection<DataNode>> result = new CaseInsensitiveMap<>(shardingTables.size(), 1F);
        for (ShardingTable each : shardingTables.values()) {
            result.put(each.getLogicTable(), each.getActualDataNodes());
        }
        return result;
    }
    
    /**
     * 返回表实际数据节点集合.
     *
     * @see DataNodeRuleAttribute#getAllDataNodes
     */
    @Override
    public Map<String, Collection<DataNode>> getAllDataNodes() {
        return tableDataNodes;
    }
    
    /**
     * 此方法实现 {@link DataNodeRuleAttribute#getDataNodesByTableName} 定义的契约.
     */
    @Override
    public Collection<DataNode> getDataNodesByTableName(final String tableName) {
        return tableDataNodes.getOrDefault(tableName, Collections.emptyList());
    }
    
    /**
     * 此方法实现 {@link DataNodeRuleAttribute#findFirstActualTable} 定义的契约.
     */
    @Override
    public Optional<String> findFirstActualTable(final String logicTable) {
        return findShardingTable(logicTable).map(optional -> optional.getActualDataNodes().get(0).getTableName());
    }
    
    /**
     * 查找逻辑表的分片拓扑.
     *
     * @param logicTableName SQL 中使用的逻辑表名
     * @return 本次调用返回的 {@code Optional<ShardingTable>}
     */
    private Optional<ShardingTable> findShardingTable(final String logicTableName) {
        return Strings.isNullOrEmpty(logicTableName) || !shardingTables.containsKey(logicTableName) ? Optional.empty() : Optional.of(shardingTables.get(logicTableName));
    }
    
    /**
     * 取 {@code containsShardingTable} 的返回值作为本次调用结果.
     *
     * @see DataNodeRuleAttribute#isNeedAccumulate
     */
    @Override
    public boolean isNeedAccumulate(final Collection<String> tables) {
        return containsShardingTable(tables);
    }
    
    /**
     * 检查是否包含逻辑表的分片拓扑.
     *
     * @param logicTableNames 逻辑表名集合
     * @return 条件满足时返回 true
     */
    private boolean containsShardingTable(final Collection<String> logicTableNames) {
        for (String each : logicTableNames) {
            if (isShardingTable(each)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 取 {@code shardingTables.containsKey} 的返回值作为本次调用结果.
     *
     * @param logicTableName SQL 中使用的逻辑表名
     * @return 逻辑表的分片拓扑
     */
    private boolean isShardingTable(final String logicTableName) {
        return shardingTables.containsKey(logicTableName);
    }
    
    /**
     * 此方法实现 {@link DataNodeRuleAttribute#findLogicTableByActualTable} 定义的契约.
     */
    @Override
    public Optional<String> findLogicTableByActualTable(final String actualTable) {
        return findShardingTableByActualTable(actualTable).map(ShardingTable::getLogicTable);
    }
    
    /**
     * 为 {@link #findLogicTableByActualTable} 计算所需结果，返回路径使用 {@code Optional.empty()}.
     *
     * @param actualTableName 实际表名
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<ShardingTable> findShardingTableByActualTable(final String actualTableName) {
        for (ShardingTable each : shardingTables.values()) {
            if (each.isExisted(actualTableName)) {
                return Optional.of(each);
            }
        }
        return Optional.empty();
    }
    
    /**
     * 此方法实现 {@link DataNodeRuleAttribute#findActualTableByCatalog} 定义的契约.
     */
    @Override
    public Optional<String> findActualTableByCatalog(final String catalog, final String logicTable) {
        return findShardingTable(logicTable).flatMap(optional -> findActualTableFromActualDataNode(catalog, optional.getActualDataNodes()));
    }
    
    private Optional<String> findActualTableFromActualDataNode(final String catalog, final List<DataNode> actualDataNodes) {
        return actualDataNodes.stream().filter(each -> each.getDataSourceName().equalsIgnoreCase(catalog)).findFirst().map(DataNode::getTableName);
    }
    
    /**
     * 此实现对 {@code isReplicaBasedDistribution} 的判断固定为 {@code false}.
     *
     * @see DataNodeRuleAttribute#isReplicaBasedDistribution
     */
    @Override
    public boolean isReplicaBasedDistribution() {
        return false;
    }
}
