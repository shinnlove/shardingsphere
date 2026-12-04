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
import org.apache.shardingsphere.infra.binder.context.segment.table.TablesContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BinaryOperationExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.UpdateStatement;

import java.util.Collection;

/**
 * 通过 {@code UpdateStatementContext} 提供该语句在绑定阶段所需的上下文，供规则处理已解析的语句。可在 {@link org.apache.shardingsphere.infra.binder.context.SQLStatementContextFactory#getDMLStatementContext} 查看构造位置。
 * Update SQL statement context.
 */
@Getter
public final class UpdateStatementContext implements SQLStatementContext, WhereContextAvailable {
    
    private final UpdateStatementBaseContext baseContext;
    
    /**
     * 初始化 {@code baseContext}，由 {@code UpdateStatementBaseContext} 承担该对象内的相应职责.
     *
     * @param sqlStatement 语法解析得到的语句对象
     */
    public UpdateStatementContext(final UpdateStatement sqlStatement) {
        baseContext = new UpdateStatementBaseContext(sqlStatement);
    }
    
    public UpdateStatementContext(final UpdateStatement sqlStatement, final ShardingSphereMetaData metaData, final String currentDatabaseName) {
        baseContext = new UpdateStatementBaseContext(sqlStatement, metaData, currentDatabaseName);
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
    public UpdateStatement getSqlStatement() {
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
}
