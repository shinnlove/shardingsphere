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

package org.apache.shardingsphere.infra.binder.context.segment.select.projection.engine;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.binder.context.segment.select.groupby.GroupByContext;
import org.apache.shardingsphere.infra.binder.context.segment.select.orderby.OrderByContext;
import org.apache.shardingsphere.infra.binder.context.segment.select.orderby.OrderByItem;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.DerivedColumn;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.Projection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.ProjectionsContext;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.ColumnProjection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.DerivedProjection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.ShorthandProjection;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionsSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.order.item.ColumnOrderByItemSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.order.item.IndexOrderByItemSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.order.item.OrderByItemSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.order.item.TextOrderByItemSegment;
import org.apache.shardingsphere.sql.parser.statement.core.util.SQLUtils;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.LinkedList;

/**
 * SQL 绑定中的{@code ProjectionsContextEngine}，保存{@code projectionEngine}。
 * Projections context engine.
 */
public final class ProjectionsContextEngine {
    
    private final ProjectionEngine projectionEngine;
    
    /**
     * 初始化 {@code projectionEngine}，由 {@code ProjectionEngine} 承担该对象内的相应职责.
     *
     * @param databaseType 数据库方言类型
     */
    public ProjectionsContextEngine(final DatabaseType databaseType) {
        projectionEngine = new ProjectionEngine(databaseType);
    }
    
    /**
     * 处理 {@code createProjectionsContext} 时使用 {@link ProjectionsContext}。
     * Create projections context.
     *
     * @param projectionsSegment projection segments
     * @param groupByContext 分组依据上下文 (group by context)
     * @param orderByContext 顺序依据上下文 (order by context)
     * @return projections context
     */
    public ProjectionsContext createProjectionsContext(final ProjectionsSegment projectionsSegment, final GroupByContext groupByContext, final OrderByContext orderByContext) {
        Collection<Projection> projections = getProjections(projectionsSegment);
        ProjectionsContext result = new ProjectionsContext(projectionsSegment.getStartIndex(), projectionsSegment.getStopIndex(), projectionsSegment.isDistinctRow(), projections);
        result.getProjections().addAll(getDerivedGroupByColumns(groupByContext, projections));
        result.getProjections().addAll(getDerivedOrderByColumns(orderByContext, projections));
        return result;
    }
    
    /**
     * 上层入口见 {@link #createProjectionsContext}.
     *
     * @param projectionsSegment projections segment
     * @return 结果
     */
    private Collection<Projection> getProjections(final ProjectionsSegment projectionsSegment) {
        Collection<Projection> result = new LinkedList<>();
        for (ProjectionSegment each : projectionsSegment.getProjections()) {
            projectionEngine.createProjection(each).ifPresent(result::add);
        }
        return result;
    }
    
    private Collection<Projection> getDerivedGroupByColumns(final GroupByContext groupByContext, final Collection<Projection> projections) {
        return getDerivedOrderColumns(groupByContext.getItems(), DerivedColumn.GROUP_BY_ALIAS, projections);
    }
    
    private Collection<Projection> getDerivedOrderByColumns(final OrderByContext orderByContext, final Collection<Projection> projections) {
        return getDerivedOrderColumns(orderByContext.getItems(), DerivedColumn.ORDER_BY_ALIAS, projections);
    }
    
    /**
     * 处理 {@code getDerivedOrderColumns} 时使用 {@link DerivedProjection}、{@link IdentifierValue}.
     *
     * @param orderItems 顺序条目集合
     * @param derivedColumn derived column
     * @param projections projections
     * @return 结果
     */
    private Collection<Projection> getDerivedOrderColumns(final Collection<OrderByItem> orderItems, final DerivedColumn derivedColumn, final Collection<Projection> projections) {
        Collection<Projection> result = new LinkedList<>();
        int derivedColumnOffset = 0;
        for (OrderByItem each : orderItems) {
            if (containsProjection(each.getSegment(), projections)) {
                continue;
            }
            String expression = ((TextOrderByItemSegment) each.getSegment()).getText();
            if (null == expression) {
                continue;
            }
            result.add(new DerivedProjection(expression, new IdentifierValue(derivedColumn.getDerivedColumnAlias(derivedColumnOffset++)), each.getSegment()));
        }
        return result;
    }
    
    /**
     * {@code orderByItem} 属于 {@code IndexOrderByItemSegment}时返回 {@code true}.
     *
     * @param orderByItem 顺序依据条目
     * @param projections projections
     * @return 条件满足时返回 true
     */
    private boolean containsProjection(final OrderByItemSegment orderByItem, final Collection<Projection> projections) {
        if (orderByItem instanceof IndexOrderByItemSegment) {
            return true;
        }
        String normalizedText = SQLUtils.getExactlyValue(((TextOrderByItemSegment) orderByItem).getText());
        if (null == normalizedText) {
            return false;
        }
        for (Projection each : projections) {
            if (orderByItem instanceof ColumnOrderByItemSegment && isSameColumn(each, ((ColumnOrderByItemSegment) orderByItem).getColumn(), normalizedText)) {
                return true;
            }
            if (isSameAlias(each, normalizedText) || isSameQualifiedName(each, normalizedText)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 列集合为空时返回 {@code false}.
     *
     * @param projection 投影
     * @param columnSegment 列片段
     * @param normalizedText normalized text
     * @return 条件满足时返回 true
     */
    private boolean isSameColumn(final Projection projection, final ColumnSegment columnSegment, final String normalizedText) {
        Collection<ColumnProjection> columns = getColumnProjections(projection);
        if (columns.isEmpty()) {
            return false;
        }
        boolean columnSegmentPresent = columnSegment.getOwner().isPresent();
        for (ColumnProjection each : columns) {
            if (columnSegmentPresent ? isSameQualifiedName(each, normalizedText) : isSameName(each, normalizedText)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 上层入口见 {@link #isSameColumn}.
     *
     * @param projection 投影
     * @return 结果
     */
    private Collection<ColumnProjection> getColumnProjections(final Projection projection) {
        Collection<ColumnProjection> result = new LinkedList<>();
        if (projection instanceof ColumnProjection) {
            result.add((ColumnProjection) projection);
        }
        if (projection instanceof ShorthandProjection) {
            result.addAll(((ShorthandProjection) projection).getColumnProjections());
        }
        return result;
    }
    
    private boolean isSameName(final ColumnProjection projection, final String normalizedText) {
        return normalizedText.equalsIgnoreCase(projection.getName().getValue());
    }
    
    private boolean isSameAlias(final Projection projection, final String normalizedText) {
        return projection.getAlias().isPresent() && normalizedText.equalsIgnoreCase(SQLUtils.getExactlyValue(projection.getAlias().get().getValue()));
    }
    
    /**
     * 由 {@link #containsProjection} 和 {@link #isSameColumn} 复用该处理步骤.
     *
     * @param projection 投影
     * @param normalizedText normalized text
     * @return 条件满足时返回 true
     */
    private boolean isSameQualifiedName(final Projection projection, final String normalizedText) {
        return normalizedText.equalsIgnoreCase(SQLUtils.getExactlyValue(projection.getExpression()));
    }
}
