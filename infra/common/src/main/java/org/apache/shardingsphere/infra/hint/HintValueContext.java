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

package org.apache.shardingsphere.infra.hint;

import com.google.common.base.Joiner;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import lombok.Getter;
import lombok.Setter;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Optional;

/**
 * 由 {@link SQLHintUtils#extractHint} 创建，用于在该次处理过程中传递上下文。
 * Hint value context.
 */
@Getter
@Setter
public final class HintValueContext {
    
    private final Multimap<String, Comparable<?>> shardingDatabaseValues = ArrayListMultimap.create();
    
    private final Multimap<String, Comparable<?>> shardingTableValues = ArrayListMultimap.create();
    
    private final Collection<String> disableAuditNames = new LinkedHashSet<>();
    
    /** 数据源名称.  */
    private String dataSourceName = "";
    
    private boolean databaseShardingOnly;
    
    private boolean writeRouteOnly;
    
    private boolean skipSQLRewrite;
    
    private boolean skipMetadataValidate;
    
    private boolean shadow;
    
    /**
     * 查找Hint数据源名称。
     * Find hint data source name.
     *
     * @return data source name
     */
    public Optional<String> findHintDataSourceName() {
        return dataSourceName.isEmpty() ? Optional.empty() : Optional.of(dataSourceName);
    }
    
    /**
     * 检查是否包含Hint分片数据库值。
     * Judge contains hint sharding databases value or not.
     *
     * @param tableName 表名 (table name)
     * @return contains hint sharding databases value or not
     */
    public boolean containsHintShardingDatabaseValue(final String tableName) {
        String key = Joiner.on(".").join(tableName.toUpperCase(), SQLHintPropertiesKey.SHARDING_DATABASE_VALUE_KEY.getKey());
        return shardingDatabaseValues.containsKey(key) || shardingDatabaseValues.containsKey(SQLHintPropertiesKey.SHARDING_DATABASE_VALUE_KEY.getKey());
    }
    
    /**
     * 检查是否包含Hint逻辑表的分片拓扑值。
     * Judge contains hint sharding table value or not.
     *
     * @param tableName 表名 (table name)
     * @return Contains hint sharding table value or not
     */
    public boolean containsHintShardingTableValue(final String tableName) {
        String key = Joiner.on(".").join(tableName.toUpperCase(), SQLHintPropertiesKey.SHARDING_TABLE_VALUE_KEY.getKey());
        return shardingTableValues.containsKey(key) || shardingTableValues.containsKey(SQLHintPropertiesKey.SHARDING_TABLE_VALUE_KEY.getKey());
    }
    
    /**
     * 检查是否包含Hint传给策略的分片值。
     * Judge contains hint sharding value or not.
     *
     * @param tableName 表名 (table name)
     * @return Contains hint sharding value or not
     */
    public boolean containsHintShardingValue(final String tableName) {
        return containsHintShardingDatabaseValue(tableName) || containsHintShardingTableValue(tableName);
    }
    
    /**
     * 取得Hint逻辑表的分片拓扑值。
     * Get hint sharding table value.
     *
     * @param tableName 表名 (table name)
     * @return sharding table value
     */
    public Collection<Comparable<?>> getHintShardingTableValue(final String tableName) {
        String key = String.join(".", tableName.toUpperCase(), SQLHintPropertiesKey.SHARDING_TABLE_VALUE_KEY.getKey());
        return shardingTableValues.containsKey(key)
                ? shardingTableValues.get(key)
                : shardingTableValues.get(SQLHintPropertiesKey.SHARDING_TABLE_VALUE_KEY.getKey());
    }
    
    /**
     * 取得Hint分片数据库值。
     * Get hint sharding database value.
     *
     * @param tableName 表名 (table name)
     * @return sharding database value
     */
    public Collection<Comparable<?>> getHintShardingDatabaseValue(final String tableName) {
        String key = String.join(".", tableName.toUpperCase(), SQLHintPropertiesKey.SHARDING_DATABASE_VALUE_KEY.getKey());
        return shardingDatabaseValues.containsKey(key)
                ? shardingDatabaseValues.get(key)
                : shardingDatabaseValues.get(SQLHintPropertiesKey.SHARDING_DATABASE_VALUE_KEY.getKey());
    }
}
