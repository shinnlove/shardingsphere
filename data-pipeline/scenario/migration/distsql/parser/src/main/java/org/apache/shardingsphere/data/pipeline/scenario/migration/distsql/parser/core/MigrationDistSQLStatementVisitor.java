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

package org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.parser.core;

import org.antlr.v4.runtime.tree.ParseTree;
import org.apache.shardingsphere.data.pipeline.distsql.statement.updatable.AlterTransmissionRuleStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.segment.MigrationSourceTargetSegment;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.queryable.ShowMigrationCheckStatusStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.queryable.ShowMigrationListStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.queryable.ShowMigrationRuleStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.queryable.ShowMigrationSourceStorageUnitsStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.queryable.ShowMigrationStatusStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.CheckMigrationStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.CommitMigrationStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.DropMigrationCheckStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.MigrateTableStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.RegisterMigrationSourceStorageUnitStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.RollbackMigrationStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.StartMigrationCheckStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.StartMigrationStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.StopMigrationCheckStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.StopMigrationStatement;
import org.apache.shardingsphere.data.pipeline.scenario.migration.distsql.statement.updatable.UnregisterMigrationSourceStorageUnitStatement;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementBaseVisitor;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.AlgorithmDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.AlterMigrationRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.BatchSizeContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.CheckMigrationContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.CommitMigrationContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.DropMigrationCheckContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.MigrateTableContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.PasswordContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.PropertiesDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.PropertyContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.RateLimiterContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.ReadDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.RegisterMigrationSourceStorageUnitContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.RollbackMigrationContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.ShardingSizeContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.ShowMigrationCheckAlgorithmsContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.ShowMigrationCheckStatusContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.ShowMigrationListContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.ShowMigrationRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.ShowMigrationSourceStorageUnitsContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.ShowMigrationStatusContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.SourceTableNameContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.StartMigrationCheckContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.StartMigrationContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.StopMigrationCheckContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.StopMigrationContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.StorageUnitDefinitionContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.StreamChannelContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.TargetTableNameContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.TransmissionRuleContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.UnregisterMigrationSourceStorageUnitContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.WorkerThreadContext;
import org.apache.shardingsphere.distsql.parser.autogen.MigrationDistSQLStatementParser.WriteDefinitionContext;
import org.apache.shardingsphere.distsql.segment.AlgorithmSegment;
import org.apache.shardingsphere.distsql.segment.DataSourceSegment;
import org.apache.shardingsphere.distsql.segment.HostnameAndPortBasedDataSourceSegment;
import org.apache.shardingsphere.distsql.segment.ReadOrWriteSegment;
import org.apache.shardingsphere.distsql.segment.TransmissionRuleSegment;
import org.apache.shardingsphere.distsql.segment.URLBasedDataSourceSegment;
import org.apache.shardingsphere.distsql.statement.type.ral.queryable.show.ShowPluginsStatement;
import org.apache.shardingsphere.sql.parser.api.ASTNode;
import org.apache.shardingsphere.sql.parser.api.visitor.SQLVisitor;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 将方言语法树上匹配的规则节点转换为框架可消费的解析结果。例如 {@link #visitShowMigrationRule} 处理 {@code ShowMigrationRule} 语法分支。
 * SQL statement visitor for migration DistSQL.
 */
public final class MigrationDistSQLStatementVisitor extends MigrationDistSQLStatementBaseVisitor<ASTNode> implements SQLVisitor<ASTNode> {
    
    /**
     * 访问 {@code ShowMigrationRule} 语法节点，构造 {@code ShowMigrationRuleStatement}.
     */
    @Override
    public ASTNode visitShowMigrationRule(final ShowMigrationRuleContext ctx) {
        return new ShowMigrationRuleStatement();
    }
    
    /**
     * 访问 {@code AlterMigrationRule} 语法节点，构造 {@code AlterTransmissionRuleStatement}.
     */
    @Override
    public ASTNode visitAlterMigrationRule(final AlterMigrationRuleContext ctx) {
        return new AlterTransmissionRuleStatement("MIGRATION", (TransmissionRuleSegment) visit(ctx.transmissionRule()));
    }
    
    /**
     * 访问 {@code TransmissionRule} 语法节点。本方法内可定位到 {@code TransmissionRuleSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitTransmissionRule(final TransmissionRuleContext ctx) {
        TransmissionRuleSegment result = new TransmissionRuleSegment();
        if (null != ctx.readDefinition()) {
            result.setReadSegment((ReadOrWriteSegment) visit(ctx.readDefinition()));
        }
        if (null != ctx.writeDefinition()) {
            result.setWriteSegment((ReadOrWriteSegment) visit(ctx.writeDefinition()));
        }
        if (null != ctx.streamChannel()) {
            result.setStreamChannel((AlgorithmSegment) visit(ctx.streamChannel()));
        }
        return result;
    }
    
    /**
     * 访问 {@code ReadDefinition} 语法节点，构造 {@code ReadOrWriteSegment}.
     */
    @Override
    public ASTNode visitReadDefinition(final ReadDefinitionContext ctx) {
        return new ReadOrWriteSegment(getWorkerThread(ctx.workerThread()), getBatchSize(ctx.batchSize()), getShardingSize(ctx.shardingSize()), getAlgorithmSegment(ctx.rateLimiter()));
    }
    
    /**
     * 访问 {@code WriteDefinition} 语法节点，构造 {@code ReadOrWriteSegment}.
     */
    @Override
    public ASTNode visitWriteDefinition(final WriteDefinitionContext ctx) {
        return new ReadOrWriteSegment(getWorkerThread(ctx.workerThread()), getBatchSize(ctx.batchSize()), getAlgorithmSegment(ctx.rateLimiter()));
    }
    
    /**
     * 取得算法片段.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 算法片段
     */
    private AlgorithmSegment getAlgorithmSegment(final RateLimiterContext ctx) {
        return null == ctx ? null : (AlgorithmSegment) visit(ctx);
    }
    
    /**
     * 将 {@code RateLimiter} 分支交给 {@code visit} 处理.
     */
    @Override
    public ASTNode visitRateLimiter(final RateLimiterContext ctx) {
        return visit(ctx.algorithmDefinition());
    }
    
    /**
     * 将 {@code StreamChannel} 分支交给 {@code visit} 处理.
     */
    @Override
    public ASTNode visitStreamChannel(final StreamChannelContext ctx) {
        return visit(ctx.algorithmDefinition());
    }
    
    /**
     * 取得工作节点线程.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 工作节点线程
     */
    private Integer getWorkerThread(final WorkerThreadContext ctx) {
        return null == ctx ? null : Integer.parseInt(ctx.intValue().getText());
    }
    
    /**
     * 取得批量大小.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 批量大小
     */
    private Integer getBatchSize(final BatchSizeContext ctx) {
        return null == ctx ? null : Integer.parseInt(ctx.intValue().getText());
    }
    
    /**
     * 取得分片大小.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 分片大小
     */
    private Integer getShardingSize(final ShardingSizeContext ctx) {
        return null == ctx ? null : Integer.parseInt(ctx.intValue().getText());
    }
    
    /**
     * 访问 {@code MigrateTable} 语法节点，构造 {@code MigrateTableStatement}.
     */
    @Override
    public ASTNode visitMigrateTable(final MigrateTableContext ctx) {
        String targetDatabaseName = getTargetDatabaseName(ctx.targetTableName());
        MigrationSourceTargetSegment migrationSourceTargetSegment = getMigrationSourceTargetSegment(ctx.sourceTableName(), ctx.targetTableName());
        return new MigrateTableStatement(targetDatabaseName, Collections.singleton(migrationSourceTargetSegment));
    }
    
    /**
     * 取得目标逻辑数据库名称.
     *
     * @param targetContext 目标上下文
     * @return 目标逻辑数据库名称
     */
    private String getTargetDatabaseName(final TargetTableNameContext targetContext) {
        return null == targetContext.owner() ? null : getRequiredIdentifierValue(targetContext.owner());
    }
    
    /**
     * 处理 {@code getMigrationSourceTargetSegment} 时使用 {@link IdentifierValue}、{@link MigrationSourceTargetSegment}.
     *
     * @param sourceContext 来源上下文
     * @param targetContext 目标上下文
     * @return {@code MigrationSourceTargetSegment} 类型的结果
     */
    private MigrationSourceTargetSegment getMigrationSourceTargetSegment(final SourceTableNameContext sourceContext, final TargetTableNameContext targetContext) {
        IdentifierValue sourceDatabaseIdentifier = new IdentifierValue(sourceContext.owner().getText());
        IdentifierValue sourceSchemaIdentifier = null == sourceContext.schema() ? null : new IdentifierValue(sourceContext.schema().getText());
        IdentifierValue sourceTableIdentifier = new IdentifierValue(sourceContext.name().getText());
        IdentifierValue targetTableIdentifier = new IdentifierValue(targetContext.name().getText());
        return new MigrationSourceTargetSegment(sourceDatabaseIdentifier, sourceSchemaIdentifier, sourceTableIdentifier, targetTableIdentifier);
    }
    
    /**
     * 从新建的 {@link IdentifierValue} 开始计算，返回表达式最终取 {@code getValue} 的结果，类型为 {@code String}.
     *
     * @param context 上下文
     * @return 必需标识符值
     */
    private String getRequiredIdentifierValue(final ParseTree context) {
        return new IdentifierValue(context.getText()).getValue();
    }
    
    /**
     * 访问 {@code ShowMigrationList} 语法节点，构造 {@code ShowMigrationListStatement}.
     */
    @Override
    public ASTNode visitShowMigrationList(final ShowMigrationListContext ctx) {
        return new ShowMigrationListStatement();
    }
    
    /**
     * 访问 {@code ShowMigrationStatus} 语法节点，构造 {@code ShowMigrationStatusStatement}.
     */
    @Override
    public ASTNode visitShowMigrationStatus(final ShowMigrationStatusContext ctx) {
        return new ShowMigrationStatusStatement(getRequiredIdentifierValue(ctx.jobId()));
    }
    
    /**
     * 访问 {@code StartMigration} 语法节点，构造 {@code StartMigrationStatement}.
     */
    @Override
    public ASTNode visitStartMigration(final StartMigrationContext ctx) {
        return new StartMigrationStatement(getRequiredIdentifierValue(ctx.jobId()));
    }
    
    /**
     * 访问 {@code StopMigration} 语法节点，构造 {@code StopMigrationStatement}.
     */
    @Override
    public ASTNode visitStopMigration(final StopMigrationContext ctx) {
        return new StopMigrationStatement(getRequiredIdentifierValue(ctx.jobId()));
    }
    
    /**
     * 访问 {@code RollbackMigration} 语法节点，构造 {@code RollbackMigrationStatement}.
     */
    @Override
    public ASTNode visitRollbackMigration(final RollbackMigrationContext ctx) {
        return new RollbackMigrationStatement(getRequiredIdentifierValue(ctx.jobId()));
    }
    
    /**
     * 访问 {@code CommitMigration} 语法节点，构造 {@code CommitMigrationStatement}.
     */
    @Override
    public ASTNode visitCommitMigration(final CommitMigrationContext ctx) {
        return new CommitMigrationStatement(getRequiredIdentifierValue(ctx.jobId()));
    }
    
    /**
     * 访问 {@code CheckMigration} 语法节点。本方法内可定位到 {@code CheckMigrationStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitCheckMigration(final CheckMigrationContext ctx) {
        return new CheckMigrationStatement(getRequiredIdentifierValue(ctx.jobId()), null == ctx.algorithmDefinition() ? null : (AlgorithmSegment) visit(ctx.algorithmDefinition()));
    }
    
    /**
     * 访问 {@code ShowMigrationCheckAlgorithms} 语法节点，构造 {@code ShowPluginsStatement}.
     */
    @Override
    public ASTNode visitShowMigrationCheckAlgorithms(final ShowMigrationCheckAlgorithmsContext ctx) {
        return new ShowPluginsStatement("MIGRATION_CHECK");
    }
    
    /**
     * 访问 {@code AlgorithmDefinition} 语法节点，构造 {@code AlgorithmSegment}.
     */
    @Override
    public ASTNode visitAlgorithmDefinition(final AlgorithmDefinitionContext ctx) {
        return new AlgorithmSegment(getIdentifierValue(ctx.algorithmTypeName()), getProperties(ctx.propertiesDefinition()));
    }
    
    /**
     * 从新建的 {@link IdentifierValue} 开始计算，返回表达式最终取 {@code getValue} 的结果，类型为 {@code String}.
     *
     * @param context 上下文
     * @return 标识符值
     */
    private String getIdentifierValue(final ParseTree context) {
        return new IdentifierValue(context.getText()).getValue();
    }
    
    /**
     * 访问 {@code StorageUnitDefinition} 语法节点。本方法内可定位到 {@code HostnameAndPortBasedDataSourceSegment}、{@code URLBasedDataSourceSegment} 的构造表达式.
     */
    @Override
    public ASTNode visitStorageUnitDefinition(final MigrationDistSQLStatementParser.StorageUnitDefinitionContext ctx) {
        String user = getIdentifierValue(ctx.user());
        String password = null == ctx.password() ? "" : getPassword(ctx.password());
        Properties props = getProperties(ctx.propertiesDefinition());
        return null == ctx.urlSource()
                ? new HostnameAndPortBasedDataSourceSegment(getIdentifierValue(ctx.storageUnitName()),
                        getIdentifierValue(ctx.simpleSource().hostname()), ctx.simpleSource().port().getText(), getIdentifierValue(ctx.simpleSource().dbName()), user, password, props)
                : new URLBasedDataSourceSegment(getIdentifierValue(ctx.storageUnitName()), getIdentifierValue(ctx.urlSource().url()), user, password, props);
    }
    
    /**
     * 取 {@code getIdentifierValue} 的返回值作为本次调用结果.
     *
     * @param ctx 当前语法规则的解析上下文
     * @return 密码
     */
    private String getPassword(final PasswordContext ctx) {
        return getIdentifierValue(ctx);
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
     * 访问 {@code RegisterMigrationSourceStorageUnit} 语法节点。本方法内可定位到 {@code RegisterMigrationSourceStorageUnitStatement} 的构造表达式.
     */
    @Override
    public ASTNode visitRegisterMigrationSourceStorageUnit(final RegisterMigrationSourceStorageUnitContext ctx) {
        Collection<DataSourceSegment> dataSources = new LinkedList<>();
        for (StorageUnitDefinitionContext each : ctx.storageUnitDefinition()) {
            dataSources.add((DataSourceSegment) visit(each));
        }
        return new RegisterMigrationSourceStorageUnitStatement(dataSources);
    }
    
    /**
     * 访问 {@code UnregisterMigrationSourceStorageUnit} 语法节点。本方法内可定位到 {@code UnregisterMigrationSourceStorageUnitStatement}、{@code IdentifierValue} 的构造表达式.
     */
    @Override
    public ASTNode visitUnregisterMigrationSourceStorageUnit(final UnregisterMigrationSourceStorageUnitContext ctx) {
        return new UnregisterMigrationSourceStorageUnitStatement(ctx.storageUnitName().stream().map(ParseTree::getText).map(each -> new IdentifierValue(each).getValue()).collect(Collectors.toList()));
    }
    
    /**
     * 访问 {@code ShowMigrationSourceStorageUnits} 语法节点，构造 {@code ShowMigrationSourceStorageUnitsStatement}.
     */
    @Override
    public ASTNode visitShowMigrationSourceStorageUnits(final ShowMigrationSourceStorageUnitsContext ctx) {
        return new ShowMigrationSourceStorageUnitsStatement();
    }
    
    /**
     * 访问 {@code ShowMigrationCheckStatus} 语法节点，构造 {@code ShowMigrationCheckStatusStatement}.
     */
    @Override
    public ASTNode visitShowMigrationCheckStatus(final ShowMigrationCheckStatusContext ctx) {
        return new ShowMigrationCheckStatusStatement(getRequiredIdentifierValue(ctx.jobId()));
    }
    
    /**
     * 访问 {@code StartMigrationCheck} 语法节点，构造 {@code StartMigrationCheckStatement}.
     */
    @Override
    public ASTNode visitStartMigrationCheck(final StartMigrationCheckContext ctx) {
        return new StartMigrationCheckStatement(getRequiredIdentifierValue(ctx.jobId()));
    }
    
    /**
     * 访问 {@code StopMigrationCheck} 语法节点，构造 {@code StopMigrationCheckStatement}.
     */
    @Override
    public ASTNode visitStopMigrationCheck(final StopMigrationCheckContext ctx) {
        return new StopMigrationCheckStatement(getRequiredIdentifierValue(ctx.jobId()));
    }
    
    /**
     * 访问 {@code DropMigrationCheck} 语法节点，构造 {@code DropMigrationCheckStatement}.
     */
    @Override
    public ASTNode visitDropMigrationCheck(final DropMigrationCheckContext ctx) {
        return new DropMigrationCheckStatement(getRequiredIdentifierValue(ctx.jobId()));
    }
}
