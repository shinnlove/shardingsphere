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

package org.apache.shardingsphere.driver.executor.engine.pushdown.jdbc;

import org.apache.shardingsphere.driver.executor.callback.add.StatementAddCallback;
import org.apache.shardingsphere.driver.executor.callback.execute.ExecuteQueryCallbackFactory;
import org.apache.shardingsphere.driver.executor.callback.replay.StatementReplayCallback;
import org.apache.shardingsphere.driver.jdbc.core.connection.ShardingSphereConnection;
import org.apache.shardingsphere.driver.jdbc.core.resultset.ShardingSphereResultSetFactory;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.connection.kernel.KernelProcessor;
import org.apache.shardingsphere.infra.executor.checker.PushDownSQLExecutionCheckEngine;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroup;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupContext;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupReportContext;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionContext;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc.JDBCExecutor;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.DriverExecutionPrepareEngine;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.JDBCDriverType;
import org.apache.shardingsphere.infra.executor.sql.process.ProcessEngine;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.infra.session.query.QueryContext;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 协调一次普通 JDBC 下推查询。取得内核执行单元，准备物理 Statement 并重放参数，执行各组后将 QueryResult 交给结果集工厂。
 * Driver JDBC push down execute query executor.
 */
public final class DriverJDBCPushDownExecuteQueryExecutor {
    
    /** 连接级上下文.  */
    private final ConnectionContext connectionContext;
    
    /** 本次执行的过程标识.  */
    private final String processId;
    
    /** 元数据.  */
    private final ShardingSphereMetaData metaData;
    
    /** 配置属性.  */
    private final ConfigurationProperties props;
    
    private final JDBCExecutor jdbcExecutor;
    
    private final Collection<Statement> statements;
    
    /**
     * 由 {@code connection.getProcessId()} 初始化 {@code processId}.
     *
     * @param connection 数据库连接
     * @param metaData 元数据
     * @param jdbcExecutor jdbc executor
     */
    public DriverJDBCPushDownExecuteQueryExecutor(final ShardingSphereConnection connection, final ShardingSphereMetaData metaData, final JDBCExecutor jdbcExecutor) {
        connectionContext = connection.getDatabaseConnectionManager().getConnectionContext();
        processId = connection.getProcessId();
        this.metaData = metaData;
        props = metaData.getProps();
        this.jdbcExecutor = jdbcExecutor;
        statements = new LinkedList<>();
    }
    
    /**
     * 取得各物理执行组的查询结果，再由 {@link ShardingSphereResultSetFactory} 结合逻辑语句与列标签索引创建应用读取的 ResultSet.
     * Execute query.
     *
     * @param database 数据库 (database)
     * @param queryContext 本次查询的语句、实参及连接上下文 (query context)
     * @param prepareEngine 准备物理连接和语句的执行引擎 (prepare engine)
     * @param statement 语句 (statement)
     * @param columnLabelAndIndexMap 结果列标签与下标的映射 (column label and index map)
     * @param addCallback 登记物理语句的回调 (statement add callback)
     * @param replayCallback 重放语句设置及参数的回调 (statement replay callback)
     * @return JDBC 结果集 (result set)
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    @SuppressWarnings("rawtypes")
    public ResultSet executeQuery(final ShardingSphereDatabase database, final QueryContext queryContext,
                                  final DriverExecutionPrepareEngine<JDBCExecutionUnit, Connection> prepareEngine, final Statement statement,
                                  final Map<String, Integer> columnLabelAndIndexMap,
                                  final StatementAddCallback addCallback, final StatementReplayCallback replayCallback) throws SQLException {
        List<QueryResult> queryResults = getQueryResults(database, queryContext, prepareEngine, addCallback, replayCallback);
        return new ShardingSphereResultSetFactory(connectionContext, metaData, props, statements).newInstance(database, queryContext, queryResults, statement, columnLabelAndIndexMap);
    }
    
    /**
     * 生成并检查下推计划，准备每组资源、重放物理参数并执行查询.无论执行是否成功，均结束本次进程记录.
     *
     * @param database 数据库
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @param prepareEngine 准备物理连接和语句的执行引擎
     * @param addCallback 登记物理语句的回调
     * @param replayCallback 重放语句设置及参数的回调
     * @return 各目标返回的查询结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private List<QueryResult> getQueryResults(final ShardingSphereDatabase database, final QueryContext queryContext, final DriverExecutionPrepareEngine<JDBCExecutionUnit, Connection> prepareEngine,
                                              final StatementAddCallback addCallback, final StatementReplayCallback replayCallback) throws SQLException {
        statements.clear();
        // 到此才把逻辑查询编译成这一次实际需要执行的 SQL 单元。
        ExecutionContext executionContext = new KernelProcessor().generateExecutionContext(queryContext, metaData.getGlobalRuleMetaData(), props);
        new PushDownSQLExecutionCheckEngine().check(database, executionContext);
        ExecutionGroupContext<JDBCExecutionUnit> executionGroupContext = prepareEngine.prepare(database.getName(), executionContext, executionContext.getExecutionUnits(),
                new ExecutionGroupReportContext(processId, database.getName(), connectionContext.getGrantee()));
        for (ExecutionGroup<JDBCExecutionUnit> each : executionGroupContext.getInputGroups()) {
            Collection<Statement> statements = getStatements(each);
            this.statements.addAll(statements);
            addCallback.add(statements, JDBCDriverType.PREPARED_STATEMENT == prepareEngine.getType() ? getParameterSets(each) : Collections.emptyList());
        }
        // 此时每个实际 Statement 都已登记，可按改写后的位置重放参数和 JDBC 设置。
        replayCallback.replay();
        ProcessEngine processEngine = new ProcessEngine();
        try {
            processEngine.executeSQL(executionGroupContext, queryContext);
            return jdbcExecutor.execute(executionGroupContext, new ExecuteQueryCallbackFactory(prepareEngine.getType()).newInstance(database, queryContext));
        } finally {
            processEngine.completeSQLExecution(executionGroupContext.getReportContext().getProcessId());
        }
    }
    
    /**
     * 取得语句集合.
     *
     * @param executionGroup 执行分组
     * @return 语句集合
     */
    private Collection<Statement> getStatements(final ExecutionGroup<JDBCExecutionUnit> executionGroup) {
        Collection<Statement> result = new LinkedList<>();
        for (JDBCExecutionUnit each : executionGroup.getInputs()) {
            result.add(each.getStorageResource());
        }
        return result;
    }
    
    /**
     * 上层入口见 {@link #getQueryResults}.
     *
     * @param executionGroup 执行分组
     * @return 结果
     */
    private Collection<List<Object>> getParameterSets(final ExecutionGroup<JDBCExecutionUnit> executionGroup) {
        Collection<List<Object>> result = new LinkedList<>();
        for (JDBCExecutionUnit each : executionGroup.getInputs()) {
            result.add(each.getExecutionUnit().getSqlUnit().getParameters());
        }
        return result;
    }
}
