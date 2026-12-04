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

package org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.LinkedList;

/**
 * 在语法树中表示 {@code IN EXPRESSION} 片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * In expression.
 */
@RequiredArgsConstructor
@Getter
@Setter
public final class InExpression implements ExpressionSegment {
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final ExpressionSegment left;
    
    private final ExpressionSegment right;
    
    private final boolean not;
    
    /**
     * 取得表达式列表。
     * Get expression list from right.
     *
     * @return expression list.
     */
    public Collection<ExpressionSegment> getExpressionList() {
        Collection<ExpressionSegment> result = new LinkedList<>();
        if (right instanceof ListExpression) {
            result.addAll(((ListExpression) right).getItems());
        } else {
            result.add(this);
        }
        return result;
    }
    
    /**
     * 取得文本.
     *
     * @see ExpressionSegment#getText
     */
    @Override
    public String getText() {
        String operator = not ? " NOT IN " : " IN ";
        return left.getText() + operator + right.getText();
    }
}
