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

package org.apache.shardingsphere.broadcast.rule.attribute;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 广播表中的{@code BroadcastDataNodeRuleAttribute}，保存{@code tables}、{@code tableDataNodes}。
 * Broadcast data node rule attribute.
 */
public final class BroadcastDataNodeRuleAttribute implements DataNodeRuleAttribute {
    
    private final Collection<String> tables;
    
    private final Map<String, Collection<DataNode>> tableDataNodes;
    
    /**
     * 初始化 {@code tableDataNodes}，由 {@code CaseInsensitiveMap<>} 承担该对象内的相应职责.
     *
     * @param dataSourceNames 数据源名称集合
     * @param tables 表集合
     */
    public BroadcastDataNodeRuleAttribute(final Collection<String> dataSourceNames, final Collection<String> tables) {
        this.tables = tables;
        tableDataNodes = new CaseInsensitiveMap<>(tables.size(), 1F);
        for (String each : tables) {
            tableDataNodes.put(each, generateDataNodes(each, dataSourceNames));
        }
    }
    
    /**
     * 生成数据节点集合.
     *
     * @param logicTable 逻辑表
     * @param dataSourceNames 数据源名称集合
     * @return 结果集合，元素类型为 {@code DataNode}
     */
    private Collection<DataNode> generateDataNodes(final String logicTable, final Collection<String> dataSourceNames) {
        return dataSourceNames.stream().map(each -> new DataNode(each, (String) null, logicTable)).collect(Collectors.toList());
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
        return tableDataNodes.containsKey(logicTable) ? Optional.of(logicTable) : Optional.empty();
    }
    
    /**
     * 最终按 {@code tables.isEmpty() || !this.tables.containsAll(tables)} 判断.
     *
     * @see DataNodeRuleAttribute#isNeedAccumulate
     */
    @Override
    public boolean isNeedAccumulate(final Collection<String> tables) {
        return tables.isEmpty() || !this.tables.containsAll(tables);
    }
    
    /**
     * 此方法实现 {@link DataNodeRuleAttribute#findLogicTableByActualTable} 定义的契约.
     */
    @Override
    public Optional<String> findLogicTableByActualTable(final String actualTable) {
        return tableDataNodes.containsKey(actualTable) ? Optional.of(actualTable) : Optional.empty();
    }
    
    /**
     * 此方法实现 {@link DataNodeRuleAttribute#findActualTableByCatalog} 定义的契约.
     */
    @Override
    public Optional<String> findActualTableByCatalog(final String catalog, final String logicTable) {
        return tableDataNodes.getOrDefault(logicTable, Collections.emptyList()).stream().anyMatch(each -> each.getDataSourceName().equalsIgnoreCase(catalog))
                ? Optional.of(logicTable)
                : Optional.empty();
    }
    
    /**
     * 此实现对 {@code isReplicaBasedDistribution} 的判断固定为 {@code true}.
     *
     * @see DataNodeRuleAttribute#isReplicaBasedDistribution
     */
    @Override
    public boolean isReplicaBasedDistribution() {
        return true;
    }
}
