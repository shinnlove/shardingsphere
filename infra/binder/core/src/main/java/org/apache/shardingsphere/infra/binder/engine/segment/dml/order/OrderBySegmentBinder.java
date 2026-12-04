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

package org.apache.shardingsphere.infra.binder.engine.segment.dml.order;

import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.google.common.collect.Multimap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.binder.engine.segment.SegmentType;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.from.context.TableSegmentBinderContext;
import org.apache.shardingsphere.infra.binder.engine.segment.dml.order.item.OrderByItemSegmentBinder;
import org.apache.shardingsphere.infra.binder.engine.statement.SQLStatementBinderContext;
import org.apache.shardingsphere.infra.exception.kernel.metadata.ColumnNotFoundException;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.order.OrderBySegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.order.item.OrderByItemSegment;

import java.util.Collection;
import java.util.LinkedList;

/**
 * 为 {@code OrderBySegment} 建立名称绑定，将解析得到的结构与当前绑定上下文对应起来。
 * Order by segment binder.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OrderBySegmentBinder {
    
    /**
     * 结合绑定上下文处理 {@code OrderBySegment}，为下游补齐能够从元数据取得的语义信息。
     * Bind order by segment.
     *
     * @param segment 语句片段 (order by segment)
     * @param binderContext 名称绑定上下文 (SQL statement binder context)
     * @param currentTableBinderContexts current table binder contexts
     * @param tableBinderContexts table binder contexts
     * @param outerTableBinderContexts outer table binder contexts
     * @return bound order by segment
     */
    public static OrderBySegment bind(final OrderBySegment segment, final SQLStatementBinderContext binderContext,
                                      final Multimap<CaseInsensitiveString, TableSegmentBinderContext> currentTableBinderContexts,
                                      final Multimap<CaseInsensitiveString, TableSegmentBinderContext> tableBinderContexts,
                                      final Multimap<CaseInsensitiveString, TableSegmentBinderContext> outerTableBinderContexts) {
        Multimap<CaseInsensitiveString, TableSegmentBinderContext> previousTableBinderContexts = binderContext.getOrderByFromTableBinderContexts();
        binderContext.setOrderByFromTableBinderContexts(tableBinderContexts);
        try {
            Collection<OrderByItemSegment> boundOrderByItems = new LinkedList<>();
            for (OrderByItemSegment each : segment.getOrderByItems()) {
                boundOrderByItems.add(bind(binderContext, currentTableBinderContexts, tableBinderContexts, outerTableBinderContexts, each));
            }
            return new OrderBySegment(segment.getStartIndex(), segment.getStopIndex(), boundOrderByItems);
        } finally {
            binderContext.setOrderByFromTableBinderContexts(previousTableBinderContexts);
        }
    }
    
    /**
     * 结合绑定上下文处理 {@code SQLStatementBinderContext}，为下游补齐能够从元数据取得的语义信息.
     *
     * @param binderContext 名称绑定上下文
     * @param currentTableBinderContexts current table binder contexts
     * @param tableBinderContexts table binder contexts
     * @param outerTableBinderContexts outer table binder contexts
     * @param orderByItemSegment 顺序依据条目片段
     * @return {@code OrderByItemSegment} 类型的结果
     */
    private static OrderByItemSegment bind(final SQLStatementBinderContext binderContext, final Multimap<CaseInsensitiveString, TableSegmentBinderContext> currentTableBinderContexts,
                                           final Multimap<CaseInsensitiveString, TableSegmentBinderContext> tableBinderContexts,
                                           final Multimap<CaseInsensitiveString, TableSegmentBinderContext> outerTableBinderContexts, final OrderByItemSegment orderByItemSegment) {
        try {
            return OrderByItemSegmentBinder.bind(orderByItemSegment, binderContext, currentTableBinderContexts, outerTableBinderContexts, SegmentType.ORDER_BY);
        } catch (final ColumnNotFoundException ignored) {
            return OrderByItemSegmentBinder.bind(orderByItemSegment, binderContext, tableBinderContexts, outerTableBinderContexts, SegmentType.ORDER_BY);
        }
    }
}
