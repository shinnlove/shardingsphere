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

package org.apache.shardingsphere.infra.binder.context.statement.type.dml;

import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.infra.binder.context.available.WhereContextAvailable;
import org.apache.shardingsphere.infra.binder.context.aware.ParameterAware;
import org.apache.shardingsphere.infra.binder.context.segment.select.groupby.GroupByContext;
import org.apache.shardingsphere.infra.binder.context.segment.select.orderby.OrderByContext;
import org.apache.shardingsphere.infra.binder.context.segment.select.pagination.PaginationContext;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.ProjectionsContext;
import org.apache.shardingsphere.infra.binder.context.segment.table.TablesContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.sql.parser.statement.core.enums.SubqueryType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BinaryOperationExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.bound.ColumnSegmentBoundInfo;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.TableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 通过 {@code SelectStatementContext} 提供该语句在绑定阶段所需的上下文，供规则处理已解析的语句。可在 {@link org.apache.shardingsphere.infra.binder.context.statement.type.ddl.AlterViewStatementContext#createSelectStatementContext}
 * 查看构造位置。
 * Select SQL statement context.
 */
@Getter
@Setter
public final class SelectStatementContext implements SQLStatementContext, WhereContextAvailable, ParameterAware {
    
    private final SelectStatementBaseContext baseContext;
    
    private SelectStatementBindingContext bindingContext;
    
    public SelectStatementContext(final SelectStatement sqlStatement, final ShardingSphereMetaData metaData,
                                  final String currentDatabaseName, final Collection<TableSegment> inheritedTables) {
        baseContext = new SelectStatementBaseContext(sqlStatement, metaData, currentDatabaseName, inheritedTables);
        bindingContext = new SelectStatementBindingContext(Collections.emptyList(), baseContext);
    }
    
    /**
     * 取 {@code baseContext.isContainsJoinQuery} 的返回值作为本次调用结果。
     * Judge whether contains join query or not.
     *
     * @return whether contains join query or not
     */
    public boolean isContainsJoinQuery() {
        return baseContext.isContainsJoinQuery();
    }
    
    /**
     * 取 {@code baseContext.isContainsSubquery} 的返回值作为本次调用结果。
     * Judge whether contains subquery or not.
     *
     * @return whether contains subquery or not
     */
    public boolean isContainsSubquery() {
        return baseContext.isContainsSubquery();
    }
    
    /**
     * 取 {@code baseContext.isContainsHaving} 的返回值作为本次调用结果。
     * Judge whether contains having or not.
     *
     * @return whether contains having or not
     */
    public boolean isContainsHaving() {
        return baseContext.isContainsHaving();
    }
    
    /**
     * 取 {@code baseContext.isContainsCombine} 的返回值作为本次调用结果。
     * Judge whether contains combine or not.
     *
     * @return whether contains combine or not
     */
    public boolean isContainsCombine() {
        return baseContext.isContainsCombine();
    }
    
    /**
     * 取 {@code baseContext.isContainsDollarParameterMarker} 的返回值作为本次调用结果。
     * Judge whether contains dollar parameter marker or not.
     *
     * @return whether contains dollar parameter marker or not
     */
    public boolean isContainsDollarParameterMarker() {
        return baseContext.isContainsDollarParameterMarker();
    }
    
    /**
     * 取 {@code baseContext.isContainsPartialDistinctAggregation} 的返回值作为本次调用结果。
     * Judge whether contains partial distinct aggregation.
     *
     * @return whether contains partial distinct aggregation
     */
    public boolean isContainsPartialDistinctAggregation() {
        return baseContext.isContainsPartialDistinctAggregation();
    }
    
    /**
     * 将调用交给 {@code baseContext.setIndexes}。
     * Set indexes.
     *
     * @param columnLabelIndexMap 结果列标签索引映射 (map for column label and index)
     */
    public void setIndexes(final Map<String, Integer> columnLabelIndexMap) {
        baseContext.setIndexes(columnLabelIndexMap);
    }
    
    /**
     * 取 {@code baseContext.isSameGroupByAndOrderByItems} 的返回值作为本次调用结果。
     * Judge group by and order by sequence is same or not.
     *
     * @return group by and order by sequence is same or not
     */
    public boolean isSameGroupByAndOrderByItems() {
        return baseContext.isSameGroupByAndOrderByItems();
    }
    
    /**
     * 取 {@code baseContext.findColumnBoundInfo} 的返回值作为本次调用结果。
     * Find column bound info.
     *
     * @param columnIndex 列下标 (column index)
     * @return column bound info
     */
    public Optional<ColumnSegmentBoundInfo> findColumnBoundInfo(final int columnIndex) {
        return baseContext.findColumnBoundInfo(columnIndex);
    }
    
    /**
     * 取 {@code baseContext.containsTableSubquery} 的返回值作为本次调用结果。
     * Judge whether sql statement contains table subquery segment or not.
     *
     * @return whether sql statement contains table subquery segment or not
     */
    public boolean containsTableSubquery() {
        return baseContext.containsTableSubquery();
    }
    
    /**
     * 取 {@code baseContext.containsDerivedProjections} 的返回值作为本次调用结果。
     * Judge whether contains derived projections.
     *
     * @return contains derived projections or not
     */
    public boolean containsDerivedProjections() {
        return baseContext.containsDerivedProjections();
    }
    
    /**
     * 将调用交给 {@code baseContext.setSubqueryType}。
     * Set subquery type.
     *
     * @param subqueryType 子查询类型 (subquery type)
     */
    public void setSubqueryType(final SubqueryType subqueryType) {
        baseContext.setSubqueryType(subqueryType);
    }
    
    /**
     * 取 {@code baseContext.getSubqueryType} 的返回值作为本次调用结果。
     * Get subquery type.
     *
     * @return subquery type
     */
    public SubqueryType getSubqueryType() {
        return baseContext.getSubqueryType();
    }
    
    /**
     * 取 {@code baseContext.getSubqueryContexts} 的返回值作为本次调用结果。
     * Get subquery contexts.
     *
     * @return subquery contexts
     */
    public Map<Integer, SelectStatementContext> getSubqueryContexts() {
        return baseContext.getSubqueryContexts();
    }
    
    /**
     * 取 {@code baseContext.getProjectionsContext} 的返回值作为本次调用结果。
     * Get projections context.
     *
     * @return projections context
     */
    public ProjectionsContext getProjectionsContext() {
        return baseContext.getProjectionsContext();
    }
    
    /**
     * 取 {@code baseContext.getGroupByContext} 的返回值作为本次调用结果。
     * Get group by context.
     *
     * @return group by context
     */
    public GroupByContext getGroupByContext() {
        return baseContext.getGroupByContext();
    }
    
    /**
     * 取 {@code baseContext.getOrderByContext} 的返回值作为本次调用结果。
     * Get order by context.
     *
     * @return order by context
     */
    public OrderByContext getOrderByContext() {
        return baseContext.getOrderByContext();
    }
    
    /**
     * 将调用交给 {@code baseContext.setNeedAggregateRewrite}。
     * Set need aggregate rewrite.
     *
     * @param needAggregateRewrite need aggregate rewrite
     */
    public void setNeedAggregateRewrite(final boolean needAggregateRewrite) {
        baseContext.setNeedAggregateRewrite(needAggregateRewrite);
    }
    
    /**
     * 取 {@code baseContext.isNeedAggregateRewrite} 的返回值作为本次调用结果。
     * Judge whether need aggregate rewrite or not.
     *
     * @return whether need aggregate rewrite or not
     */
    public boolean isNeedAggregateRewrite() {
        return baseContext.isNeedAggregateRewrite();
    }
    
    /**
     * 取 {@code baseContext.isContainsEnhancedTable} 的返回值作为本次调用结果。
     * Judge whether contains enhanced table or not.
     *
     * @return whether contains enhanced table or not
     */
    public boolean isContainsEnhancedTable() {
        return baseContext.isContainsEnhancedTable();
    }
    
    /**
     * 取 {@code bindingContext.getPaginationContext} 的返回值作为本次调用结果。
     * Get pagination context.
     *
     * @return pagination context
     */
    public PaginationContext getPaginationContext() {
        return bindingContext.getPaginationContext();
    }
    
    /**
     * 取 {@code baseContext.getWhereSegments} 的返回值作为本次调用结果.
     *
     * @see WhereContextAvailable#getWhereSegments
     */
    @Override
    public Collection<WhereSegment> getWhereSegments() {
        return baseContext.getWhereSegments();
    }
    
    /**
     * 取 {@code baseContext.getColumnSegments} 的返回值作为本次调用结果.
     *
     * @see WhereContextAvailable#getColumnSegments
     */
    @Override
    public Collection<ColumnSegment> getColumnSegments() {
        return baseContext.getColumnSegments();
    }
    
    /**
     * 取 {@code baseContext.getJoinConditions} 的返回值作为本次调用结果.
     *
     * @see WhereContextAvailable#getJoinConditions
     */
    @Override
    public Collection<BinaryOperationExpression> getJoinConditions() {
        return baseContext.getJoinConditions();
    }
    
    /**
     * 取 {@code baseContext.getSqlStatement} 的返回值作为本次调用结果.
     *
     * @see SQLStatementContext#getSqlStatement
     */
    @Override
    public SelectStatement getSqlStatement() {
        return baseContext.getSqlStatement();
    }
    
    /**
     * 取 {@code baseContext.getTablesContext} 的返回值作为本次调用结果.
     *
     * @see SQLStatementContext#getTablesContext
     */
    @Override
    public TablesContext getTablesContext() {
        return baseContext.getTablesContext();
    }
    
    /**
     * 在此实现中调用 {@code isEmpty}.
     *
     * @see ParameterAware#bindParameters
     */
    @Override
    public void bindParameters(final List<Object> params) {
        if (!params.isEmpty()) {
            bindingContext = new SelectStatementBindingContext(params, baseContext);
        }
    }
}
