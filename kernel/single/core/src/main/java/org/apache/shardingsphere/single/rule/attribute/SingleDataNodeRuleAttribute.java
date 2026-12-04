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
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.rule.attribute.datanode.DataNodeRuleAttribute;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.single.rule.SingleRule#createAttributes} 构造。调用方可通过 {@link DataNodeRuleAttribute} 的契约使用该实现。
 * Single data node rule attribute.
 */
@RequiredArgsConstructor
public final class SingleDataNodeRuleAttribute implements DataNodeRuleAttribute {
    
    private final Map<String, Collection<DataNode>> tableDataNodes;
    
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
        if (tableDataNodes.containsKey(tableName)) {
            return tableDataNodes.get(tableName);
        }
        for (Entry<String, Collection<DataNode>> entry : tableDataNodes.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(tableName)) {
                return entry.getValue();
            }
        }
        return Collections.emptyList();
    }
    
    /**
     * 此实现对 {@code isDataNodeTableNameLoadedFromStorage} 的判断固定为 {@code true}.
     *
     * @see DataNodeRuleAttribute#isDataNodeTableNameLoadedFromStorage
     */
    @Override
    public boolean isDataNodeTableNameLoadedFromStorage() {
        return true;
    }
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果.
     *
     * @see DataNodeRuleAttribute#findFirstActualTable
     */
    @Override
    public Optional<String> findFirstActualTable(final String logicTable) {
        return Optional.empty();
    }
    
    /**
     * 此实现对 {@code isNeedAccumulate} 的判断固定为 {@code false}.
     *
     * @see DataNodeRuleAttribute#isNeedAccumulate
     */
    @Override
    public boolean isNeedAccumulate(final Collection<String> tables) {
        return false;
    }
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果.
     *
     * @see DataNodeRuleAttribute#findLogicTableByActualTable
     */
    @Override
    public Optional<String> findLogicTableByActualTable(final String actualTable) {
        return Optional.empty();
    }
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果.
     *
     * @see DataNodeRuleAttribute#findActualTableByCatalog
     */
    @Override
    public Optional<String> findActualTableByCatalog(final String catalog, final String logicTable) {
        return Optional.empty();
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
