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

package org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.constraint;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.AlterDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.CreateDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.index.IndexSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 用 {@code ConstraintDefinitionSegment} 表示该语法片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Constraint definition segment.
 */
@RequiredArgsConstructor
@Getter
@Setter
public final class ConstraintDefinitionSegment implements CreateDefinitionSegment, AlterDefinitionSegment {
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final Collection<ColumnSegment> primaryKeyColumns = new LinkedList<>();
    
    private final Collection<ColumnSegment> indexColumns = new LinkedList<>();
    
    private final Collection<ColumnSegment> columnReferences = new LinkedList<>();
    
    private final Collection<ColumnSegment> referencedColumns = new LinkedList<>();
    
    private ConstraintSegment constraintName;
    
    private IndexSegment indexName;
    
    private SimpleTableSegment referencedTable;
    
    private boolean uniqueKey;
    
    private boolean primaryKey;
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get constraint name.
     *
     * @return constraint name.
     */
    public Optional<ConstraintSegment> getConstraintName() {
        return Optional.ofNullable(constraintName);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get index name.
     *
     * @return index name
     */
    public Optional<IndexSegment> getIndexName() {
        return Optional.ofNullable(indexName);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get referenced table.
     *
     * @return referenced table
     */
    public Optional<SimpleTableSegment> getReferencedTable() {
        return Optional.ofNullable(referencedTable);
    }
}
