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

package org.apache.shardingsphere.sharding.distsql.handler.query;

import org.apache.shardingsphere.distsql.handler.executor.resource.spi.InUsedStorageUnitRetriever;
import org.apache.shardingsphere.distsql.statement.type.rql.rule.database.ShowRulesUsedStorageUnitStatement;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sharding.rule.ShardingTable;

import java.util.Collection;
import java.util.HashSet;

/**
 * 通过 {@link InUsedStorageUnitRetriever} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code ShardingRule.class}。
 * In used sharding storage unit retriever.
 */
public final class InUsedShardingStorageUnitRetriever implements InUsedStorageUnitRetriever<ShardingRule> {
    
    /**
     * 此方法实现 {@link InUsedStorageUnitRetriever#getInUsedResources} 定义的契约.
     */
    @Override
    public Collection<String> getInUsedResources(final ShowRulesUsedStorageUnitStatement sqlStatement, final ShardingRule rule) {
        Collection<String> result = new HashSet<>(rule.getShardingTables().size(), 1F);
        for (ShardingTable each : rule.getShardingTables().values()) {
            if (each.getActualDataSourceNames().contains(sqlStatement.getStorageUnitName())) {
                result.add(each.getLogicTable());
            }
        }
        return result;
    }
    
    /**
     * 此实现的类型标识为 {@code ShardingRule.class}.
     *
     * @see InUsedStorageUnitRetriever#getType
     */
    @Override
    public Class<ShardingRule> getType() {
        return ShardingRule.class;
    }
}
