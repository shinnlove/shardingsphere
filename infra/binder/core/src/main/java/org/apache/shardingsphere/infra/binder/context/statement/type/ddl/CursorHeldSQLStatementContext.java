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

package org.apache.shardingsphere.infra.binder.context.statement.type.ddl;

import lombok.Getter;
import org.apache.shardingsphere.infra.binder.context.available.WhereContextAvailable;
import org.apache.shardingsphere.infra.binder.context.segment.table.TablesContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BinaryOperationExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;

import java.util.Collection;
import java.util.Collections;

/**
 * 通过 {@code CursorHeldSQLStatementContext} 提供该语句在绑定阶段所需的上下文，供规则处理已解析的语句。可在 {@link org.apache.shardingsphere.infra.binder.context.SQLStatementContextFactory#getDDLStatementContext} 查看构造位置。
 * Cursor held SQL statement context.
 */
@Getter
public final class CursorHeldSQLStatementContext implements SQLStatementContext, WhereContextAvailable {
    
    private final SQLStatement sqlStatement;
    
    private TablesContext tablesContext;
    
    private CursorStatementContext cursorStatementContext;
    
    /**
     * 初始化 {@code tablesContext}，由 {@code TablesContext} 承担该对象内的相应职责.
     *
     * @param sqlStatement 语法解析得到的语句对象
     */
    public CursorHeldSQLStatementContext(final SQLStatement sqlStatement) {
        this.sqlStatement = sqlStatement;
        tablesContext = new TablesContext(Collections.emptyList());
    }
    
    /**
     * Set cursor statement context.
     *
     * @param cursorStatementContext cursor statement context
     */
    public void setCursorStatementContext(final CursorStatementContext cursorStatementContext) {
        this.cursorStatementContext = cursorStatementContext;
        tablesContext = cursorStatementContext.getTablesContext();
    }
    
    /**
     * 此方法实现 {@link WhereContextAvailable#getWhereSegments} 定义的契约.
     */
    @Override
    public Collection<WhereSegment> getWhereSegments() {
        return null == cursorStatementContext ? Collections.emptyList() : cursorStatementContext.getWhereSegments();
    }
    
    /**
     * 取得列片段集合.
     *
     * @see WhereContextAvailable#getColumnSegments
     */
    @Override
    public Collection<ColumnSegment> getColumnSegments() {
        return null == cursorStatementContext ? Collections.emptyList() : cursorStatementContext.getColumnSegments();
    }
    
    /**
     * 此方法实现 {@link WhereContextAvailable#getJoinConditions} 定义的契约.
     */
    @Override
    public Collection<BinaryOperationExpression> getJoinConditions() {
        return null == cursorStatementContext ? Collections.emptyList() : cursorStatementContext.getJoinConditions();
    }
}
