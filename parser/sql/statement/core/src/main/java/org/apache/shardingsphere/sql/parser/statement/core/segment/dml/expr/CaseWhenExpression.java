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

import java.util.Collection;

/**
 * 在语法树中表示 {@code CASE WHEN EXPRESSION} 片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Case when expression.
 */
@RequiredArgsConstructor
@Getter
public final class CaseWhenExpression implements ExpressionSegment {
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final ExpressionSegment caseExpr;
    
    private final Collection<ExpressionSegment> whenExprs;
    
    private final Collection<ExpressionSegment> thenExprs;
    
    private final ExpressionSegment elseExpr;
    
    private final String text;
    
    /**
     * 构造时同时保存片段起始位置与片段结束位置.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param caseExpr case expr
     * @param whenExprs when exprs
     * @param thenExprs then exprs
     * @param elseExpr else expr
     */
    public CaseWhenExpression(final int startIndex, final int stopIndex, final ExpressionSegment caseExpr, final Collection<ExpressionSegment> whenExprs,
                              final Collection<ExpressionSegment> thenExprs, final ExpressionSegment elseExpr) {
        this.startIndex = startIndex;
        this.stopIndex = stopIndex;
        this.caseExpr = caseExpr;
        this.whenExprs = whenExprs;
        this.thenExprs = thenExprs;
        this.elseExpr = elseExpr;
        text = null == caseExpr ? "" : caseExpr.getText();
    }
}
