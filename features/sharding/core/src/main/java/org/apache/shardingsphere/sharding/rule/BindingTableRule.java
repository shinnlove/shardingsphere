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

package org.apache.shardingsphere.sharding.rule;

import com.cedarsoftware.util.CaseInsensitiveMap;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.sharding.exception.metadata.ActualTableNotFoundException;
import org.apache.shardingsphere.sharding.exception.metadata.BindingTableNotFoundException;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 记录一组按同一拓扑分片的关联表。已定位主表节点时，可以根据对应位置求出同库的另一张实际表，减少关联查询的候选组合。
 * Binding table rule.
 * 
 * <p>Binding table is same sharding rule with different tables, use one of them can deduce other name of actual tables and data sources.</p>
 */
@RequiredArgsConstructor
@Getter
public final class BindingTableRule {
    
    private final Map<String, ShardingTable> shardingTables = new CaseInsensitiveMap<>();
    
    /**
     * 取 {@code shardingTables.containsKey} 的返回值作为本次调用结果。
     * Judge contains this logic table in this rule.
     *
     * @param logicTable 逻辑表 (logic table name)
     * @return contains this logic table or not
     */
    public boolean hasLogicTable(final String logicTable) {
        return shardingTables.containsKey(logicTable);
    }
    
    /**
     * 根据已知的数据源和实际表定位绑定表组中的对应位置，返回另一张逻辑表的实际表名。
     * Deduce actual table name from other actual table name in same binding table rule.
     *
     * @param dataSource 数据源 (data source name)
     * @param logicTable 逻辑表 (logic table name)
     * @param otherLogicTable other logic table name in same binding table rule
     * @param otherActualTable other actual table name in same binding table rule
     * @return 文本 (actual table name)
     * @throws ActualTableNotFoundException actual table not found exception
     * @throws BindingTableNotFoundException binding table not found exception
     */
    public String getBindingActualTable(final String dataSource, final String logicTable, final String otherLogicTable, final String otherActualTable) {
        Optional<ShardingTable> otherShardingTable = Optional.ofNullable(shardingTables.get(otherLogicTable));
        int index = otherShardingTable.map(optional -> optional.findActualTableIndex(dataSource, otherActualTable)).orElse(-1);
        if (-1 == index) {
            throw new ActualTableNotFoundException(dataSource, otherActualTable);
        }
        Optional<ShardingTable> shardingTable = Optional.ofNullable(shardingTables.get(logicTable));
        if (shardingTable.isPresent()) {
            return shardingTable.get().getActualDataNodes().get(index).getTableName();
        }
        throw new BindingTableNotFoundException(dataSource, logicTable, otherActualTable);
    }
    
    /**
     * 取 {@code shardingTables.keySet} 的返回值作为本次调用结果。
     * Get list of logical table.
     *
     * @return logical tables.
     */
    public Collection<String> getAllLogicTables() {
        return shardingTables.keySet();
    }
    
    /**
     * 取得逻辑和实际表集合。
     * Get logic and actual tables.
     *
     * @param dataSource 数据源 (data source)
     * @param logicTable 逻辑表 (logic table)
     * @param actualTable 实际表 (actual table)
     * @param availableLogicBindingTables 候选逻辑绑定表集合 (available logic binding tables)
     * @return logic and actual tables
     */
    public Map<String, String> getLogicAndActualTables(final String dataSource, final String logicTable, final String actualTable, final Collection<String> availableLogicBindingTables) {
        Map<String, String> result = new LinkedHashMap<>(availableLogicBindingTables.size(), 1F);
        for (String each : availableLogicBindingTables) {
            if (!each.equalsIgnoreCase(logicTable) && hasLogicTable(each)) {
                result.put(each, getBindingActualTable(dataSource, each, logicTable, actualTable));
            }
        }
        return result;
    }
}
