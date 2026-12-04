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

package org.apache.shardingsphere.infra.connection.kernel;

import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.checker.SupportedSQLCheckEngine;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.config.props.ConfigurationPropertyKey;
import org.apache.shardingsphere.infra.exception.generic.UnsupportedSQLOperationException;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionContext;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionContextBuilder;
import org.apache.shardingsphere.infra.executor.sql.log.SQLLogger;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.rewrite.SQLRewriteEntry;
import org.apache.shardingsphere.infra.rewrite.engine.result.SQLRewriteResult;
import org.apache.shardingsphere.infra.route.context.RouteContext;
import org.apache.shardingsphere.infra.route.engine.SQLRouteEngine;
import org.apache.shardingsphere.infra.session.query.QueryContext;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table.CreateTableStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table.DropTableStatement;

/**
 * JDBC 与 Proxy 的常规下推入口。把带参数的逻辑查询变成按数据源划分的执行单元。真正借连接、运行 SQL 和读取结果在后续执行器完成。
 * Kernel processor.
 */
@HighFrequencyInvocation
public final class KernelProcessor {
    
    /**
     * 先校验逻辑语句，经 {@link SQLRouteEngine} 选节点，再由 {@link SQLRewriteEntry} 改写物理 SQL。返回的 ExecutionContext 同时保留路由和可执行单元。
     * Generate execution context.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文 (query context)
     * @param globalRuleMetaData 全局规则元数据 (global rule meta data)
     * @param props 配置属性 (configuration properties)
     * @return 可下推的执行上下文 (execution context)
     */
    public ExecutionContext generateExecutionContext(final QueryContext queryContext, final RuleMetaData globalRuleMetaData, final ConfigurationProperties props) {
        check(queryContext);
        // 路由先确定去哪些库、哪些表；这时还没有执行数据库语句。
        RouteContext routeContext = route(queryContext, globalRuleMetaData, props);
        // 使用刚选出的映射生成各目标的 SQL 与参数，交给执行准备阶段。
        SQLRewriteResult rewriteResult = rewrite(queryContext, globalRuleMetaData, props, routeContext);
        ExecutionContext result = createExecutionContext(queryContext, routeContext, rewriteResult);
        logSQL(queryContext, props, result);
        return result;
    }
    
    /**
     * 先拒绝不受支持的临时表 DDL，再根据 Hint 决定是否运行面向规则的 SQL 检查.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     */
    private void check(final QueryContext queryContext) {
        checkUnsupportedTemporaryTableDDL(queryContext);
        if (queryContext.getHintValueContext().isSkipMetadataValidate()) {
            return;
        }
        ShardingSphereDatabase database = queryContext.getUsedDatabase();
        new SupportedSQLCheckEngine().checkSQL(database.getRuleMetaData().getRules(), queryContext.getSqlStatementContext(), database);
    }
    
    /**
     * 检查 CREATE 或 DROP 是否为临时表，命中时在路由前报告不支持的操作.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @throws UnsupportedSQLOperationException 语句属于当前路径不支持的操作
     */
    private void checkUnsupportedTemporaryTableDDL(final QueryContext queryContext) {
        SQLStatement sqlStatement = queryContext.getSqlStatementContext().getSqlStatement();
        if (sqlStatement instanceof CreateTableStatement && ((CreateTableStatement) sqlStatement).isTemporary()) {
            throw new UnsupportedSQLOperationException("CREATE TEMPORARY TABLE");
        }
        if (sqlStatement instanceof DropTableStatement && ((DropTableStatement) sqlStatement).isTemporary()) {
            throw new UnsupportedSQLOperationException("DROP TEMPORARY TABLE");
        }
    }
    
    /**
     * 将当前数据库的规则和配置传给路由引擎，得到数据源、逻辑表和实际表之间的映射.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param globalRuleMetaData 全局规则元数据
     * @param props 配置属性
     * @return 本次请求的路由映射
     */
    private RouteContext route(final QueryContext queryContext, final RuleMetaData globalRuleMetaData, final ConfigurationProperties props) {
        ShardingSphereDatabase database = queryContext.getUsedDatabase();
        return new SQLRouteEngine(database.getRuleMetaData().getRules(), props).route(queryContext, globalRuleMetaData, database);
    }
    
    /**
     * 按本次路由的目标映射改写同一条 SQL 及其参数.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param globalRuleMetaData 全局规则元数据
     * @param props 配置属性
     * @param routeContext 本次请求的路由映射
     * @return 实际 SQL 与改写参数
     */
    private SQLRewriteResult rewrite(final QueryContext queryContext, final RuleMetaData globalRuleMetaData, final ConfigurationProperties props, final RouteContext routeContext) {
        SQLRewriteEntry sqlRewriteEntry = new SQLRewriteEntry(queryContext.getUsedDatabase(), globalRuleMetaData, props);
        return sqlRewriteEntry.rewrite(queryContext, routeContext);
    }
    
    /**
     * 将改写结果与目标数据源配对，并把原始 QueryContext、RouteContext 一并保留.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param routeContext 本次请求的路由映射
     * @param rewriteResult 改写结果
     * @return 可下推的执行上下文
     */
    private ExecutionContext createExecutionContext(final QueryContext queryContext, final RouteContext routeContext, final SQLRewriteResult rewriteResult) {
        return new ExecutionContext(queryContext, ExecutionContextBuilder.build(queryContext.getUsedDatabase(), rewriteResult, queryContext.getSqlStatementContext()), routeContext);
    }
    
    /**
     * 仅在 sql-show 打开时记录逻辑与实际 SQL.适合在断点外核对路由结果和参数改写.
     *
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param props 配置属性
     * @param executionContext 下推执行上下文
     */
    private void logSQL(final QueryContext queryContext, final ConfigurationProperties props, final ExecutionContext executionContext) {
        if (props.<Boolean>getValue(ConfigurationPropertyKey.SQL_SHOW)) {
            SQLLogger.logSQL(queryContext, props.<Boolean>getValue(ConfigurationPropertyKey.SQL_SIMPLE), executionContext);
        }
    }
}
