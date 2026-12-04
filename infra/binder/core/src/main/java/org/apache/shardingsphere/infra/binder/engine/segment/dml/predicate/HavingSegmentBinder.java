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

package org.apache.shardingsphere.infra.binder.engine.segment.dml.predicate;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.binder.engine.segment.SegmentType;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.expression.ExpressionSegmentBinder;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.TableSegmentBinderContext;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinderContext;
import org.apache.shardingsphere.infra.exception.kernel.metadata.ColumnNotFoundException;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.HavingSegment;

/**
 * 为 {@code HavingSegment} 建立名称绑定，将解析得到的结构与当前绑定上下文对应起来。
 * Having segment binder.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HavingSegmentBinder {
    
    /**
     * 创建 {@link HavingSegment} 作为返回值。
     * Bind having segment.
     *
     * @param segment 语句片段 (having segment)
     * @param binderContext 名称绑定上下文 (SQL statement binder context)
     * @param currentTableBinderContexts current table binder contexts
     * @param tableBinderContexts table binder contexts
     * @param outerTableBinderContexts outer table binder contexts
     * @return bound having segment
     */
    public static HavingSegment bind(final HavingSegment segment, final SQLStatementBinderContext binderContext,
                                     final Multimap<CaseInsensitiveString, TableSegmentBinderContext> currentTableBinderContexts,
                                     final Multimap<CaseInsensitiveString, TableSegmentBinderContext> tableBinderContexts,
                                     final Multimap<CaseInsensitiveString, TableSegmentBinderContext> outerTableBinderContexts) {
        return new HavingSegment(segment.getStartIndex(), segment.getStopIndex(), bind(binderContext, currentTableBinderContexts, tableBinderContexts, outerTableBinderContexts, segment.getExpr()));
    }
    
    /**
     * 结合绑定上下文处理 {@code SQLStatementBinderContext}，为下游补齐能够从元数据取得的语义信息.
     *
     * @param binderContext 名称绑定上下文
     * @param currentTableBinderContexts current table binder contexts
     * @param tableBinderContexts table binder contexts
     * @param outerTableBinderContexts outer table binder contexts
     * @param expressionSegment 表达式片段
     * @return {@code ExpressionSegment} 类型的结果
     */
    private static ExpressionSegment bind(final SQLStatementBinderContext binderContext, final Multimap<CaseInsensitiveString, TableSegmentBinderContext> currentTableBinderContexts,
                                          final Multimap<CaseInsensitiveString, TableSegmentBinderContext> tableBinderContexts,
                                          final Multimap<CaseInsensitiveString, TableSegmentBinderContext> outerTableBinderContexts, final ExpressionSegment expressionSegment) {
        Multimap<CaseInsensitiveString, TableSegmentBinderContext> newOuterTableBinderContexts = LinkedHashMultimap.create();
        newOuterTableBinderContexts.putAll(outerTableBinderContexts);
        newOuterTableBinderContexts.putAll(tableBinderContexts);
        try {
            return ExpressionSegmentBinder.bind(expressionSegment, SegmentType.HAVING, binderContext, currentTableBinderContexts, newOuterTableBinderContexts);
        } catch (final ColumnNotFoundException ignored) {
            return ExpressionSegmentBinder.bind(expressionSegment, SegmentType.HAVING, binderContext, tableBinderContexts, newOuterTableBinderContexts);
        }
    }
}
