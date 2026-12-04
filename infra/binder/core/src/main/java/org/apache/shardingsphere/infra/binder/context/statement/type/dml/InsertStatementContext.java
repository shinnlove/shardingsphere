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
import org.apache.shardingsphere.infra.binder.context.available.WhereContextAvailable;
import org.apache.shardingsphere.infra.binder.context.aware.ParameterAware;
import org.apache.shardingsphere.infra.binder.context.segment.insert.keygen.GeneratedKeyContext;
import org.apache.shardingsphere.infra.binder.context.segment.insert.values.InsertSelectContext;
import org.apache.shardingsphere.infra.binder.context.segment.insert.values.InsertValueContext;
import org.apache.shardingsphere.infra.binder.context.segment.insert.values.OnDuplicateUpdateContext;
import org.apache.shardingsphere.infra.binder.context.segment.table.TablesContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BinaryOperationExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.InsertStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 通过 {@code InsertStatementContext} 提供该语句在绑定阶段所需的上下文，供规则处理已解析的语句。可在 {@link org.apache.shardingsphere.infra.binder.context.SQLStatementContextFactory#getDMLStatementContext} 查看构造位置。
 * Insert SQL statement context.
 */
@Getter
public final class InsertStatementContext implements SQLStatementContext, ParameterAware, WhereContextAvailable {
    
    private final InsertStatementBaseContext baseContext;
    
    private InsertStatementBindingContext bindingContext;
    
    public InsertStatementContext(final InsertStatement sqlStatement, final ShardingSphereMetaData metaData, final String currentDatabaseName) {
        baseContext = new InsertStatementBaseContext(sqlStatement, metaData, currentDatabaseName);
        bindingContext = new InsertStatementBindingContext(baseContext, Collections.emptyList(), metaData, currentDatabaseName);
    }
    
    /**
     * 取 {@code baseContext.getDescendingColumnNames} 的返回值作为本次调用结果。
     * Get column names for descending order.
     *
     * @return column names for descending order
     */
    public Iterator<String> getDescendingColumnNames() {
        return baseContext.getDescendingColumnNames();
    }
    
    /**
     * 取 {@code bindingContext.getGroupedParameters} 的返回值作为本次调用结果。
     * Get grouped parameters.
     *
     * @return grouped parameters
     */
    public List<List<Object>> getGroupedParameters() {
        return bindingContext.getGroupedParameters();
    }
    
    /**
     * 取 {@code bindingContext.getOnDuplicateKeyUpdateParameters} 的返回值作为本次调用结果。
     * Get on duplicate key update parameters.
     *
     * @return on duplicate key update parameters
     */
    public List<Object> getOnDuplicateKeyUpdateParameters() {
        return bindingContext.getOnDuplicateKeyUpdateParameters();
    }
    
    /**
     * 取 {@code bindingContext.getGeneratedKeyContext} 的返回值作为本次调用结果。
     * Get generated key context.
     *
     * @return generated key context
     */
    public Optional<GeneratedKeyContext> getGeneratedKeyContext() {
        return bindingContext.getGeneratedKeyContext();
    }
    
    /**
     * 取 {@code baseContext.containsInsertColumns} 的返回值作为本次调用结果。
     * Judge whether contains insert columns.
     *
     * @return contains insert columns or not
     */
    public boolean containsInsertColumns() {
        return baseContext.containsInsertColumns();
    }
    
    /**
     * 取 {@code baseContext.getValueListCount} 的返回值作为本次调用结果。
     * Get value list count.
     *
     * @return value list count
     */
    public int getValueListCount() {
        return baseContext.getValueListCount();
    }
    
    /**
     * 取 {@code baseContext.getInsertColumnNames} 的返回值作为本次调用结果。
     * Get insert column names.
     *
     * @return column names collection
     */
    public List<String> getInsertColumnNames() {
        return baseContext.getInsertColumnNames();
    }
    
    /**
     * 取 {@code bindingContext.getInsertSelectContext} 的返回值作为本次调用结果。
     * Get insert select context.
     *
     * @return insert select context
     */
    public InsertSelectContext getInsertSelectContext() {
        return bindingContext.getInsertSelectContext();
    }
    
    /**
     * 取 {@code bindingContext.getInsertValueContexts} 的返回值作为本次调用结果。
     * Get insert value contexts.
     *
     * @return insert value contexts
     */
    public List<InsertValueContext> getInsertValueContexts() {
        return bindingContext.getInsertValueContexts();
    }
    
    /**
     * 委托给 {@code baseContext.getColumnNames} 并返回其结果。
     * Get column names.
     *
     * @return column names
     */
    public List<String> getColumnNames() {
        return baseContext.getColumnNames();
    }
    
    /**
     * 取 {@code bindingContext.getOnDuplicateKeyUpdateValueContext} 的返回值作为本次调用结果。
     * Get on duplicate key update value context.
     *
     * @return on duplicate key update value context
     */
    public OnDuplicateUpdateContext getOnDuplicateKeyUpdateValueContext() {
        return bindingContext.getOnDuplicateKeyUpdateValueContext();
    }
    
    /**
     * 取 {@code baseContext.getSqlStatement} 的返回值作为本次调用结果.
     *
     * @see SQLStatementContext#getSqlStatement
     */
    @Override
    public InsertStatement getSqlStatement() {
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
            bindingContext = new InsertStatementBindingContext(baseContext, params, baseContext.getMetaData(), baseContext.getCurrentDatabaseName());
        }
    }
    
    /**
     * 此方法实现 {@link WhereContextAvailable#getWhereSegments} 定义的契约.
     */
    @Override
    public Collection<WhereSegment> getWhereSegments() {
        if (getSqlStatement().getWhere().isPresent()) {
            Collection<WhereSegment> result = new LinkedList<>();
            if (null != bindingContext.getInsertSelectContext()) {
                result.addAll(bindingContext.getInsertSelectContext().getSelectStatementContext().getWhereSegments());
            }
            getSqlStatement().getWhere().ifPresent(result::add);
            return result;
        }
        return null == bindingContext.getInsertSelectContext() ? Collections.emptyList() : bindingContext.getInsertSelectContext().getSelectStatementContext().getWhereSegments();
    }
    
    /**
     * 取得列片段集合.
     *
     * @see WhereContextAvailable#getColumnSegments
     */
    @Override
    public Collection<ColumnSegment> getColumnSegments() {
        if (getSqlStatement().getWhere().isPresent()) {
            Collection<ColumnSegment> result = new LinkedList<>();
            if (null != bindingContext.getInsertSelectContext()) {
                result.addAll(bindingContext.getInsertSelectContext().getSelectStatementContext().getColumnSegments());
            }
            getSqlStatement().getWhere().ifPresent(where -> result.addAll(org.apache.shardingsphere.sql.parser.statement.core.extractor.ColumnExtractor.extract(where.getExpr())));
            return result;
        }
        return null == bindingContext.getInsertSelectContext() ? Collections.emptyList() : bindingContext.getInsertSelectContext().getSelectStatementContext().getColumnSegments();
    }
    
    /**
     * 此方法实现 {@link WhereContextAvailable#getJoinConditions} 定义的契约.
     */
    @Override
    public Collection<BinaryOperationExpression> getJoinConditions() {
        return null == bindingContext.getInsertSelectContext() ? Collections.emptyList() : bindingContext.getInsertSelectContext().getSelectStatementContext().getJoinConditions();
    }
}
