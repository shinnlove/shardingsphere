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

package org.apache.shardingsphere.sqlfederation.executor.enumerable.enumerator.memory;

import org.apache.calcite.linq4j.Enumerator;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereColumn;
import org.apache.shardingsphere.infra.metadata.statistics.RowStatistics;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.sqlfederation.executor.enumerable.implementor.EnumerableScanImplementor#createMemoryEnumerator} 构造。
 * Memory data row enumerator.
 */
public final class MemoryDataRowEnumerator implements Enumerator<Object> {
    
    private final Collection<RowStatistics> rows;
    
    private final Map<Integer, Class<?>> columnTypes;
    
    private Iterator<RowStatistics> iterator;
    
    private Object current;
    
    /**
     * 由 {@code rows.iterator()} 初始化 {@code iterator}.
     *
     * @param rows 数据行
     * @param columns 列集合
     * @param databaseType 数据库方言类型
     */
    public MemoryDataRowEnumerator(final Collection<RowStatistics> rows, final Collection<ShardingSphereColumn> columns, final DatabaseType databaseType) {
        this.rows = rows;
        columnTypes = MemoryDataTypeConverter.createColumnTypes(new ArrayList<>(columns), databaseType);
        iterator = rows.iterator();
    }
    
    /**
     * 返回当前保存的 {@code current}.
     */
    @Override
    public Object current() {
        return current;
    }
    
    @Override
    public boolean moveNext() {
        if (iterator.hasNext()) {
            current = MemoryDataTypeConverter.convertToTargetType(columnTypes, iterator.next().getRows().toArray());
            return true;
        }
        current = null;
        iterator = rows.iterator();
        return false;
    }
    
    @Override
    public void reset() {
    }
    
    @Override
    public void close() {
        iterator = rows.iterator();
        current = null;
    }
}
