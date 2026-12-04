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

package org.apache.shardingsphere.driver.executor.engine.pushdown.raw;

import org.apache.shardingsphere.driver.jdbc.core.connection.ShardingSphereConnection;
import org.apache.shardingsphere.driver.jdbc.core.resultset.ShardingSphereResultSetFactory;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.config.props.ConfigurationPropertyKey;
import org.apache.shardingsphere.infra.connection.kernel.KernelProcessor;
import org.apache.shardingsphere.infra.executor.checker.PushDownSQLExecutionCheckEngine;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupContext;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupReportContext;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionContext;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.raw.RawExecutor;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.raw.RawSQLExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.raw.callback.RawSQLExecutorCallback;
import org.apache.shardingsphere.infra.executor.sql.execute.result.query.QueryResult;
import org.apache.shardingsphere.infra.executor.sql.prepare.raw.RawExecutionPrepareEngine;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.infra.session.query.QueryContext;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * JDBC 驱动中的{@code DriverRawPushDownExecuteQueryExecutor}，保存连接级上下文、本次执行的过程标识、元数据。
 * Driver raw push down execute query executor.
 */
public final class DriverRawPushDownExecuteQueryExecutor {
    
    /** 连接级上下文.  */
    private final ConnectionContext connectionContext;
    
    /** 本次执行的过程标识.  */
    private final String processId;
    
    private final ShardingSphereMetaData metaData;
    
    /** 配置属性.  */
    private final ConfigurationProperties props;
    
    private final RawExecutor rawExecutor;
    
    /**
     * 由 {@code connection.getProcessId()} 初始化 {@code processId}.
     *
     * @param connection 数据库连接
     * @param metaData 元数据
     * @param rawExecutor raw executor
     */
    public DriverRawPushDownExecuteQueryExecutor(final ShardingSphereConnection connection, final ShardingSphereMetaData metaData, final RawExecutor rawExecutor) {
        connectionContext = connection.getDatabaseConnectionManager().getConnectionContext();
        processId = connection.getProcessId();
        this.metaData = metaData;
        props = metaData.getProps();
        this.rawExecutor = rawExecutor;
    }
    
    /**
     * 在处理过程中构造 {@link ShardingSphereResultSetFactory}。
     * Execute query.
     *
     * @param database 数据库 (database)
     * @param queryContext 本次查询的语句、实参及连接上下文 (query context)
     * @param statement 语句 (statement)
     * @param columnLabelAndIndexMap 结果列标签与下标的映射 (column label and index map)
     * @return result set
     * @throws SQLException SQL exception
     */
    public ResultSet executeQuery(final ShardingSphereDatabase database, final QueryContext queryContext, final Statement statement,
                                  final Map<String, Integer> columnLabelAndIndexMap) throws SQLException {
        List<QueryResult> queryResults = getQueryResults(database, queryContext);
        return new ShardingSphereResultSetFactory(connectionContext, metaData, props, Collections.emptyList())
                .newInstance(database, queryContext, queryResults, statement, columnLabelAndIndexMap);
    }
    
    /**
     * 取得各目标返回的查询结果.
     *
     * @param database 数据库
     * @param queryContext 本次查询的语句、实参及连接上下文
     * @return 各目标返回的查询结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private List<QueryResult> getQueryResults(final ShardingSphereDatabase database, final QueryContext queryContext) throws SQLException {
        ExecutionContext executionContext = new KernelProcessor().generateExecutionContext(queryContext, metaData.getGlobalRuleMetaData(), props);
        new PushDownSQLExecutionCheckEngine().check(database, executionContext);
        return rawExecutor.execute(
                createRawExecutionGroupContext(database, executionContext), queryContext, new RawSQLExecutorCallback()).stream().map(QueryResult.class::cast).collect(Collectors.toList());
    }
    
    /**
     * 处理 {@code createRawExecutionGroupContext} 时使用 {@link RawExecutionPrepareEngine}、{@link ExecutionGroupReportContext}.
     *
     * @param database 数据库
     * @param executionContext 下推执行上下文
     * @return {@code ExecutionGroupContext<RawSQLExecutionUnit>} 类型的结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private ExecutionGroupContext<RawSQLExecutionUnit> createRawExecutionGroupContext(final ShardingSphereDatabase database, final ExecutionContext executionContext) throws SQLException {
        int maxConnectionsSizePerQuery = props.<Integer>getValue(ConfigurationPropertyKey.MAX_CONNECTIONS_SIZE_PER_QUERY);
        return new RawExecutionPrepareEngine(maxConnectionsSizePerQuery, database.getRuleMetaData().getRules()).prepare(database.getName(),
                executionContext, executionContext.getExecutionUnits(), new ExecutionGroupReportContext(processId, database.getName(), connectionContext.getGrantee()));
    }
}
