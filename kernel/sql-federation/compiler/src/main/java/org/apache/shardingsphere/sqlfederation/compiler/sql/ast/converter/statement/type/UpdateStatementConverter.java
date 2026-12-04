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

package org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.statement.type;

import org.apache.calcite.sql.SqlBasicCall;
import org.apache.calcite.sql.SqlIdentifier;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.SqlNodeList;
import org.apache.calcite.sql.SqlOrderBy;
import org.apache.calcite.sql.SqlUpdate;
import org.apache.calcite.sql.parser.SqlParserPos;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.assignment.ColumnAssignmentSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.limit.LimitSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.UpdateStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.segment.expression.ExpressionConverter;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.segment.expression.impl.ColumnConverter;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.segment.from.TableConverter;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.segment.limit.PaginationValueSQLConverter;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.segment.orderby.OrderByConverter;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.segment.where.WhereConverter;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.statement.SQLStatementConverter;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 由 {@link ExplainStatementConverter#convertSqlNode} 构造。调用方可通过 {@link SQLStatementConverter} 的契约使用该实现。
 * Update statement converter.
 */
public final class UpdateStatementConverter implements SQLStatementConverter<UpdateStatement, SqlNode> {
    
    /**
     * 处理 {@code convert}，将结果作为 {@code SqlNode} 交还调用方.
     *
     * @see SQLStatementConverter#convert
     */
    @Override
    public SqlNode convert(final UpdateStatement updateStatement) {
        SqlUpdate sqlUpdate = convertUpdate(updateStatement);
        SqlNodeList orderBy = updateStatement.getOrderBy().flatMap(OrderByConverter::convert).orElse(SqlNodeList.EMPTY);
        Optional<LimitSegment> limit = updateStatement.getLimit();
        if (limit.isPresent()) {
            SqlNode offset = limit.get().getOffset().flatMap(PaginationValueSQLConverter::convert).orElse(null);
            SqlNode rowCount = limit.get().getRowCount().flatMap(PaginationValueSQLConverter::convert).orElse(null);
            return new SqlOrderBy(SqlParserPos.ZERO, sqlUpdate, orderBy, offset, rowCount);
        }
        return orderBy.isEmpty() ? sqlUpdate : new SqlOrderBy(SqlParserPos.ZERO, sqlUpdate, orderBy, null, null);
    }
    
    /**
     * 转换更新.
     *
     * @param updateStatement 更新语句
     * @return {@code SqlUpdate} 类型的结果
     */
    private SqlUpdate convertUpdate(final UpdateStatement updateStatement) {
        checkResolvedTargetTable(updateStatement);
        SqlNode table = TableConverter.convert(updateStatement.getTable()).orElseThrow(IllegalStateException::new);
        SqlIdentifier alias = convertTableAlias(updateStatement);
        SqlNode condition = updateStatement.getWhere().flatMap(WhereConverter::convert).orElse(null);
        SqlNodeList columns = new SqlNodeList(SqlParserPos.ZERO);
        SqlNodeList expressions = new SqlNodeList(SqlParserPos.ZERO);
        for (ColumnAssignmentSegment each : updateStatement.getAssignment().orElseThrow(IllegalStateException::new).getAssignments()) {
            columns.addAll(each.getColumns().stream().map(ColumnConverter::convert).collect(Collectors.toList()));
            expressions.add(ExpressionConverter.convert(each.getValue()).orElseThrow(IllegalStateException::new));
        }
        return new SqlUpdate(SqlParserPos.ZERO, getTargetTableName(table), columns, expressions, condition, null, alias);
    }
    
    /**
     * 异常分支抛出 {@code IllegalStateException}.
     *
     * @param updateStatement 更新语句
     * @throws IllegalStateException 当前状态无法完成该操作
     */
    private void checkResolvedTargetTable(final UpdateStatement updateStatement) {
        if (updateStatement.isTargetTableIsFromAlias() && !updateStatement.getTable().getAlias().isPresent()) {
            throw new IllegalStateException("Update target table alias must be resolved before SQL Federation conversion.");
        }
    }
    
    /**
     * 转换表别名.
     *
     * @param updateStatement 更新语句
     * @return {@code SqlIdentifier} 类型的结果
     */
    private SqlIdentifier convertTableAlias(final UpdateStatement updateStatement) {
        if (updateStatement.getTable().getAlias().isPresent()) {
            IdentifierValue aliasIdentifier = updateStatement.getTable().getAlias().get();
            return new SqlIdentifier(aliasIdentifier.getValue(), SqlParserPos.ZERO);
        }
        return null;
    }
    
    /**
     * 取得目标表名.
     *
     * @param deleteTable 删除表
     * @return 目标表名
     */
    private SqlNode getTargetTableName(final SqlNode deleteTable) {
        return deleteTable instanceof SqlBasicCall ? ((SqlBasicCall) deleteTable).getOperandList().iterator().next() : deleteTable;
    }
}
