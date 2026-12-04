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

package org.apache.shardingsphere.sharding.metadata.reviser;

import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.config.props.ConfigurationPropertyKey;
import org.apache.shardingsphere.infra.metadata.database.schema.reviser.MetaDataReviseEntry;
import org.apache.shardingsphere.sharding.constant.ShardingOrder;
import org.apache.shardingsphere.sharding.metadata.reviser.column.ShardingColumnGeneratedReviser;
import org.apache.shardingsphere.sharding.metadata.reviser.constraint.ShardingConstraintReviser;
import org.apache.shardingsphere.sharding.metadata.reviser.index.ShardingIndexReviser;
import org.apache.shardingsphere.sharding.metadata.reviser.schema.ShardingSchemaTableAggregationReviser;
import org.apache.shardingsphere.sharding.metadata.reviser.table.ShardingTableNameReviser;
import org.apache.shardingsphere.sharding.rule.ShardingRule;

import java.util.Optional;

/**
 * 通过 {@link MetaDataReviseEntry} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code ShardingRule.class}。
 * Sharding meta data revise entry.
 */
public final class ShardingMetaDataReviseEntry implements MetaDataReviseEntry<ShardingRule> {
    
    /**
     * 此方法实现 {@link MetaDataReviseEntry#getSchemaTableAggregationReviser} 定义的契约.
     */
    @Override
    public Optional<ShardingSchemaTableAggregationReviser> getSchemaTableAggregationReviser(final ConfigurationProperties props) {
        return Optional.of(new ShardingSchemaTableAggregationReviser(props.getValue(ConfigurationPropertyKey.CHECK_TABLE_METADATA_ENABLED)));
    }
    
    /**
     * 此方法实现 {@link MetaDataReviseEntry#getTableNameReviser} 定义的契约.
     */
    @Override
    public Optional<ShardingTableNameReviser> getTableNameReviser() {
        return Optional.of(new ShardingTableNameReviser());
    }
    
    /**
     * 此方法实现 {@link MetaDataReviseEntry#getColumnGeneratedReviser} 定义的契约.
     */
    @Override
    public Optional<ShardingColumnGeneratedReviser> getColumnGeneratedReviser(final ShardingRule rule, final String tableName) {
        return rule.findShardingTableByActualTable(tableName).map(ShardingColumnGeneratedReviser::new);
    }
    
    /**
     * 此方法实现 {@link MetaDataReviseEntry#getIndexReviser} 定义的契约.
     */
    @Override
    public Optional<ShardingIndexReviser> getIndexReviser(final ShardingRule rule, final String tableName) {
        return rule.findShardingTableByActualTable(tableName).map(ShardingIndexReviser::new);
    }
    
    /**
     * 此方法实现 {@link MetaDataReviseEntry#getConstraintReviser} 定义的契约.
     */
    @Override
    public Optional<ShardingConstraintReviser> getConstraintReviser(final ShardingRule rule, final String tableName) {
        return rule.findShardingTableByActualTable(tableName).map(ShardingConstraintReviser::new);
    }
    
    /**
     * 排序值为 {@code ShardingOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return ShardingOrder.ORDER;
    }
    
    /**
     * 匹配的目标类型为 {@code ShardingRule.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<ShardingRule> getTypeClass() {
        return ShardingRule.class;
    }
}
