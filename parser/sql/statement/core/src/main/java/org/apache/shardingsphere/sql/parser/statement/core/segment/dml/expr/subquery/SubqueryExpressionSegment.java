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

package org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.subquery;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.SimpleExpressionSegment;

/**
 * SQL 解析中的{@code SubqueryExpressionSegment}，保存{@code subquery}。
 * Subquery expression segment.
 */
@RequiredArgsConstructor
@Getter
public final class SubqueryExpressionSegment implements SimpleExpressionSegment {
    
    private final SubquerySegment subquery;
    
    /**
     * 委托给 {@code subquery.getStartIndex} 并返回其结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.SQLSegment#getStartIndex
     */
    @Override
    public int getStartIndex() {
        return subquery.getStartIndex();
    }
    
    /**
     * 委托给 {@code subquery.getStopIndex} 并返回其结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.SQLSegment#getStopIndex
     */
    @Override
    public int getStopIndex() {
        return subquery.getStopIndex();
    }
    
    /**
     * 取 {@code subquery.getText} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment#getText
     */
    @Override
    public String getText() {
        return subquery.getText();
    }
}
