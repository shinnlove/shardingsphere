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

package org.apache.shardingsphere.mcp.core.tool.handler.execute;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.mcp.support.database.metadata.jdbc.RuntimeDatabaseConfiguration;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP 服务中的{@code MCPJdbcTransactionResourceManager}，保存{@code runtimeDatabases}、{@code transactionResources}。
 * MCP JDBC transaction resource manager.
 */
@RequiredArgsConstructor
public final class MCPJdbcTransactionResourceManager {
    
    @Getter
    private final Map<String, RuntimeDatabaseConfiguration> runtimeDatabases;
    
    private final Map<String, TransactionResourceContext> transactionResources = new ConcurrentHashMap<>();
    
    /**
     * {@code transactionResource}为空时返回 {@code Optional.empty()}。
     * Find the transaction-bound connection for the session.
     *
     * @param sessionId 会话标识 (session identifier)
     * @param databaseName 逻辑数据库名称 (logical database name)
     * @return transaction-bound connection when present
     */
    public Optional<Connection> findTransactionConnection(final String sessionId, final String databaseName) {
        Optional<TransactionResourceContext> transactionResource = findTransactionResourceContext(sessionId);
        if (transactionResource.isEmpty()) {
            return Optional.empty();
        }
        ShardingSpherePreconditions.checkState(transactionResource.get().getDatabaseName().equals(databaseName),
                () -> new IllegalStateException("Cross-database transaction switching is not supported."));
        return Optional.of(transactionResource.get().getConnection());
    }
    
    /**
     * 本方法的异常处理涉及 {@code IllegalStateException}，可从抛出位置向上查看原始失败原因。
     * Begin one session transaction.
     *
     * @param sessionId 会话标识 (session identifier)
     * @param databaseName 逻辑数据库名称 (logical database name)
     * @throws IllegalStateException when the transaction is already active or the connection cannot be opened
     */
    public void beginTransaction(final String sessionId, final String databaseName) {
        Optional<TransactionResourceContext> transactionResource = findTransactionResourceContext(sessionId);
        if (transactionResource.isPresent()) {
            ShardingSpherePreconditions.checkState(transactionResource.get().getDatabaseName().equals(databaseName),
                    () -> new IllegalStateException("Cross-database transaction switching is not supported."));
        }
        ShardingSpherePreconditions.checkState(transactionResource.isEmpty(), () -> new IllegalStateException("Transaction already active."));
        Connection connection;
        try {
            connection = openConnection(databaseName);
        } catch (final SQLException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        }
        try {
            connection.setAutoCommit(false);
            transactionResources.put(sessionId, new TransactionResourceContext(databaseName, connection));
        } catch (final SQLException ex) {
            SQLException failure = close(connection, ex);
            throw new IllegalStateException(failure.getMessage(), failure);
        }
    }
    
    /**
     * 本方法的异常处理涉及 {@code IllegalStateException}，可从抛出位置向上查看原始失败原因。
     * Commit one session transaction.
     *
     * @param sessionId 会话标识 (session identifier)
     * @throws IllegalStateException when commit fails
     */
    public void commitTransaction(final String sessionId) {
        TransactionResourceContext transactionResource = getTransactionResourceContext(sessionId);
        Connection connection = transactionResource.getConnection();
        try {
            connection.commit();
        } catch (final SQLException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        }
        closeCommittedTransaction(sessionId, connection);
    }
    
    /**
     * Roll back one session transaction.
     *
     * @param sessionId session identifier
     */
    public void rollbackTransaction(final String sessionId) {
        rollbackAndClose(sessionId, getTransactionResourceContext(sessionId));
    }
    
    /**
     * 本方法的异常处理涉及 {@code IllegalStateException}，可从抛出位置向上查看原始失败原因。
     * Create one savepoint.
     *
     * @param sessionId 会话标识 (session identifier)
     * @param savepointName savepoint name
     * @throws IllegalStateException when the savepoint cannot be created
     */
    public void createSavepoint(final String sessionId, final String savepointName) {
        TransactionResourceContext transactionResource = getTransactionResourceContext(sessionId);
        String actualSavepointName = normalizeSavepointName(savepointName);
        try {
            transactionResource.addSavepoint(actualSavepointName, transactionResource.getConnection().setSavepoint(actualSavepointName));
        } catch (final SQLException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        }
    }
    
    /**
     * 本方法的异常处理涉及 {@code IllegalStateException}，可从抛出位置向上查看原始失败原因。
     * Roll back to one savepoint.
     *
     * @param sessionId 会话标识 (session identifier)
     * @param savepointName savepoint name
     * @throws IllegalStateException when the savepoint does not exist or rollback fails
     */
    public void rollbackToSavepoint(final String sessionId, final String savepointName) {
        TransactionResourceContext transactionResource = getTransactionResourceContext(sessionId);
        Savepoint savepoint = transactionResource.findSavepoint(normalizeSavepointName(savepointName)).orElseThrow(() -> new IllegalStateException("Savepoint does not exist."));
        try {
            transactionResource.getConnection().rollback(savepoint);
        } catch (final SQLException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        }
    }
    
    /**
     * 本方法的异常处理涉及 {@code IllegalStateException}，可从抛出位置向上查看原始失败原因。
     * Release one savepoint.
     *
     * @param sessionId 会话标识 (session identifier)
     * @param savepointName savepoint name
     * @throws IllegalStateException when the savepoint does not exist or release fails
     */
    public void releaseSavepoint(final String sessionId, final String savepointName) {
        TransactionResourceContext transactionResource = getTransactionResourceContext(sessionId);
        String actualSavepointName = normalizeSavepointName(savepointName);
        Savepoint savepoint = transactionResource.findSavepoint(actualSavepointName).orElseThrow(() -> new IllegalStateException("Savepoint does not exist."));
        try {
            transactionResource.getConnection().releaseSavepoint(savepoint);
            transactionResource.removeSavepoint(actualSavepointName);
        } catch (final SQLException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        }
    }
    
    /**
     * Close one session and roll back pending work.
     *
     * @param sessionId session identifier
     */
    public void closeSession(final String sessionId) {
        findTransactionResourceContext(sessionId).ifPresent(optional -> closeSessionTransaction(sessionId, optional));
    }
    
    /**
     * 使用 Optional 表示查找结果.底层值为空时返回 Optional.empty().
     *
     * @param sessionId 会话标识
     * @return 本次调用返回的 {@code Optional<TransactionResourceContext>}
     */
    private Optional<TransactionResourceContext> findTransactionResourceContext(final String sessionId) {
        return Optional.ofNullable(transactionResources.get(sessionId));
    }
    
    /**
     * 取得事务资源上下文.
     *
     * @param sessionId 会话标识
     * @return 事务资源上下文
     */
    private TransactionResourceContext getTransactionResourceContext(final String sessionId) {
        return findTransactionResourceContext(sessionId).orElseThrow(() -> new IllegalStateException("No active transaction."));
    }
    
    /**
     * 异常分支抛出 {@code IllegalStateException}.
     *
     * @param sessionId 会话标识
     * @param transactionResource 事务资源
     * @throws IllegalStateException 当前状态无法完成该操作
     */
    private void rollbackAndClose(final String sessionId, final TransactionResourceContext transactionResource) {
        try {
            rollbackAndClose(transactionResource.getConnection());
        } catch (final SQLException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        } finally {
            transactionResources.remove(sessionId);
        }
    }
    
    private void rollbackAndClose(final Connection connection) throws SQLException {
        SQLException failure = rollback(connection);
        if (null == failure) {
            failure = resetAutoCommit(connection);
        }
        failure = close(connection, failure);
        throwIfNecessary(failure);
    }
    
    private void closeSessionTransaction(final String sessionId, final TransactionResourceContext transactionResource) {
        try {
            rollbackAndClose(transactionResource.getConnection());
        } catch (final SQLException ignored) {
            // Client disconnects can invalidate the connection before session teardown, so cleanup remains best-effort.
        } finally {
            transactionResources.remove(sessionId);
        }
    }
    
    /**
     * 异常分支抛出 {@code IllegalStateException}.
     *
     * @param sessionId 会话标识
     * @param connection 数据库连接
     * @throws IllegalStateException 当前状态无法完成该操作
     */
    private void closeCommittedTransaction(final String sessionId, final Connection connection) {
        try {
            resetAutoCommitAndClose(connection);
        } catch (final SQLException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        } finally {
            transactionResources.remove(sessionId);
        }
    }
    
    private void resetAutoCommitAndClose(final Connection connection) throws SQLException {
        throwIfNecessary(close(connection, resetAutoCommit(connection)));
    }
    
    private SQLException rollback(final Connection connection) {
        try {
            connection.rollback();
            return null;
        } catch (final SQLException ex) {
            return ex;
        }
    }
    
    private SQLException resetAutoCommit(final Connection connection) {
        try {
            connection.setAutoCommit(true);
            return null;
        } catch (final SQLException ex) {
            return ex;
        }
    }
    
    /**
     * 关闭本对象所管理的底层资源.
     *
     * @param connection 数据库连接
     * @param previousFailure previous failure
     * @return {@code SQLException} 类型的结果
     */
    private SQLException close(final Connection connection, final SQLException previousFailure) {
        try {
            connection.close();
            return previousFailure;
        } catch (final SQLException ex) {
            if (null == previousFailure) {
                return ex;
            }
            previousFailure.addSuppressed(ex);
            return previousFailure;
        }
    }
    
    private void throwIfNecessary(final SQLException failure) throws SQLException {
        if (null != failure) {
            throw failure;
        }
    }
    
    private Connection openConnection(final String databaseName) throws SQLException {
        RuntimeDatabaseConfiguration runtimeDatabaseConfig = Optional.ofNullable(runtimeDatabases.get(databaseName))
                .orElseThrow(() -> new IllegalStateException(String.format("Database `%s` is not configured.", databaseName)));
        return runtimeDatabaseConfig.openConnection(databaseName);
    }
    
    /**
     * 校验失败的分支使用 {@code IllegalArgumentException} 说明失败原因.
     *
     * @param savepointName savepoint name
     * @return 结果
     */
    private String normalizeSavepointName(final String savepointName) {
        String result = Objects.toString(savepointName, "").trim().toUpperCase(Locale.ENGLISH);
        ShardingSpherePreconditions.checkNotEmpty(result, () -> new IllegalArgumentException("Savepoint name is required."));
        return result;
    }
    
    /**
     * MCP 服务中的{@code TransactionResourceContext}，保存逻辑数据库名称、数据库连接、{@code savepoints}.
     */
    @RequiredArgsConstructor
    @Getter
    private static final class TransactionResourceContext {
        
        private final String databaseName;
        
        private final Connection connection;
        
        private final Map<String, Savepoint> savepoints = new ConcurrentHashMap<>();
        
        /**
         * 将调用交给 {@code savepoints.put}.
         *
         * @param savepointName savepoint name
         * @param savepoint savepoint
         */
        private void addSavepoint(final String savepointName, final Savepoint savepoint) {
            savepoints.put(savepointName, savepoint);
        }
        
        /**
         * 使用 Optional 表示查找结果.底层值为空时返回 Optional.empty().
         *
         * @param savepointName savepoint name
         * @return 本次调用返回的 {@code Optional<Savepoint>}
         */
        private Optional<Savepoint> findSavepoint(final String savepointName) {
            return Optional.ofNullable(savepoints.get(savepointName));
        }
        
        /**
         * 将调用交给 {@code savepoints.remove}.
         *
         * @param savepointName savepoint name
         */
        private void removeSavepoint(final String savepointName) {
            savepoints.remove(savepointName);
        }
    }
}
