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
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Optional;

/**
 * SQL 解析中的{@code CollectionTableSegment}，保存{@code expressionSegment}、{@code alias}.
 */
@RequiredArgsConstructor
@Getter
public final class CollectionTableSegment implements TableSegment {
    
    private final ExpressionSegment expressionSegment;
    
    @Setter
    private AliasSegment alias;
    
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
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#getAliasSegment
     */
    @Override
    public Optional<AliasSegment> getAliasSegment() {
        return Optional.ofNullable(alias);
    }
    
    /**
     * 委托给 {@code expressionSegment.getStartIndex} 并返回其结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.SQLSegment#getStartIndex
     */
    @Override
    public int getStartIndex() {
        return expressionSegment.getStartIndex();
    }
    
    /**
     * 委托给 {@code expressionSegment.getStopIndex} 并返回其结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.SQLSegment#getStopIndex
     */
    @Override
    public int getStopIndex() {
        return expressionSegment.getStopIndex();
    }
}
