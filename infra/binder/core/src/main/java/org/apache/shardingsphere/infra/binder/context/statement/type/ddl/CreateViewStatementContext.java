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
import org.apache.shardingsphere.sql.parser.statement.core.enums.SubqueryType;
import org.apache.shardingsphere.sql.parser.statement.core.extractor.TableExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BinaryOperationExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.CreateViewStatement;

import java.util.Collection;
import java.util.Collections;

/**
 * 通过 {@code CreateViewStatementContext} 提供该语句在绑定阶段所需的上下文，供规则处理已解析的语句。可在 {@link org.apache.shardingsphere.infra.binder.context.SQLStatementContextFactory#getDDLStatementContext} 查看构造位置。
 * Create view statement context.
 */
@Getter
public final class CreateViewStatementContext implements SQLStatementContext, WhereContextAvailable {
    
    private final CreateViewStatement sqlStatement;
    
    private final TablesContext tablesContext;
    
    private final SelectStatementContext selectStatementContext;
    
    /**
     * 初始化 {@code tablesContext}，由 {@code TablesContext} 承担该对象内的相应职责.
     *
     * @param metaData 元数据
     * @param sqlStatement 语法解析得到的语句对象
     * @param currentDatabaseName 会话当前选用的数据库名
     */
    public CreateViewStatementContext(final ShardingSphereMetaData metaData, final CreateViewStatement sqlStatement, final String currentDatabaseName) {
        this.sqlStatement = sqlStatement;
        TableExtractor extractor = new TableExtractor();
        extractor.extractTablesFromCreateViewStatement(sqlStatement);
        tablesContext = new TablesContext(extractor.getRewriteTables());
        selectStatementContext = new SelectStatementContext(sqlStatement.getSelect(), metaData, currentDatabaseName, Collections.emptyList());
        selectStatementContext.setSubqueryType(SubqueryType.VIEW_DEFINITION);
    }
    
    /**
     * 取 {@code selectStatementContext.getWhereSegments} 的返回值作为本次调用结果.
     *
     * @see WhereContextAvailable#getWhereSegments
     */
    @Override
    public Collection<WhereSegment> getWhereSegments() {
        return selectStatementContext.getWhereSegments();
    }
    
    /**
     * 取 {@code selectStatementContext.getColumnSegments} 的返回值作为本次调用结果.
     *
     * @see WhereContextAvailable#getColumnSegments
     */
    @Override
    public Collection<ColumnSegment> getColumnSegments() {
        return selectStatementContext.getColumnSegments();
    }
    
    /**
     * 取 {@code selectStatementContext.getJoinConditions} 的返回值作为本次调用结果.
     *
     * @see WhereContextAvailable#getJoinConditions
     */
    @Override
    public Collection<BinaryOperationExpression> getJoinConditions() {
        return selectStatementContext.getJoinConditions();
    }
}
