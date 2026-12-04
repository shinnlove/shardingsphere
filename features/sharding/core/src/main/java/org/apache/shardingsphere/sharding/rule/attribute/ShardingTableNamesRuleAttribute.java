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

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.apache.shardingsphere.infra.datanode.DataNode;
import org.apache.shardingsphere.infra.rule.attribute.table.TableMapperRuleAttribute;
import org.apache.shardingsphere.sharding.rule.ShardingTable;

import java.util.Collection;

/**
 * 数据分片中的{@code ShardingTableNamesRuleAttribute}，保存{@code logicalTableNames}、{@code actualTableNames}。
 * Sharding table mapper rule attribute.
 */
public final class ShardingTableNamesRuleAttribute implements TableMapperRuleAttribute {
    
    private final Collection<String> logicalTableNames;
    
    private final Collection<String> actualTableNames;
    
    /**
     * 由 {@code createLogicalTableNames(shardingTables)} 初始化 {@code logicalTableNames}.
     *
     * @param shardingTables 分片表集合
     */
    public ShardingTableNamesRuleAttribute(final Collection<ShardingTable> shardingTables) {
        logicalTableNames = createLogicalTableNames(shardingTables);
        actualTableNames = createActualTableNames(shardingTables);
    }
    
    /**
     * 创建逻辑参与语句的表名集合.
     *
     * @param shardingTables 分片表集合
     * @return 结果
     */
    private Collection<String> createLogicalTableNames(final Collection<ShardingTable> shardingTables) {
        Collection<String> result = new CaseInsensitiveSet<>(shardingTables.size());
        shardingTables.forEach(each -> result.add(each.getLogicTable()));
        return result;
    }
    
    /**
     * 创建实际参与语句的表名集合.
     *
     * @param shardingTables 分片表集合
     * @return 结果
     */
    private Collection<String> createActualTableNames(final Collection<ShardingTable> shardingTables) {
        Collection<String> result = new CaseInsensitiveSet<>();
        shardingTables.stream().flatMap(each -> each.getActualDataNodes().stream()).map(DataNode::getTableName).forEach(result::add);
        return result;
    }
    
    /**
     * 返回逻辑参与语句的表名集合.
     *
     * @see TableMapperRuleAttribute#getLogicTableNames
     */
    @Override
    public Collection<String> getLogicTableNames() {
        return logicalTableNames;
    }
    
    /**
     * 返回实际参与语句的表名集合.
     *
     * @see TableMapperRuleAttribute#getActualTableNames
     */
    @Override
    public Collection<String> getActualTableNames() {
        return actualTableNames;
    }
    
    /**
     * 返回逻辑参与语句的表名集合.
     *
     * @see TableMapperRuleAttribute#getDistributedTableNames
     */
    @Override
    public Collection<String> getDistributedTableNames() {
        return logicalTableNames;
    }
    
    /**
     * 返回逻辑参与语句的表名集合.
     *
     * @see TableMapperRuleAttribute#getEnhancedTableNames
     */
    @Override
    public Collection<String> getEnhancedTableNames() {
        return logicalTableNames;
    }
}
