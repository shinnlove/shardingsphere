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

package org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.AlterDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.ColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.position.ColumnPositionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.property.PropertiesSegment;

import java.util.Collection;
import java.util.Optional;

/**
 * 用 {@code AddColumnDefinitionSegment} 表示该语法片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Add column definition segment.
 */
@RequiredArgsConstructor
@Getter
@Setter
public final class AddColumnDefinitionSegment implements AlterDefinitionSegment {
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final Collection<ColumnDefinitionSegment> columnDefinitions;
    
    private boolean ifNotExists;
    
    private ColumnPositionSegment columnPosition;
    
    private IndexSegment rollupIndex;
    
    private PropertiesSegment properties;
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get column position.
     *
     * @return column position
     */
    public Optional<ColumnPositionSegment> getColumnPosition() {
        return Optional.ofNullable(columnPosition);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get rollup index.
     *
     * @return rollup index
     */
    public Optional<IndexSegment> getRollupIndex() {
        return Optional.ofNullable(rollupIndex);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get properties.
     *
     * @return properties
     */
    public Optional<PropertiesSegment> getProperties() {
        return Optional.ofNullable(properties);
    }
}
