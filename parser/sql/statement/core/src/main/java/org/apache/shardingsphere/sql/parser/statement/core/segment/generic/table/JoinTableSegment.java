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
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 用 {@code JoinTableSegment} 表示该语法片段.原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来.
 */
@Getter
@Setter
public final class JoinTableSegment implements TableSegment {
    
    /** 片段起始位置.  */
    private int startIndex;
    
    /** 片段结束位置.  */
    private int stopIndex;
    
    private AliasSegment alias;
    
    private AliasSegment usingAlias;
    
    private TableSegment left;
    
    private boolean natural;
    
    private String joinType;
    
    private String joinHint;
    
    private TableSegment right;
    
    private ExpressionSegment condition;
    
    private Collection<ExpressionSegment> leftQueryPartitionListSegments = new LinkedList<>();
    
    private Collection<ExpressionSegment> rightQueryPartitionListSegments = new LinkedList<>();
    
    private List<ColumnSegment> using = Collections.emptyList();
    
    private List<ColumnSegment> derivedUsing = Collections.emptyList();
    
    private Collection<ProjectionSegment> derivedJoinTableProjectionSegments = new LinkedList<>();
    
    /**
     * 取得别名名称.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#getAliasName
     */
    @Override
    public Optional<String> getAliasName() {
        return null == alias ? Optional.empty() : Optional.ofNullable(alias.getIdentifier().getValue());
    }
    
    /**
     * 使用 Optional 表示查找结果.底层值为空时返回 Optional.empty().
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#getAlias
     */
    @Override
    public Optional<IdentifierValue> getAlias() {
        return Optional.ofNullable(alias).map(AliasSegment::getIdentifier);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get alias segment.
     *
     * @return alias segment
     */
    public Optional<AliasSegment> getAliasSegment() {
        return Optional.ofNullable(alias);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get the alias of the USING columns.
     *
     * @return USING alias segment
     */
    public Optional<AliasSegment> getUsingAliasSegment() {
        return Optional.ofNullable(usingAlias);
    }
}
