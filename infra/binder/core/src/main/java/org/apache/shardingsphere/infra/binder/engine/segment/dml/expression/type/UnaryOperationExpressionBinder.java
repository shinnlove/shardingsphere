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

package org.apache.shardingsphere.infra.binder.engine.segment.dml.expression.type;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.google.common.collect.Multimap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.binder.engine.segment.SegmentType;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.expression.ExpressionSegmentBinder;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.TableSegmentBinderContext;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinderContext;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.UnaryOperationExpression;

/**
 * 为 {@code UNARY OPERATION EXPRESSION} 建立名称绑定，将解析得到的结构与当前绑定上下文对应起来。
 * Unary operation expression binder.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UnaryOperationExpressionBinder {
    
    /**
     * 结合绑定上下文处理 {@code UNARY OPERATION EXPRESSION}，为下游补齐能够从元数据取得的语义信息。
     * Bind unary operation expression segment.
     *
     * @param segment 语句片段 (unary operation expression)
     * @param parentSegmentType 父级片段类型 (parent segment type)
     * @param binderContext 名称绑定上下文 (SQL statement binder context)
     * @param tableBinderContexts table binder contexts
     * @param outerTableBinderContexts outer table binder contexts
     * @return bound unary operation expression
     */
    public static UnaryOperationExpression bind(final UnaryOperationExpression segment, final SegmentType parentSegmentType,
                                                final SQLStatementBinderContext binderContext, final Multimap<CaseInsensitiveString, TableSegmentBinderContext> tableBinderContexts,
                                                final Multimap<CaseInsensitiveString, TableSegmentBinderContext> outerTableBinderContexts) {
        ExpressionSegment boundExpression = ExpressionSegmentBinder.bind(segment.getExpression(), parentSegmentType, binderContext, tableBinderContexts, outerTableBinderContexts);
        return new UnaryOperationExpression(segment.getStartIndex(), segment.getStopIndex(), boundExpression, segment.getOperator(), segment.getText());
    }
}
