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

package org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.jdbc;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.executor.kernel.ExecutorEngine;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroupContext;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.SQLExecutorExceptionHandler;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * 将已准备的 JDBC 执行组交给 ExecutorEngine，通过回调执行每个物理任务。连接上下文参与决定是否串行。
 * JDBC executor.
 */
@RequiredArgsConstructor
public final class JDBCExecutor {
    
    private final ExecutorEngine executorEngine;
    
    /** 连接级上下文.  */
    private final ConnectionContext connectionContext;
    
    /**
     * 将分组交给 ExecutorEngine。连接上下文显示已开始分布式事务时，传入串行执行标志。
     * Execute.
     *
     * @param executionGroupContext 执行分组上下文 (execution group context)
     * @param callback 执行回调 (JDBC execute callback)
     * @param <T> class type of return value
     * @return execute result
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public <T> List<T> execute(final ExecutionGroupContext<JDBCExecutionUnit> executionGroupContext, final JDBCExecutorCallback<T> callback) throws SQLException {
        return execute(executionGroupContext, null, callback);
    }
    
    /**
     * 将分组交给 ExecutorEngine。连接上下文显示已开始分布式事务时，传入串行执行标志。
     * Execute.
     *
     * @param executionGroupContext 执行分组上下文 (execution group context)
     * @param firstCallback first JDBC execute callback
     * @param callback 执行回调 (JDBC execute callback)
     * @param <T> class type of return value
     * @return execute result
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public <T> List<T> execute(final ExecutionGroupContext<JDBCExecutionUnit> executionGroupContext,
                               final JDBCExecutorCallback<T> firstCallback, final JDBCExecutorCallback<T> callback) throws SQLException {
        try {
            return executorEngine.execute(executionGroupContext, firstCallback, callback, connectionContext.getTransactionContext().isDistributedTransactionStarted());
        } catch (final SQLException ex) {
            SQLExecutorExceptionHandler.handleException(ex);
            return Collections.emptyList();
        }
    }
}
