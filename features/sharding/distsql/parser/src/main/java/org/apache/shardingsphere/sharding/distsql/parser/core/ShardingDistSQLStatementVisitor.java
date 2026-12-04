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

package org.apache.shardingsphere.sharding.distsql.parser.core;

import org.antlr.v4.runtime.tree.ParseTree;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementBaseVisitor;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.AlgorithmDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.AlterDefaultShardingStrategyContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.AlterShardingKeyGenerateStrategyContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.AlterShardingKeyGeneratorContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.AlterShardingTableReferenceRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.AlterShardingTableRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.AuditDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.AutoShardingColumnDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ColumnKeyGenerateStrategyDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.CountShardingRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.CreateDefaultShardingStrategyContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.CreateShardingKeyGenerateStrategyContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.CreateShardingKeyGeneratorContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.CreateShardingTableReferenceRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.CreateShardingTableRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.DataNodesContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.DatabaseNameContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.DropDefaultShardingStrategyContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.DropShardingAlgorithmContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.DropShardingAuditorContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.DropShardingKeyGenerateStrategyContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.DropShardingKeyGeneratorContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.DropShardingTableReferenceRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.DropShardingTableRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.KeyGenerateAlgorithmDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.KeyGenerateDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.PropertiesDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.PropertyContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.SequenceKeyGenerateStrategyDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShardingAutoTableRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShardingColumnDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShardingStrategyContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShardingTableRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShardingTableRuleDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowDefaultShardingStrategyContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingAlgorithmPluginsContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingAlgorithmsContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingAuditorsContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingKeyGenerateStrategiesContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingKeyGeneratorsContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingTableNodesContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingTableReferenceRulesContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingTableRulesContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingTableRulesUsedAlgorithmContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingTableRulesUsedAuditorContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowShardingTableRulesUsedKeyGeneratorContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowUnusedShardingAlgorithmsContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowUnusedShardingAuditorsContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.ShowUnusedShardingKeyGeneratorsContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.SingleAuditDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.StorageUnitsContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.TableNameContext;
import org.apache.shardingsphere.distsql.parser.autogen.ShardingDistSQLStatementParser.TableReferenceRuleDefinitionContext;
import org.apache.shardingsphere.distsql.segment.AlgorithmSegment;
import org.apache.shardingsphere.distsql.statement.type.ral.queryable.show.ShowPluginsStatement;
import org.apache.shardingsphere.distsql.statement.type.rql.rule.database.CountRuleStatement;
import org.apache.shardingsphere.sharding.distsql.segment.strategy.AuditStrategySegment;
import org.apache.shardingsphere.sharding.distsql.segment.strategy.ColumnKeyGenerateStrategyDefinitionSegment;
import org.apache.shardingsphere.sharding.distsql.segment.strategy.KeyGenerateStrategySegment;
import org.apache.shardingsphere.sharding.distsql.segment.strategy.SequenceKeyGenerateStrategyDefinitionSegment;
import org.apache.shardingsphere.sharding.distsql.segment.strategy.ShardingAuditorSegment;
import org.apache.shardingsphere.sharding.distsql.segment.strategy.ShardingStrategySegment;
import org.apache.shardingsphere.sharding.distsql.segment.table.AbstractTableRuleSegment;
import org.apache.shardingsphere.sharding.distsql.segment.table.AutoTableRuleSegment;
import org.apache.shardingsphere.sharding.distsql.segment.table.TableReferenceRuleSegment;
import org.apache.shardingsphere.sharding.distsql.segment.table.TableRuleSegment;
import org.apache.shardingsphere.sharding.distsql.statement.AlterDefaultShardingStrategyStatement;
import org.apache.shardingsphere.sharding.distsql.statement.AlterShardingKeyGenerateStrategyStatement;
import org.apache.shardingsphere.sharding.distsql.statement.AlterShardingKeyGeneratorStatement;
import org.apache.shardingsphere.sharding.distsql.statement.AlterShardingTableReferenceRuleStatement;
import org.apache.shardingsphere.sharding.distsql.statement.AlterShardingTableRuleStatement;
import org.apache.shardingsphere.sharding.distsql.statement.CreateDefaultShardingStrategyStatement;
import org.apache.shardingsphere.sharding.distsql.statement.CreateShardingKeyGenerateStrategyStatement;
import org.apache.shardingsphere.sharding.distsql.statement.CreateShardingKeyGeneratorStatement;
import org.apache.shardingsphere.sharding.distsql.statement.CreateShardingTableReferenceRuleStatement;
import org.apache.shardingsphere.sharding.distsql.statement.CreateShardingTableRuleStatement;
import org.apache.shardingsphere.sharding.distsql.statement.DropDefaultShardingStrategyStatement;
import org.apache.shardingsphere.sharding.distsql.statement.DropShardingAlgorithmStatement;
import org.apache.shardingsphere.sharding.distsql.statement.DropShardingAuditorStatement;
import org.apache.shardingsphere.sharding.distsql.statement.DropShardingKeyGenerateStrategyStatement;
import org.apache.shardingsphere.sharding.distsql.statement.DropShardingKeyGeneratorStatement;
import org.apache.shardingsphere.sharding.distsql.statement.DropShardingTableReferenceRuleStatement;
import org.apache.shardingsphere.sharding.distsql.statement.DropShardingTableRuleStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowDefaultShardingStrategyStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingAlgorithmsStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingAuditorsStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingKeyGenerateStrategiesStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingKeyGeneratorsStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingTableNodesStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingTableReferenceRulesStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingTableRulesStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingTableRulesUsedAlgorithmStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingTableRulesUsedAuditorStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingTableRulesUsedKeyGeneratorStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowUnusedShardingAlgorithmsStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowUnusedShardingAuditorsStatement;
import org.apache.shardingsphere.sharding.distsql.statement.ShowUnusedShardingKeyGeneratorsStatement;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.SQLVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dal.FromDatabaseSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.DatabaseSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.TableNameSegment;
import org.apache.shardingsphere.sql.parser.statement.core.util.IdentifierValueUtils;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitCreateShardingTableRule} 处理 {@code CreateShardingTableRule} 语法分支。
 * Sharding DistSQL statement visitor.
 */
public final class ShardingDistSQLStatementVisitor extends ShardingDistSQLStatementBaseVisitor<ASTNode> implements SQLVisitor<ASTNode> {
    
    /**
     * 访问 {@code CreateShardingTableRule} 语法节点。本方法内可定位到 {@code CreateShardingTableRuleStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitCreateShardingTableRule(final CreateShardingTableRuleContext ctx) {
        Collection<AbstractTableRuleSegment> tableRuleSegments = ctx.shardingTableRuleDefinition().stream()
                .map(each -> (AbstractTableRuleSegment) visit(each)).filter(Objects::nonNull).collect(Collectors.toList());
        return new CreateShardingTableRuleStatement(null != ctx.ifNotExists(), tableRuleSegments);
    }
    
    /**
     * 访问 {@code CreateShardingTableReferenceRule} 语法节点，构造 {@code CreateShardingTableReferenceRuleStatement}.
     */
    @Override
    public ASTNode visitCreateShardingTableReferenceRule(final CreateShardingTableReferenceRuleContext ctx) {
        return new CreateShardingTableReferenceRuleStatement(null != ctx.ifNotExists(), getTableReferenceRuleSegments(ctx.tableReferenceRuleDefinition()));
    }
    
    /**
     * 访问 {@code CreateShardingKeyGenerateStrategy} 语法节点。本方法内可定位到 {@code CreateShardingKeyGenerateStrategyStatement}、{@code ColumnKeyGenerateStrategyDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitCreateShardingKeyGenerateStrategy(final CreateShardingKeyGenerateStrategyContext ctx) {
        String name = IdentifierValueUtils.getValue(ctx.keyGenerateStrategyName());
        if (null != ctx.keyGenerateStrategyDefinition().columnKeyGenerateStrategyDefinition()) {
            ColumnKeyGenerateStrategyDefinitionContext definition = ctx.keyGenerateStrategyDefinition().columnKeyGenerateStrategyDefinition();
            return new CreateShardingKeyGenerateStrategyStatement(null != ctx.ifNotExists(), name,
                    new ColumnKeyGenerateStrategyDefinitionSegment(IdentifierValueUtils.getValue(definition.tableName()), IdentifierValueUtils.getValue(definition.columnName()),
                            getKeyGeneratorName(definition.keyGenerateAlgorithmDefinition()), getAlgorithmSegment(definition.keyGenerateAlgorithmDefinition())));
        }
        SequenceKeyGenerateStrategyDefinitionContext definition = ctx.keyGenerateStrategyDefinition().sequenceKeyGenerateStrategyDefinition();
        return new CreateShardingKeyGenerateStrategyStatement(null != ctx.ifNotExists(), name,
                new SequenceKeyGenerateStrategyDefinitionSegment(new IdentifierValue(definition.sequenceName().getText()).getValue(),
                        getKeyGeneratorName(definition.keyGenerateAlgorithmDefinition()), getAlgorithmSegment(definition.keyGenerateAlgorithmDefinition())));
    }
    
    /**
     * 访问 {@code CreateShardingKeyGenerator} 语法节点，构造 {@code CreateShardingKeyGeneratorStatement}.
     */
    @Override
    public ASTNode visitCreateShardingKeyGenerator(final CreateShardingKeyGeneratorContext ctx) {
        return new CreateShardingKeyGeneratorStatement(null != ctx.ifNotExists(), IdentifierValueUtils.getValue(ctx.keyGeneratorName()), (AlgorithmSegment) visit(ctx.algorithmDefinition()));
    }
    
    /**
     * 访问 {@code AlterShardingKeyGenerateStrategy} 语法节点。本方法内可定位到 {@code AlterShardingKeyGenerateStrategyStatement}、{@code ColumnKeyGenerateStrategyDefinitionSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitAlterShardingKeyGenerateStrategy(final AlterShardingKeyGenerateStrategyContext ctx) {
        String name = IdentifierValueUtils.getValue(ctx.keyGenerateStrategyName());
        if (null != ctx.keyGenerateStrategyDefinition().columnKeyGenerateStrategyDefinition()) {
            ColumnKeyGenerateStrategyDefinitionContext definition = ctx.keyGenerateStrategyDefinition().columnKeyGenerateStrategyDefinition();
            return new AlterShardingKeyGenerateStrategyStatement(name,
                    new ColumnKeyGenerateStrategyDefinitionSegment(IdentifierValueUtils.getValue(definition.tableName()), IdentifierValueUtils.getValue(definition.columnName()),
                            getKeyGeneratorName(definition.keyGenerateAlgorithmDefinition()), getAlgorithmSegment(definition.keyGenerateAlgorithmDefinition())));
        }
        SequenceKeyGenerateStrategyDefinitionContext definition = ctx.keyGenerateStrategyDefinition().sequenceKeyGenerateStrategyDefinition();
        return new AlterShardingKeyGenerateStrategyStatement(name,
                new SequenceKeyGenerateStrategyDefinitionSegment(new IdentifierValue(definition.sequenceName().getText()).getValue(),
                        getKeyGeneratorName(definition.keyGenerateAlgorithmDefinition()), getAlgorithmSegment(definition.keyGenerateAlgorithmDefinition())));
    }
    
    /**
     * 访问 {@code AlterShardingKeyGenerator} 语法节点，构造 {@code AlterShardingKeyGeneratorStatement}.
     */
    @Override
    public ASTNode visitAlterShardingKeyGenerator(final AlterShardingKeyGeneratorContext ctx) {
        return new AlterShardingKeyGeneratorStatement(IdentifierValueUtils.getValue(ctx.keyGeneratorName()), (AlgorithmSegment) visit(ctx.algorithmDefinition()));
    }
    
    /**
     * 取得表引用规则片段集合.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 表引用规则片段集合
     */
    private Collection<TableReferenceRuleSegment> getTableReferenceRuleSegments(final List<TableReferenceRuleDefinitionContext> ctx) {
        Collection<TableReferenceRuleSegment> result = new LinkedList<>();
        for (TableReferenceRuleDefinitionContext each : ctx) {
            String ruleName = IdentifierValueUtils.getValue(each.ruleName());
            String reference = each.tableName().stream().map(IdentifierValueUtils::getValue).collect(Collectors.joining(","));
            result.add(new TableReferenceRuleSegment(ruleName, reference));
        }
        return result;
    }
    
    /**
     * 访问 {@code AlterShardingTableRule} 语法节点。本方法内可定位到 {@code AlterShardingTableRuleStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitAlterShardingTableRule(final AlterShardingTableRuleContext ctx) {
        List<AbstractTableRuleSegment> tableRuleSegments = ctx.shardingTableRuleDefinition().stream()
                .map(each -> (AbstractTableRuleSegment) visit(each)).filter(Objects::nonNull).collect(Collectors.toList());
        return new AlterShardingTableRuleStatement(tableRuleSegments);
    }
    
    /**
     * 访问 {@code AlterShardingTableReferenceRule} 语法节点，构造 {@code AlterShardingTableReferenceRuleStatement}.
     */
    @Override
    public ASTNode visitAlterShardingTableReferenceRule(final AlterShardingTableReferenceRuleContext ctx) {
        return new AlterShardingTableReferenceRuleStatement(getTableReferenceRuleSegments(ctx.tableReferenceRuleDefinition()));
    }
    
    /**
     * 访问 {@code DropShardingTableRule} 语法节点。本方法内可定位到 {@code DropShardingTableRuleStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitDropShardingTableRule(final DropShardingTableRuleContext ctx) {
        return new DropShardingTableRuleStatement(null != ctx.ifExists(), ctx.tableName().stream().map(each -> (TableNameSegment) visit(each)).collect(Collectors.toList()));
    }
    
    /**
     * 访问 {@code DropShardingTableReferenceRule} 语法节点，构造 {@code DropShardingTableReferenceRuleStatement}.
     */
    @Override
    public ASTNode visitDropShardingTableReferenceRule(final DropShardingTableReferenceRuleContext ctx) {
        return new DropShardingTableReferenceRuleStatement(null != ctx.ifExists(), ctx.ruleName().stream().map(IdentifierValueUtils::getValue).collect(Collectors.toList()));
    }
    
    /**
     * 访问 {@code CreateDefaultShardingStrategy} 语法节点。本方法内可定位到 {@code IdentifierValue}、{@code CreateDefaultShardingStrategyStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitCreateDefaultShardingStrategy(final CreateDefaultShardingStrategyContext ctx) {
        ShardingStrategyContext shardingStrategyContext = ctx.shardingStrategy();
        String defaultType = new IdentifierValue(ctx.type.getText()).getValue();
        String strategyType = IdentifierValueUtils.getValue(shardingStrategyContext.strategyType());
        if ("none".equalsIgnoreCase(strategyType)) {
            return new CreateDefaultShardingStrategyStatement(null != ctx.ifNotExists(), defaultType, "none", null, null);
        }
        AlgorithmSegment algorithmSegment = null == shardingStrategyContext.shardingAlgorithm().algorithmDefinition()
                ? null
                : (AlgorithmSegment) visitAlgorithmDefinition(shardingStrategyContext.shardingAlgorithm().algorithmDefinition());
        String shardingColumn = null == ctx.shardingStrategy().shardingColumnDefinition() ? null : buildShardingColumn(ctx.shardingStrategy().shardingColumnDefinition());
        return new CreateDefaultShardingStrategyStatement(null != ctx.ifNotExists(), defaultType, strategyType, shardingColumn, algorithmSegment);
    }
    
    /**
     * 访问 {@code AlterDefaultShardingStrategy} 语法节点。本方法内可定位到 {@code IdentifierValue}、{@code AlterDefaultShardingStrategyStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitAlterDefaultShardingStrategy(final AlterDefaultShardingStrategyContext ctx) {
        String defaultType = new IdentifierValue(ctx.type.getText()).getValue();
        String strategyType = IdentifierValueUtils.getValue(ctx.shardingStrategy().strategyType());
        if ("none".equalsIgnoreCase(strategyType)) {
            return new AlterDefaultShardingStrategyStatement(defaultType, "none", null, null);
        }
        AlgorithmSegment algorithmSegment = null == ctx.shardingStrategy().shardingAlgorithm().algorithmDefinition()
                ? null
                : (AlgorithmSegment) visitAlgorithmDefinition(ctx.shardingStrategy().shardingAlgorithm().algorithmDefinition());
        String shardingColumn = null == ctx.shardingStrategy().shardingColumnDefinition() ? null : buildShardingColumn(ctx.shardingStrategy().shardingColumnDefinition());
        return new AlterDefaultShardingStrategyStatement(defaultType, strategyType, shardingColumn, algorithmSegment);
    }
    
    /**
     * 访问 {@code DropDefaultShardingStrategy} 语法节点，构造 {@code DropDefaultShardingStrategyStatement}、{@code IdentifierValue}.
     */
    @Override
    public ASTNode visitDropDefaultShardingStrategy(final DropDefaultShardingStrategyContext ctx) {
        return new DropDefaultShardingStrategyStatement(null != ctx.ifExists(), new IdentifierValue(ctx.type.getText()).getValue().toLowerCase());
    }
    
    /**
     * 访问 {@code DropShardingAlgorithm} 语法节点，构造 {@code DropShardingAlgorithmStatement}.
     */
    @Override
    public ASTNode visitDropShardingAlgorithm(final DropShardingAlgorithmContext ctx) {
        return new DropShardingAlgorithmStatement(null != ctx.ifExists(), ctx.shardingAlgorithmName().stream().map(IdentifierValueUtils::getValue).collect(Collectors.toList()));
    }
    
    /**
     * 访问 {@code DropShardingKeyGenerateStrategy} 语法节点，构造 {@code DropShardingKeyGenerateStrategyStatement}.
     */
    @Override
    public ASTNode visitDropShardingKeyGenerateStrategy(final DropShardingKeyGenerateStrategyContext ctx) {
        return new DropShardingKeyGenerateStrategyStatement(null != ctx.ifExists(),
                ctx.keyGenerateStrategyName().stream().map(IdentifierValueUtils::getValue).collect(Collectors.toList()));
    }
    
    /**
     * 访问 {@code ShowShardingTableRules} 语法节点。本方法内可定位到 {@code ShowShardingTableRulesStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingTableRules(final ShowShardingTableRulesContext ctx) {
        return new ShowShardingTableRulesStatement(null == ctx.tableRule() ? null : IdentifierValueUtils.getValue(ctx.tableRule().tableName()),
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShowShardingAlgorithms} 语法节点。本方法内可定位到 {@code ShowShardingAlgorithmsStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingAlgorithms(final ShowShardingAlgorithmsContext ctx) {
        return new ShowShardingAlgorithmsStatement(null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShowShardingKeyGenerateStrategies} 语法节点。本方法内可定位到 {@code ShowShardingKeyGenerateStrategiesStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingKeyGenerateStrategies(final ShowShardingKeyGenerateStrategiesContext ctx) {
        return new ShowShardingKeyGenerateStrategiesStatement(null == ctx.keyGenerateStrategyName() ? null : IdentifierValueUtils.getValue(ctx.keyGenerateStrategyName()),
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShardingTableRuleDefinition} 语法节点，返回 {@code ASTNode} 供上层访问器组合.
     */
    @Override
    public ASTNode visitShardingTableRuleDefinition(final ShardingTableRuleDefinitionContext ctx) {
        if (null != ctx.shardingTableRule()) {
            return visit(ctx.shardingTableRule());
        }
        if (null != ctx.shardingAutoTableRule()) {
            return visit(ctx.shardingAutoTableRule());
        }
        return null;
    }
    
    /**
     * 访问 {@code ShardingTableRule} 语法节点。本方法内可定位到 {@code TableRuleSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShardingTableRule(final ShardingTableRuleContext ctx) {
        KeyGenerateStrategySegment keyGenerateSegment = null == ctx.keyGenerateDefinition() ? null : (KeyGenerateStrategySegment) visit(ctx.keyGenerateDefinition());
        AuditStrategySegment auditStrategySegment = null == ctx.auditDefinition()
                ? null
                : (AuditStrategySegment) visitAuditDefinition(IdentifierValueUtils.getValue(ctx.tableName()), ctx.auditDefinition());
        TableRuleSegment result = new TableRuleSegment(IdentifierValueUtils.getValue(ctx.tableName()), getDataNodes(ctx.dataNodes()), keyGenerateSegment, auditStrategySegment);
        Optional.ofNullable(ctx.tableStrategy()).ifPresent(optional -> result.setTableStrategySegment((ShardingStrategySegment) visit(ctx.tableStrategy().shardingStrategy())));
        Optional.ofNullable(ctx.databaseStrategy()).ifPresent(optional -> result.setDatabaseStrategySegment((ShardingStrategySegment) visit(ctx.databaseStrategy().shardingStrategy())));
        return result;
    }
    
    /**
     * 访问 {@code AuditDefinition} 语法节点。本方法内可定位到 {@code ShardingAuditorSegment}、{@code AuditStrategySegment} 的构造表达式.
     *
     * @param tableName 表名
     * @param ctx 当前语法规则的解析上下文
     * @return {@code ASTNode} 类型的结果
     */
    private ASTNode visitAuditDefinition(final String tableName, final AuditDefinitionContext ctx) {
        if (null == ctx) {
            return null;
        }
        Collection<ShardingAuditorSegment> shardingAuditorSegments = new LinkedList<>();
        int index = 0;
        for (SingleAuditDefinitionContext each : ctx.multiAuditDefinition().singleAuditDefinition()) {
            String algorithmTypeName = IdentifierValueUtils.getValue(each.algorithmDefinition().algorithmTypeName());
            String auditorName = String.format("%s_%s_%s", tableName, algorithmTypeName, index++).toLowerCase();
            shardingAuditorSegments.add(new ShardingAuditorSegment(auditorName, (AlgorithmSegment) visit(each.algorithmDefinition())));
        }
        return new AuditStrategySegment(shardingAuditorSegments, Boolean.parseBoolean(IdentifierValueUtils.getValue(ctx.auditAllowHintDisable())));
    }
    
    /**
     * 访问 {@code ShowShardingTableNodes} 语法节点。本方法内可定位到 {@code ShowShardingTableNodesStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingTableNodes(final ShowShardingTableNodesContext ctx) {
        return new ShowShardingTableNodesStatement(null == ctx.tableName() ? null : IdentifierValueUtils.getValue(ctx.tableName()),
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShardingAutoTableRule} 语法节点。本方法内可定位到 {@code AutoTableRuleSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShardingAutoTableRule(final ShardingAutoTableRuleContext ctx) {
        KeyGenerateStrategySegment keyGenerateSegment = null == ctx.keyGenerateDefinition() ? null : (KeyGenerateStrategySegment) visit(ctx.keyGenerateDefinition());
        AuditStrategySegment auditStrategySegment = null == ctx.auditDefinition()
                ? null
                : (AuditStrategySegment) visitAuditDefinition(IdentifierValueUtils.getValue(ctx.tableName()), ctx.auditDefinition());
        AutoTableRuleSegment result = new AutoTableRuleSegment(IdentifierValueUtils.getValue(ctx.tableName()), getResources(ctx.storageUnits()), keyGenerateSegment, auditStrategySegment);
        Optional.ofNullable(ctx.autoShardingColumnDefinition()).ifPresent(optional -> result.setShardingColumn(buildShardingColumn(ctx.autoShardingColumnDefinition())));
        Optional.ofNullable(ctx.algorithmDefinition()).ifPresent(optional -> result.setShardingAlgorithmSegment((AlgorithmSegment) visit(ctx.algorithmDefinition())));
        return result;
    }
    
    /**
     * 访问 {@code KeyGenerateDefinition} 语法节点。本方法内可定位到 {@code KeyGenerateStrategySegment} 的构造表达式.
     */
    @Override
    public ASTNode visitKeyGenerateDefinition(final KeyGenerateDefinitionContext ctx) {
        return null == ctx
                ? null
                : new KeyGenerateStrategySegment(IdentifierValueUtils.getValue(ctx.columnName()),
                        getAlgorithmSegment(ctx.keyGenerateAlgorithmDefinition()), getKeyGeneratorName(ctx.keyGenerateAlgorithmDefinition()));
    }
    
    /**
     * 访问 {@code ShardingStrategy} 语法节点。本方法内可定位到 {@code ShardingStrategySegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShardingStrategy(final ShardingStrategyContext ctx) {
        String strategyType = IdentifierValueUtils.getValue(ctx.strategyType());
        if ("none".equalsIgnoreCase(strategyType)) {
            return new ShardingStrategySegment(strategyType, null, null);
        }
        AlgorithmSegment algorithmSegment = null == ctx.shardingAlgorithm().algorithmDefinition() ? null : (AlgorithmSegment) visitAlgorithmDefinition(ctx.shardingAlgorithm().algorithmDefinition());
        String shardingColumn = null == ctx.shardingColumnDefinition() ? null : buildShardingColumn(ctx.shardingColumnDefinition());
        return new ShardingStrategySegment(strategyType, shardingColumn, algorithmSegment);
    }
    
    /**
     * 取得资源集合.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 资源集合
     */
    private Collection<String> getResources(final StorageUnitsContext ctx) {
        return ctx.storageUnit().stream().map(IdentifierValueUtils::getValue).collect(Collectors.toList());
    }
    
    /**
     * 取得数据节点集合.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 数据节点集合
     */
    private Collection<String> getDataNodes(final DataNodesContext ctx) {
        return ctx.dataNode().stream().map(this::getIdentifierValueForDataNodes).collect(Collectors.toList());
    }
    
    /**
     * 访问 {@code AlgorithmDefinition} 语法节点，构造 {@code AlgorithmSegment}.
     */
    @Override
    public ASTNode visitAlgorithmDefinition(final AlgorithmDefinitionContext ctx) {
        return new AlgorithmSegment(IdentifierValueUtils.getValue(ctx.algorithmTypeName()), getProperties(ctx.propertiesDefinition()));
    }
    
    /**
     * 取得主键生成器名称.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 主键生成器名称
     */
    private String getKeyGeneratorName(final KeyGenerateAlgorithmDefinitionContext ctx) {
        return null == ctx.keyGeneratorName() ? null : IdentifierValueUtils.getValue(ctx.keyGeneratorName());
    }
    
    /**
     * 取得算法片段.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 算法片段
     */
    private AlgorithmSegment getAlgorithmSegment(final KeyGenerateAlgorithmDefinitionContext ctx) {
        return null == ctx.algorithmDefinition() ? null : (AlgorithmSegment) visit(ctx.algorithmDefinition());
    }
    
    /**
     * {@code context}为空时返回 {@code null}.
     *
     * @param context 上下文
     * @return 实际数据节点对应的标识符文本
     */
    private String getIdentifierValueForDataNodes(final ParseTree context) {
        if (null == context) {
            return null;
        }
        String value = new IdentifierValue(context.getText()).getValue();
        return value.startsWith("'") ? value.substring(1, value.length() - 1) : value.trim();
    }
    
    /**
     * 满足 {@code null == ctx || null == ctx.properties()}时返回 {@code result}.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 配置属性
     */
    private Properties getProperties(final PropertiesDefinitionContext ctx) {
        Properties result = new Properties();
        if (null == ctx || null == ctx.properties()) {
            return result;
        }
        for (PropertyContext each : ctx.properties().property()) {
            result.setProperty(QuoteCharacter.unwrapText(each.key.getText()), QuoteCharacter.unwrapText(each.value.getText()));
        }
        return result;
    }
    
    /**
     * 访问 {@code TableName} 语法节点，构造 {@code TableNameSegment}、{@code IdentifierValue}.
     */
    @Override
    public ASTNode visitTableName(final TableNameContext ctx) {
        return new TableNameSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), new IdentifierValue(ctx.getText()));
    }
    
    /**
     * 访问 {@code ShowShardingTableReferenceRules} 语法节点。本方法内可定位到 {@code ShowShardingTableReferenceRulesStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingTableReferenceRules(final ShowShardingTableReferenceRulesContext ctx) {
        return new ShowShardingTableReferenceRulesStatement(null == ctx.ruleName() ? null : IdentifierValueUtils.getValue(ctx.ruleName()),
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code DatabaseName} 语法节点，构造 {@code DatabaseSegment}、{@code IdentifierValue}.
     */
    @Override
    public ASTNode visitDatabaseName(final DatabaseNameContext ctx) {
        return new DatabaseSegment(ctx.getStart().getStartIndex(), ctx.getStop().getStopIndex(), new IdentifierValue(ctx.getText()));
    }
    
    /**
     * 访问 {@code ShowShardingKeyGenerators} 语法节点。本方法内可定位到 {@code ShowShardingKeyGeneratorsStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingKeyGenerators(final ShowShardingKeyGeneratorsContext ctx) {
        return new ShowShardingKeyGeneratorsStatement(null == ctx.keyGeneratorName() ? null : IdentifierValueUtils.getValue(ctx.keyGeneratorName()),
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code DropShardingKeyGenerator} 语法节点，构造 {@code DropShardingKeyGeneratorStatement}.
     */
    @Override
    public ASTNode visitDropShardingKeyGenerator(final DropShardingKeyGeneratorContext ctx) {
        return new DropShardingKeyGeneratorStatement(null != ctx.ifExists(), ctx.keyGeneratorName().stream().map(IdentifierValueUtils::getValue).collect(Collectors.toList()));
    }
    
    /**
     * 访问 {@code DropShardingAuditor} 语法节点，构造 {@code DropShardingAuditorStatement}.
     */
    @Override
    public ASTNode visitDropShardingAuditor(final DropShardingAuditorContext ctx) {
        return new DropShardingAuditorStatement(null != ctx.ifExists(), ctx.auditorName().stream().map(IdentifierValueUtils::getValue).collect(Collectors.toList()));
    }
    
    /**
     * 访问 {@code ShowShardingAuditors} 语法节点。本方法内可定位到 {@code ShowShardingAuditorsStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingAuditors(final ShowShardingAuditorsContext ctx) {
        return new ShowShardingAuditorsStatement(null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShowDefaultShardingStrategy} 语法节点。本方法内可定位到 {@code ShowDefaultShardingStrategyStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowDefaultShardingStrategy(final ShowDefaultShardingStrategyContext ctx) {
        return new ShowDefaultShardingStrategyStatement(null == ctx.databaseName()
                ? null
                : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShowUnusedShardingAlgorithms} 语法节点。本方法内可定位到 {@code ShowUnusedShardingAlgorithmsStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowUnusedShardingAlgorithms(final ShowUnusedShardingAlgorithmsContext ctx) {
        return new ShowUnusedShardingAlgorithmsStatement(
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 构建分片列.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code String} 类型的结果
     */
    private String buildShardingColumn(final AutoShardingColumnDefinitionContext ctx) {
        return null == ctx.shardingColumn() ? null : IdentifierValueUtils.getValue(ctx.shardingColumn().columnName());
    }
    
    /**
     * 构建分片列.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return {@code String} 类型的结果
     */
    private String buildShardingColumn(final ShardingColumnDefinitionContext ctx) {
        String result = Optional.ofNullable(ctx.shardingColumn()).map(optional -> IdentifierValueUtils.getValue(optional.columnName()))
                .orElseGet(() -> ctx.shardingColumns().columnName().stream().map(IdentifierValueUtils::getValue).collect(Collectors.joining(",")));
        return result.isEmpty() ? null : result;
    }
    
    /**
     * 访问 {@code ShowUnusedShardingKeyGenerators} 语法节点。本方法内可定位到 {@code ShowUnusedShardingKeyGeneratorsStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowUnusedShardingKeyGenerators(final ShowUnusedShardingKeyGeneratorsContext ctx) {
        return new ShowUnusedShardingKeyGeneratorsStatement(
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShowUnusedShardingAuditors} 语法节点。本方法内可定位到 {@code ShowUnusedShardingAuditorsStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowUnusedShardingAuditors(final ShowUnusedShardingAuditorsContext ctx) {
        return new ShowUnusedShardingAuditorsStatement(
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShowShardingTableRulesUsedAlgorithm} 语法节点。本方法内可定位到 {@code ShowShardingTableRulesUsedAlgorithmStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingTableRulesUsedAlgorithm(final ShowShardingTableRulesUsedAlgorithmContext ctx) {
        return new ShowShardingTableRulesUsedAlgorithmStatement(IdentifierValueUtils.getValue(ctx.shardingAlgorithmName()),
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShowShardingTableRulesUsedKeyGenerator} 语法节点。本方法内可定位到 {@code ShowShardingTableRulesUsedKeyGeneratorStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingTableRulesUsedKeyGenerator(final ShowShardingTableRulesUsedKeyGeneratorContext ctx) {
        return new ShowShardingTableRulesUsedKeyGeneratorStatement(IdentifierValueUtils.getValue(ctx.keyGeneratorName()),
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code ShowShardingTableRulesUsedAuditor} 语法节点。本方法内可定位到 {@code ShowShardingTableRulesUsedAuditorStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitShowShardingTableRulesUsedAuditor(final ShowShardingTableRulesUsedAuditorContext ctx) {
        return new ShowShardingTableRulesUsedAuditorStatement(IdentifierValueUtils.getValue(ctx.auditorName()),
                null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())));
    }
    
    /**
     * 访问 {@code CountShardingRule} 语法节点。本方法内可定位到 {@code CountRuleStatement}、{@code FromDatabaseSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitCountShardingRule(final CountShardingRuleContext ctx) {
        return new CountRuleStatement(null == ctx.databaseName() ? null : new FromDatabaseSegment(ctx.FROM().getSymbol().getStartIndex(), (DatabaseSegment) visit(ctx.databaseName())), "SHARDING");
    }
    
    /**
     * 访问 {@code ShowShardingAlgorithmPlugins} 语法节点，构造 {@code ShowPluginsStatement}.
     */
    @Override
    public ASTNode visitShowShardingAlgorithmPlugins(final ShowShardingAlgorithmPluginsContext ctx) {
        return new ShowPluginsStatement("SHARDING_ALGORITHM");
    }
}
