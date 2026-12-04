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

package org.apache.shardingsphere.sql.parser.engine.postgresql.visitor.statement.type;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.statement.type.DALStatementVisitor;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.AnalyzeTableContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.CheckpointContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ColIdContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ConfigurationParameterClauseContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.EmptyStatementContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ExplainContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ExplainableStmtContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.LoadContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ResetParameterContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.SetContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.ShowContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.VacuumContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.VacuumRelationContext;
import org.apache.shardingsphere.sql.parser.autogen.PostgreSQLStatementParser.VacuumRelationListContext;
import org.apache.shardingsphere.sql.parser.engine.postgresql.visitor.statement.PostgreSQLStatementVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.extractor.TableExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.VariableAssignSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.VariableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.SimpleTableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.TableNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.attribute.type.TableSQLStatementAttribute;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.AnalyzeTableStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.EmptyStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.ExplainStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.SetStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dal.ShowStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.MergeStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.collection.CollectionValue;
import org.apache.shardingsphere.sql.parser.statement.postgresql.dal.PostgreSQLCheckpointStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.dal.PostgreSQLLoadStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.dal.PostgreSQLResetParameterStatement;
import org.apache.shardingsphere.sql.parser.statement.postgresql.dal.PostgreSQLVacuumStatement;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitShow} 处理 {@code Show} 语法分支。
 * DAL statement visitor for PostgreSQL.
 */
public final class PostgreSQLDALStatementVisitor extends PostgreSQLStatementVisitor implements DALStatementVisitor {
    
    public PostgreSQLDALStatementVisitor(final DatabaseType databaseType) {
        super(databaseType);
    }
    
    /**
     * 访问 {@code Show} 语法节点。本方法内可定位到 {@code ShowStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitShow(final ShowContext ctx) {
        if (null != ctx.varName()) {
            return new ShowStatement(getDatabaseType(), ctx.varName().getText());
        }
        if (null != ctx.ZONE()) {
            return new ShowStatement(getDatabaseType(), "timezone");
        }
        if (null != ctx.ISOLATION()) {
            return new ShowStatement(getDatabaseType(), "transaction_isolation");
        }
        if (null != ctx.AUTHORIZATION()) {
            return new ShowStatement(getDatabaseType(), "session_authorization");
        }
        return new ShowStatement(getDatabaseType(), "ALL");
    }
    
    /**
     * 访问 {@code Set} 语法节点。本方法内可定位到 {@code VariableSegment}、{@code VariableAssignSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitSet(final SetContext ctx) {
        List<VariableAssignSegment> variableAssigns = new LinkedList<>();
        if (null != ctx.configurationParameterClause()) {
            VariableAssignSegment variableAssignSegment = (VariableAssignSegment) visit(ctx.configurationParameterClause());
            if (null != ctx.runtimeScope()) {
                variableAssignSegment.getVariable().setScope(ctx.runtimeScope().getText());
            }
            variableAssigns.add(variableAssignSegment);
        }
        if (null != ctx.encoding()) {
            VariableSegment variable = new VariableSegment(ctx.NAMES().getSymbol().getStartIndex(), ctx.NAMES().getSymbol().getStopIndex(), "client_encoding");
            VariableAssignSegment variableAssign = new VariableAssignSegment(ctx.encoding().start.getStartIndex(), ctx.encoding().stop.getStopIndex(), variable, ctx.encoding().getText());
            variableAssigns.add(variableAssign);
        }
        return new SetStatement(getDatabaseType(), variableAssigns);
    }
    
    /**
     * 访问 {@code ConfigurationParameterClause} 语法节点，构造 {@code VariableAssignSegment}、{@code VariableSegment}.
     */
    @Override
    public ASTNode visitConfigurationParameterClause(final ConfigurationParameterClauseContext ctx) {
        return new VariableAssignSegment(ctx.start.getStartIndex(), ctx.stop.getStopIndex(),
                new VariableSegment(ctx.varName().start.getStartIndex(), ctx.varName().stop.getStopIndex(), ctx.varName().getText()), getAssignValue(ctx));
    }
    
    /**
     * 上层入口见 {@link #visitConfigurationParameterClause}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code String} 类型的结果
     */
    private String getAssignValue(final ConfigurationParameterClauseContext ctx) {
        if (null != ctx.varList()) {
            return ctx.varList().getText();
        }
        return null == ctx.DEFAULT() ? ctx.NULL().getText() : ctx.DEFAULT().getText();
    }
    
    /**
     * 访问 {@code ResetParameter} 语法节点。本方法内可定位到 {@code PostgreSQLResetParameterStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitResetParameter(final ResetParameterContext ctx) {
        if (null != ctx.varName()) {
            return new PostgreSQLResetParameterStatement(getDatabaseType(), ctx.varName().getText());
        }
        if (null != ctx.ZONE()) {
            return new PostgreSQLResetParameterStatement(getDatabaseType(), "timezone");
        }
        return new PostgreSQLResetParameterStatement(getDatabaseType(), null == ctx.AUTHORIZATION() ? "ALL" : "session_authorization");
    }
    
    /**
     * 访问 {@code AnalyzeTable} 语法节点。本方法内可定位到 {@code AnalyzeTableStatement} 的构造表达式.
     */
    @SuppressWarnings("unchecked")
    @Override
    public ASTNode visitAnalyzeTable(final AnalyzeTableContext ctx) {
        return new AnalyzeTableStatement(getDatabaseType(),
                null == ctx.vacuumRelationList() ? Collections.emptyList() : ((CollectionValue<SimpleTableSegment>) visit(ctx.vacuumRelationList())).getValue());
    }
    
    /**
     * 访问 {@code VacuumRelationList} 语法节点。本方法内可定位到 {@code CollectionValue}、{@code TableNameSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitVacuumRelationList(final VacuumRelationListContext ctx) {
        CollectionValue<SimpleTableSegment> result = new CollectionValue<>();
        for (VacuumRelationContext each : ctx.vacuumRelation()) {
            ColIdContext colId = each.qualifiedName().colId();
            TableNameSegment tableName = new TableNameSegment(colId.start.getStartIndex(), colId.stop.getStopIndex(), createIdentifierValue(colId.getText()));
            result.getValue().add(new SimpleTableSegment(tableName));
        }
        return result;
    }
    
    /**
     * 访问 {@code Load} 语法节点，构造 {@code PostgreSQLLoadStatement}.
     */
    @Override
    public ASTNode visitLoad(final LoadContext ctx) {
        return new PostgreSQLLoadStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Vacuum} 语法节点，构造 {@code PostgreSQLVacuumStatement}.
     */
    @Override
    public ASTNode visitVacuum(final VacuumContext ctx) {
        return new PostgreSQLVacuumStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code Explain} 语法节点。本方法内可定位到 {@code ExplainStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitExplain(final ExplainContext ctx) {
        SQLStatement explainableStatement = (SQLStatement) visit(ctx.explainableStmt());
        ExplainStatement result = new ExplainStatement(getDatabaseType(), explainableStatement);
        if (null != explainableStatement) {
            result.addParameterMarkers(explainableStatement.getParameterMarkers());
        }
        if (explainableStatement instanceof MergeStatement) {
            TableExtractor extractor = new TableExtractor();
            extractor.extractTablesFromMerge((MergeStatement) explainableStatement);
            result.getAttributes().getAttribute(TableSQLStatementAttribute.class).getTables().addAll(extractor.getRewriteTables());
        }
        return result;
    }
    
    /**
     * 访问 {@code ExplainableStmt} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitExplainableStmt(final ExplainableStmtContext ctx) {
        if (null != ctx.select()) {
            return visit(ctx.select());
        }
        if (null != ctx.insert()) {
            return visit(ctx.insert());
        }
        if (null != ctx.update()) {
            return visit(ctx.update());
        }
        if (null != ctx.delete()) {
            return visit(ctx.delete());
        }
        if (null != ctx.merge()) {
            return visit(ctx.merge());
        }
        if (null != ctx.createTable()) {
            return new PostgreSQLDDLStatementVisitor(getDatabaseType()).visit(ctx.createTable());
        }
        if (null != ctx.declare()) {
            // TODO visit declare statement
            return visit(ctx.declare());
        }
        if (null != ctx.executeStmt()) {
            return visit(ctx.executeStmt());
        }
        if (null != ctx.createMaterializedView()) {
            return visit(ctx.createMaterializedView());
        }
        // TODO visit refresh materialized view statement
        return visit(ctx.refreshMatViewStmt());
    }
    
    /**
     * 访问 {@code Checkpoint} 语法节点，构造 {@code PostgreSQLCheckpointStatement}.
     */
    @Override
    public ASTNode visitCheckpoint(final CheckpointContext ctx) {
        return new PostgreSQLCheckpointStatement(getDatabaseType());
    }
    
    /**
     * 访问 {@code EmptyStatement} 语法节点，构造 {@code EmptyStatement}.
     */
    @Override
    public ASTNode visitEmptyStatement(final EmptyStatementContext ctx) {
        return new EmptyStatement(getDatabaseType());
    }
}
