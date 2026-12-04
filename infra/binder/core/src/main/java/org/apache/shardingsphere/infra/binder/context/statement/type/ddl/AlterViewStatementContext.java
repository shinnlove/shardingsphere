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
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.view.AlterViewStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.SelectStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 通过 {@code AlterViewStatementContext} 提供该语句在绑定阶段所需的上下文，供规则处理已解析的语句。可在 {@link org.apache.shardingsphere.infra.binder.context.SQLStatementContextFactory#getDDLStatementContext} 查看构造位置。
 * Alter view statement context.
 */
@Getter
public final class AlterViewStatementContext implements SQLStatementContext, WhereContextAvailable {
    
    private final AlterViewStatement sqlStatement;
    
    private final TablesContext tablesContext;
    
    private final SelectStatementContext selectStatementContext;
    
    /**
     * 初始化 {@code tablesContext}，由 {@code TablesContext} 承担该对象内的相应职责.
     *
     * @param metaData 元数据
     * @param sqlStatement 语法解析得到的语句对象
     * @param currentDatabaseName 会话当前选用的数据库名
     */
    public AlterViewStatementContext(final ShardingSphereMetaData metaData, final AlterViewStatement sqlStatement, final String currentDatabaseName) {
        this.sqlStatement = sqlStatement;
        Collection<SimpleTableSegment> tables = new LinkedList<>();
        tables.add(sqlStatement.getView());
        Optional<SelectStatement> selectStatement = sqlStatement.getSelect();
        selectStatement.ifPresent(optional -> extractTables(optional, tables));
        sqlStatement.getRenameView().ifPresent(tables::add);
        tablesContext = new TablesContext(tables);
        selectStatementContext = selectStatement.map(optional -> createSelectStatementContext(metaData, optional, currentDatabaseName)).orElse(null);
    }
    
    /**
     * 创建查询语句上下文.
     *
     * @param metaData 元数据
     * @param selectStatement 选择语句
     * @param currentDatabaseName 会话当前选用的数据库名
     * @return 结果
     */
    private SelectStatementContext createSelectStatementContext(final ShardingSphereMetaData metaData, final SelectStatement selectStatement, final String currentDatabaseName) {
        SelectStatementContext result = new SelectStatementContext(selectStatement, metaData, currentDatabaseName, Collections.emptyList());
        result.setSubqueryType(SubqueryType.VIEW_DEFINITION);
        return result;
    }
    
    /**
     * 提取表集合.
     *
     * @param selectStatement 选择语句
     * @param tables 表集合
     */
    private void extractTables(final SelectStatement selectStatement, final Collection<SimpleTableSegment> tables) {
        TableExtractor extractor = new TableExtractor();
        extractor.extractTablesFromSelect(selectStatement);
        tables.addAll(extractor.getRewriteTables());
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get select statement context.
     *
     * @return select statement context
     */
    public Optional<SelectStatementContext> getSelectStatementContext() {
        return Optional.ofNullable(selectStatementContext);
    }
    
    /**
     * 此方法实现 {@link WhereContextAvailable#getWhereSegments} 定义的契约.
     */
    @Override
    public Collection<WhereSegment> getWhereSegments() {
        return getSelectStatementContext().isPresent() ? getSelectStatementContext().get().getWhereSegments() : Collections.emptyList();
    }
    
    /**
     * 取得列片段集合.
     *
     * @see WhereContextAvailable#getColumnSegments
     */
    @Override
    public Collection<ColumnSegment> getColumnSegments() {
        return getSelectStatementContext().isPresent() ? getSelectStatementContext().get().getColumnSegments() : Collections.emptyList();
    }
    
    /**
     * 此方法实现 {@link WhereContextAvailable#getJoinConditions} 定义的契约.
     */
    @Override
    public Collection<BinaryOperationExpression> getJoinConditions() {
        return getSelectStatementContext().isPresent() ? getSelectStatementContext().get().getJoinConditions() : Collections.emptyList();
    }
}
