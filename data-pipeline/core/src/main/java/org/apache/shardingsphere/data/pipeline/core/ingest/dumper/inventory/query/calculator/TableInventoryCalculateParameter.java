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

package org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.query.calculator;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.data.pipeline.core.datasource.PipelineDataSource;
import org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.query.QueryType;
import org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.query.Range;
import org.apache.shardingsphere.data.pipeline.core.metadata.model.PipelineColumnMetaData;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.metadata.database.schema.QualifiedTable;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 由 {@link org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.InventoryDumper#dumpByCalculator} 构造。
 * Table inventory calculate parameter.
 */
@RequiredArgsConstructor
@Getter
public final class TableInventoryCalculateParameter {
    
    /**
     * Data source of source side or target side.
     * Do not close it, it will be reused later.
     */
    private final PipelineDataSource dataSource;
    
    private final QualifiedTable table;
    
    private final List<String> columnNames;
    
    /**
     * It could be primary key.
     * It could be used in order by clause.
     */
    private final List<PipelineColumnMetaData> uniqueKeys;
    
    private final AtomicReference<AutoCloseable> calculationContext = new AtomicReference<>();
    
    private final AtomicReference<Collection<Object>> uniqueKeysValues = new AtomicReference<>();
    
    private final AtomicReference<Range<?>> uniqueKeysValuesRange = new AtomicReference<>();
    
    private final AtomicReference<List<String>> shardingColumnsNames = new AtomicReference<>();
    
    private final AtomicReference<List<Object>> shardingColumnsValues = new AtomicReference<>();
    
    private final QueryType queryType;
    
    private final String queryCondition;
    
    /**
     * 委托给 {@code dataSource.getDatabaseType} 并返回其结果。
     * Get database type.
     *
     * @return database type
     */
    public DatabaseType getDatabaseType() {
        return dataSource.getDatabaseType();
    }
    
    /**
     * 取 {@code uniqueKeys.get} 的返回值作为本次调用结果。
     * Get first unique key.
     *
     * @return first unique key
     */
    public PipelineColumnMetaData getFirstUniqueKey() {
        return uniqueKeys.get(0);
    }
    
    /**
     * 取 {@code calculationContext.get} 的返回值作为本次调用结果。
     * Get calculation context.
     *
     * @return calculation context
     */
    public AutoCloseable getCalculationContext() {
        return calculationContext.get();
    }
    
    /**
     * Set calculation context.
     *
     * @param calculationContext calculation context
     */
    public void setCalculationContext(final AutoCloseable calculationContext) {
        this.calculationContext.set(calculationContext);
    }
    
    /**
     * 取得唯一键集合名称集合。
     * Get unique keys names.
     *
     * @return unique keys names
     */
    public List<String> getUniqueKeysNames() {
        return uniqueKeys.stream().map(PipelineColumnMetaData::getName).collect(Collectors.toList());
    }
    
    /**
     * 取 {@code uniqueKeysValues.get} 的返回值作为本次调用结果。
     * Get unique keys values.
     *
     * @return unique keys values
     */
    public Collection<Object> getUniqueKeysValues() {
        return uniqueKeysValues.get();
    }
    
    /**
     * 设置唯一键集合值集合。
     * Set unique keys values.
     *
     * @param uniqueKeysValues 唯一键集合值集合 (unique keys values)
     */
    public void setUniqueKeysValues(final Collection<Object> uniqueKeysValues) {
        this.uniqueKeysValues.set(uniqueKeysValues);
    }
    
    /**
     * 取 {@code uniqueKeysValuesRange.get} 的返回值作为本次调用结果。
     * Get range.
     *
     * @return range
     */
    public Range<?> getRange() {
        return uniqueKeysValuesRange.get();
    }
    
    /**
     * 将调用交给 {@code uniqueKeysValuesRange.set}。
     * Set range.
     *
     * @param range 范围 (range)
     */
    public void setRange(final Range<?> range) {
        uniqueKeysValuesRange.set(range);
    }
    
    /**
     * 返回值取自 {@code orElse} 的调用结果，类型为 {@code List<String>}.
     * Get sharding columns names.
     *
     * @return sharding columns names
     */
    public List<String> getShardingColumnsNames() {
        return Optional.ofNullable(shardingColumnsNames.get()).orElse(Collections.emptyList());
    }
    
    /**
     * 设置分片各列名称集合。
     * Set sharding columns names.
     *
     * @param shardingColumnsNames 分片各列名称集合 (sharding columns names)
     */
    public void setShardingColumnsNames(final List<String> shardingColumnsNames) {
        this.shardingColumnsNames.set(shardingColumnsNames);
    }
    
    /**
     * 返回值取自 {@code orElse} 的调用结果，类型为 {@code List<Object>}.
     * Get sharding columns values.
     *
     * @return sharding columns values
     */
    public List<Object> getShardingColumnsValues() {
        return Optional.ofNullable(shardingColumnsValues.get()).orElse(Collections.emptyList());
    }
    
    /**
     * 设置分片各列值集合。
     * Set sharding columns values.
     *
     * @param shardingColumnsValues 分片各列值集合 (sharding columns values)
     */
    public void setShardingColumnsValues(final List<Object> shardingColumnsValues) {
        this.shardingColumnsValues.set(shardingColumnsValues);
    }
}
