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

package org.apache.shardingsphere.data.pipeline.core.ingest.dumper.inventory.query;

import org.apache.shardingsphere.infra.util.close.QuietlyCloser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 数据管道中的{@code PipelineDatabaseResources}，保存数据库连接、{@code preparedStatement}、JDBC 结果集。
 * Pipeline database resources.
 */
public final class PipelineDatabaseResources implements AutoCloseable {
    
    private final AtomicReference<Connection> connection = new AtomicReference<>();
    
    private final AtomicReference<PreparedStatement> preparedStatement = new AtomicReference<>();
    
    private final AtomicReference<ResultSet> resultSet = new AtomicReference<>();
    
    private final AtomicBoolean ready = new AtomicBoolean(false);
    
    /**
     * 设置连接。
     * Set connection.
     *
     * @param connection 数据库连接 (connection)
     */
    public void setConnection(final Connection connection) {
        this.connection.set(connection);
    }
    
    /**
     * 设置预编译语句。
     * Set prepared statement.
     *
     * @param preparedStatement 预编译语句 (prepared statement)
     */
    public void setPreparedStatement(final PreparedStatement preparedStatement) {
        this.preparedStatement.set(preparedStatement);
    }
    
    /**
     * 取 {@code resultSet.get} 的返回值作为本次调用结果。
     * Get result set.
     *
     * @return result set
     */
    public ResultSet getResultSet() {
        return resultSet.get();
    }
    
    /**
     * 设置结果集。
     * Set result set.
     *
     * @param resultSet JDBC 结果集 (result set)
     */
    public void setResultSet(final ResultSet resultSet) {
        this.resultSet.set(resultSet);
    }
    
    /**
     * 取 {@code ready.get} 的返回值作为本次调用结果。
     * Whether database resources are ready.
     *
     * @return true if database resources are ready, false otherwise
     */
    public boolean isReady() {
        return ready.get();
    }
    
    /**
     * Set database resources ready.
     *
     * @param ready true if database resources are ready, false otherwise
     */
    public void setReady(final boolean ready) {
        this.ready.set(ready);
    }
    
    /**
     * 实现中调用 {@code reset}.
     */
    @Override
    public void close() {
        reset();
    }
    
    /**
     * 对 {@code resultSet} 执行更新取值操作。
     * Reset database resources.
     */
    public void reset() {
        setReady(false);
        QuietlyCloser.close(resultSet.get());
        QuietlyCloser.close(preparedStatement.get());
        QuietlyCloser.close(connection.get());
        resultSet.set(null);
        preparedStatement.set(null);
        connection.set(null);
    }
}
