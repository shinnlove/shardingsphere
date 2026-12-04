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
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.sql.parser.statement.core.extractor.TableExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BinaryOperationExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.CursorStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;

/**
 * 通过 {@code CursorStatementContext} 提供该语句在绑定阶段所需的上下文，供规则处理已解析的语句。可在 {@link org.apache.shardingsphere.infra.binder.context.SQLStatementContextFactory#getDDLStatementContext} 查看构造位置。
 * Cursor statement context.
 */
@Getter
public final class CursorStatementContext implements SQLStatementContext, WhereContextAvailable {
    
    private final CursorStatement sqlStatement;
    
    private final TablesContext tablesContext;
    
    private final Collection<WhereSegment> whereSegments = new LinkedList<>();
    
    private final Collection<ColumnSegment> columnSegments = new LinkedList<>();
    
    private final Collection<BinaryOperationExpression> joinConditions = new LinkedList<>();
    
    private final SelectStatementContext selectStatementContext;
    
    /**
     * 初始化 {@code tablesContext}，由 {@code TablesContext} 承担该对象内的相应职责.
     *
     * @param metaData 元数据
     * @param sqlStatement 语法解析得到的语句对象
     * @param currentDatabaseName 会话当前选用的数据库名
     */
    public CursorStatementContext(final ShardingSphereMetaData metaData, final CursorStatement sqlStatement, final String currentDatabaseName) {
        this.sqlStatement = sqlStatement;
        tablesContext = new TablesContext(getSimpleTableSegments());
        selectStatementContext = new SelectStatementContext(sqlStatement.getSelect(), metaData, currentDatabaseName, Collections.emptyList());
        whereSegments.addAll(selectStatementContext.getWhereSegments());
        columnSegments.addAll(selectStatementContext.getColumnSegments());
        joinConditions.addAll(selectStatementContext.getJoinConditions());
    }
    
    /**
     * 处理 {@code getSimpleTableSegments} 时使用 {@link TableExtractor}.
     *
     * @return 结果集合，元素类型为 {@code SimpleTableSegment}
     */
    private Collection<SimpleTableSegment> getSimpleTableSegments() {
        TableExtractor tableExtractor = new TableExtractor();
        tableExtractor.extractTablesFromSelect(getSqlStatement().getSelect());
        return tableExtractor.getRewriteTables();
    }
    
    /**
     * 返回当前保存的 {@code whereSegments}.
     *
     * @see WhereContextAvailable#getWhereSegments
     */
    @Override
    public Collection<WhereSegment> getWhereSegments() {
        return whereSegments;
    }
    
    /**
     * 返回列片段集合.
     *
     * @see WhereContextAvailable#getColumnSegments
     */
    @Override
    public Collection<ColumnSegment> getColumnSegments() {
        return columnSegments;
    }
    
    /**
     * 返回当前保存的 {@code joinConditions}.
     *
     * @see WhereContextAvailable#getJoinConditions
     */
    @Override
    public Collection<BinaryOperationExpression> getJoinConditions() {
        return joinConditions;
    }
}
