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

package org.apache.shardingsphere.proxy.backend.connector.jdbc.statement;

import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.protocol.parameter.TypeUnspecifiedSQLParameter;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.ConnectionMode;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.ExecutorJDBCStatementManager;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.StatementOption;
import org.apache.shardingsphere.proxy.backend.session.ConnectionSession;
import org.apache.shardingsphere.proxy.backend.session.PreparedStatementCacheContext;
import org.apache.shardingsphere.proxy.backend.session.PreparedStatementCacheKey;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Proxy 后端执行中的{@code JDBCBackendStatement}，保存客户端连接会话。
 * JDBC backend statement.
 */
public final class JDBCBackendStatement implements ExecutorJDBCStatementManager {
    
    /** 客户端连接会话.  */
    private final ConnectionSession connectionSession;
    
    public JDBCBackendStatement(final ConnectionSession connectionSession) {
        this.connectionSession = Objects.requireNonNull(connectionSession, "connectionSession cannot be null.");
    }
    
    /**
     * 创建JDBC 执行资源.
     */
    @Override
    public Statement createStorageResource(final Connection connection, final ConnectionMode connectionMode, final StatementOption option, final DatabaseType databaseType) throws SQLException {
        Statement result = connection.createStatement();
        if (ConnectionMode.MEMORY_STRICTLY == connectionMode) {
            setFetchSize(result, databaseType);
        }
        return result;
    }
    
    /**
     * 创建JDBC 执行资源.
     */
    @Override
    public Statement createStorageResource(final ExecutionUnit executionUnit, final Connection connection, final int connectionOffset,
                                           final ConnectionMode connectionMode, final StatementOption option, final DatabaseType databaseType) throws SQLException {
        String sql = executionUnit.getSqlUnit().getSql();
        List<Object> params = executionUnit.getSqlUnit().getParameters();
        PreparedStatement result = getPreparedStatement(connection, sql, option.isReturnGeneratedKeys());
        result.clearParameters();
        Iterator<Object> paramIterator = params.iterator();
        for (int index = 1; paramIterator.hasNext(); index++) {
            setParameter(result, index, paramIterator.next());
        }
        if (ConnectionMode.MEMORY_STRICTLY == connectionMode) {
            setFetchSize(result, databaseType);
        }
        return result;
    }
    
    /**
     * 取得预编译语句.
     *
     * @param connection 数据库连接
     * @param sql SQL
     * @param returnGeneratedKeys 是否返回生成的键
     * @return 预编译语句
     * @throws SQLException 处理过程中抛出此异常
     */
    private PreparedStatement getPreparedStatement(final Connection connection, final String sql, final boolean returnGeneratedKeys) throws SQLException {
        Optional<PreparedStatementCacheKey> preparedStatementCacheKey = connectionSession.getCurrentPreparedStatementCacheKey();
        if (!preparedStatementCacheKey.isPresent()) {
            return createPreparedStatement(connection, sql, returnGeneratedKeys);
        }
        PreparedStatementCacheContext cacheContext = connectionSession.getPreparedStatementCacheContext();
        return cacheContext.getOrCreate(connection, sql, returnGeneratedKeys, preparedStatementCacheKey.get(), () -> createPreparedStatement(connection, sql, returnGeneratedKeys));
    }
    
    /**
     * 创建预编译语句.
     *
     * @param connection 数据库连接
     * @param sql SQL
     * @param returnGeneratedKeys 是否返回生成的键
     * @return 预编译语句
     * @throws SQLException 处理过程中抛出此异常
     */
    private PreparedStatement createPreparedStatement(final Connection connection, final String sql, final boolean returnGeneratedKeys) throws SQLException {
        return returnGeneratedKeys ? connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) : connection.prepareStatement(sql);
    }
    
    /**
     * 设置参数.
     *
     * @param preparedStatement 预编译语句
     * @param index 下标
     * @param param param
     * @throws SQLException 处理过程中抛出此异常
     */
    private void setParameter(final PreparedStatement preparedStatement, final int index, final Object param) throws SQLException {
        if (param instanceof TypeUnspecifiedSQLParameter) {
            preparedStatement.setObject(index, param, Types.OTHER);
            return;
        }
        preparedStatement.setObject(index, param);
    }
    
    private void setFetchSize(final Statement statement, final DatabaseType databaseType) throws SQLException {
        Optional<StatementMemoryStrictlyFetchSizeSetter> fetchSizeSetter = DatabaseTypedSPILoader.findService(StatementMemoryStrictlyFetchSizeSetter.class, databaseType);
        if (fetchSizeSetter.isPresent()) {
            fetchSizeSetter.get().setFetchSize(statement);
        }
    }
}
