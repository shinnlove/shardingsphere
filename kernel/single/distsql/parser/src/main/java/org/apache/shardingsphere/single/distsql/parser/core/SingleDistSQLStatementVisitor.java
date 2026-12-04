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

package org.apache.shardingsphere.single.distsql.parser.core;

import org.antlr.v4.runtime.tree.TerminalNode;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementBaseVisitor;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.AllSchamesAndTablesFromStorageUnitContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.AllTablesContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.AllTablesFromSchemaContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.AllTablesFromStorageUnitContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.CountSingleTableContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.DatabaseNameContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.FromClauseContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.LoadSingleTableContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.SetDefaultSingleTableStorageUnitContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.ShowDefaultSingleTableStorageUnitContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.ShowSingleTablesContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.ShowUnloadedSingleTablesContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.TableFromSchemaContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.TableFromStorageUnitContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.TableIdentifierContext;
import org.apache.shardingsphere.distsql.parser.autogen.SingleDistSQLStatementParser.UnloadSingleTableContext;
import org.apache.shardingsphere.distsql.statement.type.rql.rule.database.CountRuleStatement;
import org.apache.shardingsphere.single.distsql.segment.SingleTableSegment;
import org.apache.shardingsphere.single.distsql.statement.rdl.LoadSingleTableStatement;
import org.apache.shardingsphere.single.distsql.statement.rdl.SetDefaultSingleTableStorageUnitStatement;
import org.apache.shardingsphere.single.distsql.statement.rdl.UnloadSingleTableStatement;
import org.apache.shardingsphere.single.distsql.statement.rql.ShowDefaultSingleTableStorageUnitStatement;
import org.apache.shardingsphere.single.distsql.statement.rql.ShowSingleTablesStatement;
import org.apache.shardingsphere.single.distsql.statement.rql.ShowUnloadedSingleTablesStatement;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.SQLVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.FromDatabaseSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.DatabaseSegment;
import org.apache.shardingsphere.sql.parser.statement.core.util.IdentifierValueUtils;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitCountSingleTable} 处理 {@code CountSingleTable} 语法分支。
 * SQL statement visitor for single DistSQL.
 */
public final class SingleDistSQLStatementVisitor extends SingleDistSQLStatementBaseVisitor<ASTNode> implements SQLVisitor<ASTNode> {
    
    /**
     * 访问 {@code CountSingleTable} 语法节点。本方法内可定位到 {@code CountRuleStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitCountSingleTable(final CountSingleTableContext ctx) {
        return new CountRuleStatement(null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())), "SINGLE");
    }
    
    /**
     * 访问 {@code SetDefaultSingleTableStorageUnit} 语法节点。本方法内可定位到 {@code SetDefaultSingleTableStorageUnitStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitSetDefaultSingleTableStorageUnit(final SetDefaultSingleTableStorageUnitContext ctx) {
        return new SetDefaultSingleTableStorageUnitStatement(null == ctx.storageUnitName() ? null : IdentifierValueUtils.getValue(ctx.storageUnitName()));
    }
    
    /**
     * 访问 {@code ShowDefaultSingleTableStorageUnit} 语法节点。本方法内可定位到 {@code ShowDefaultSingleTableStorageUnitStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowDefaultSingleTableStorageUnit(final ShowDefaultSingleTableStorageUnitContext ctx) {
        return new ShowDefaultSingleTableStorageUnitStatement(
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShowSingleTables} 语法节点。本方法内可定位到 {@code FromDatabaseSegment}、{@code ShowSingleTablesStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitShowSingleTables(final ShowSingleTablesContext ctx) {
        FromDatabaseSegment fromDatabase = null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName()));
        return new ShowSingleTablesStatement(fromDatabase, null == ctx.showLike() ? null : IdentifierValueUtils.getValue(ctx.showLike().likePattern()));
    }
    
    /**
     * 访问 {@code LoadSingleTable} 语法节点，构造 {@code LoadSingleTableStatement}.
     */
    @Override
    public ASTNode visitLoadSingleTable(final LoadSingleTableContext ctx) {
        Collection<SingleTableSegment> tables = ctx.tableDefinition().tableIdentifier().stream().map(this::getSingleTableSegment).collect(Collectors.toSet());
        return new LoadSingleTableStatement(tables);
    }
    
    /**
     * 访问 {@code UnloadSingleTable} 语法节点。本方法内可定位到 {@code UnloadSingleTableStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitUnloadSingleTable(final UnloadSingleTableContext ctx) {
        if (null != ctx.ALL() || null != ctx.ASTERISK_()) {
            return new UnloadSingleTableStatement(true, Collections.emptyList());
        }
        return new UnloadSingleTableStatement(false, ctx.tableNames().tableName().stream().map(IdentifierValueUtils::getValue).collect(Collectors.toSet()));
    }
    
    /**
     * 处理 {@code getSingleTableSegment} 时使用 {@link SingleTableSegment}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code SingleTableSegment} 类型的结果
     */
    private SingleTableSegment getSingleTableSegment(final TableIdentifierContext ctx) {
        if (ctx instanceof AllTablesFromStorageUnitContext) {
            return new SingleTableSegment(IdentifierValueUtils.getValue(((AllTablesFromStorageUnitContext) ctx).storageUnitName()), "*");
        }
        if (ctx instanceof AllTablesFromSchemaContext) {
            AllTablesFromSchemaContext tableContext = (AllTablesFromSchemaContext) ctx;
            return new SingleTableSegment(IdentifierValueUtils.getValue(tableContext.storageUnitName()), IdentifierValueUtils.getValue(tableContext.schemaName()), "*");
        }
        if (ctx instanceof TableFromStorageUnitContext) {
            TableFromStorageUnitContext tableContext = (TableFromStorageUnitContext) ctx;
            return new SingleTableSegment(IdentifierValueUtils.getValue(tableContext.storageUnitName()), IdentifierValueUtils.getValue(tableContext.tableName()));
        }
        if (ctx instanceof TableFromSchemaContext) {
            TableFromSchemaContext tableContext = (TableFromSchemaContext) ctx;
            return new SingleTableSegment(
                    IdentifierValueUtils.getValue(tableContext.storageUnitName()), IdentifierValueUtils.getValue(tableContext.schemaName()), IdentifierValueUtils.getValue(tableContext.tableName()));
        }
        if (ctx instanceof AllTablesContext) {
            return new SingleTableSegment("*", "*");
        }
        if (ctx instanceof AllSchamesAndTablesFromStorageUnitContext) {
            return new SingleTableSegment(IdentifierValueUtils.getValue(((AllSchamesAndTablesFromStorageUnitContext) ctx).storageUnitName()), "*", "*");
        }
        return new SingleTableSegment("*", "*", "*");
    }
    
    /**
     * 访问 {@code ShowUnloadedSingleTables} 语法节点。本方法内可定位到 {@code ShowUnloadedSingleTablesStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitShowUnloadedSingleTables(final ShowUnloadedSingleTablesContext ctx) {
        return null == ctx.fromClause() ? new ShowUnloadedSingleTablesStatement(null, null, null) : visitShowUnloadedSingleTablesWithFromClause(ctx.FROM(), ctx.fromClause());
    }
    
    /**
     * 访问 {@code ShowUnloadedSingleTablesWithFromClause} 语法节点。本方法内可定位到 {@code FromDatabaseSegment}、{@code ShowUnloadedSingleTablesStatement} 的构造表达式.
     *
     * @param fromCtx from ctx
     * @param ctx 当前语法规则的解析上下文
     * @return {@code ASTNode} 类型的结果
     */
    private ASTNode visitShowUnloadedSingleTablesWithFromClause(final TerminalNode fromCtx, final FromClauseContext ctx) {
        FromDatabaseSegment fromDatabase = null == ctx.databaseName() ? null : new FromDatabaseSegment(fromCtx.getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName()));
        return new ShowUnloadedSingleTablesStatement(fromDatabase,
                null == ctx.storageUnitName() ? null : IdentifierValueUtils.getValue(ctx.storageUnitName()), null == ctx.schemaName() ? null : IdentifierValueUtils.getValue(ctx.schemaName()));
    }
    
    /**
     * 访问 {@code DatabaseName} 语法节点，构造 {@code DatabaseSegment}、{@code IdentifierValue}.
     */
    @Override
    public ASTNode visitDatabaseName(final DatabaseNameContext ctx) {
        return new DatabaseSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), new IdentifierValue(ctx.getText()));
    }
}
