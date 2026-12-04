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

package org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.enums.AggregationType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.WindowItemSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 用 {@code AggregationProjectionSegment} 表示该语法片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Aggregation projection segment.
 */
@RequiredArgsConstructor
@Getter
public class AggregationProjectionSegment implements ProjectionSegment, AliasAvailable, ExpressionSegment {
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final AggregationType type;
    
    private final String expression;
    
    private final String separator;
    
    /** 参数列表.  */
    private final Collection<ExpressionSegment> parameters = new LinkedList<>();
    
    @Setter
    private AliasSegment alias;
    
    @Setter
    private WindowItemSegment window;
    
    @Setter
    private ExpressionSegment filter;
    
    public AggregationProjectionSegment(final int startIndex, final int stopIndex, final AggregationType type, final String expression) {
        this(startIndex, stopIndex, type, expression, null);
    }
    
    /**
     * 取得结果列标签.
     *
     * @see ProjectionSegment#getColumnLabel
     */
    @Override
    public String getColumnLabel() {
        return getAliasName().orElse(expression);
    }
    
    /**
     * 取得别名名称.
     *
     * @see AliasAvailable#getAliasName
     */
    @Override
    public final Optional<String> getAliasName() {
        return null == alias ? Optional.empty() : Optional.ofNullable(alias.getIdentifier().getValue());
    }
    
    /**
     * 使用 Optional 表示查找结果.底层值为空时返回 Optional.empty().
     *
     * @see AliasAvailable#getAlias
     */
    @Override
    public final Optional<IdentifierValue> getAlias() {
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
     * 返回表达式.
     *
     * @see ExpressionSegment#getText
     */
    @Override
    public String getText() {
        return expression;
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果.
     *
     * @return 本次调用返回的 {@code Optional<String>}
     */
    public Optional<String> getSeparator() {
        return Optional.ofNullable(separator);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get window.
     *
     * @return window
     */
    public Optional<WindowItemSegment> getWindow() {
        return Optional.ofNullable(window);
    }
    
    /**
     * 取得聚合函数的 FILTER 谓词，语句中省略该子句时返回 Optional.empty()。
     * Get aggregate filter predicate.
     *
     * @return aggregate filter predicate
     */
    public Optional<ExpressionSegment> getFilter() {
        return Optional.ofNullable(filter);
    }
    
}
