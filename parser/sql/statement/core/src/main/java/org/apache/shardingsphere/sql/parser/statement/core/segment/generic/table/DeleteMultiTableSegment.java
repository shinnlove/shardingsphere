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

package org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table;

import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 用 {@code DeleteMultiTableSegment} 表示该语法片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Delete multi table segment.
 */
@Getter
@Setter
public final class DeleteMultiTableSegment implements TableSegment {
    
    /** 片段起始位置.  */
    private int startIndex;
    
    /** 片段结束位置.  */
    private int stopIndex;
    
    private List<SimpleTableSegment> actualDeleteTables = new LinkedList<>();
    
    private TableSegment relationTable;
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#getAliasName
     */
    @Override
    public Optional<String> getAliasName() {
        return Optional.empty();
    }
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#getAlias
     */
    @Override
    public Optional<IdentifierValue> getAlias() {
        return Optional.empty();
    }
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#getAliasSegment
     */
    @Override
    public Optional<AliasSegment> getAliasSegment() {
        return Optional.empty();
    }
    
    /**
     * 此节点忽略传入的别名，调用后原状态不变.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#setAlias
     */
    @Override
    public void setAlias(final AliasSegment alias) {
    }
}
