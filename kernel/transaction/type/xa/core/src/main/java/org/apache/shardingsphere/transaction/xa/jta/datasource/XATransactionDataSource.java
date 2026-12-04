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

package org.apache.shardingsphere.transaction.xa.jta.datasource;

import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.transaction.DialectTransactionOption;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.session.connection.transaction.TransactionOptionReplayCallback;
import org.apache.shardingsphere.infra.util.reflection.ReflectionUtils;
import org.apache.shardingsphere.transaction.xa.jta.connection.XAConnectionWrapper;
import org.apache.shardingsphere.transaction.xa.jta.datasource.swapper.DataSourceSwapper;
import org.apache.shardingsphere.transaction.xa.spi.SingleXAResource;
import org.apache.shardingsphere.transaction.xa.spi.XATransactionManagerProvider;

import javax.sql.DataSource;
import javax.sql.XAConnection;
import javax.sql.XADataSource;
import javax.transaction.RollbackException;
import javax.transaction.Synchronization;
import javax.transaction.SystemException;
import javax.transaction.Transaction;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 由 {@link org.apache.shardingsphere.transaction.xa.XAShardingSphereTransactionManager#newXATransactionDataSource} 构造。
 * XA transaction data source.
 */
@Slf4j
public final class XATransactionDataSource implements AutoCloseable {
    
    private static final Set<String> CONTAINER_DATASOURCE_NAMES = new HashSet<>(Arrays.asList("AtomikosDataSourceBean", "BasicManagedDataSource"));
    
    private final ThreadLocal<Map<Transaction, Collection<Connection>>> enlistedTransactions = ThreadLocal.withInitial(HashMap::new);
    
    private final ThreadLocal<AtomicInteger> uniqueName = ThreadLocal.withInitial(AtomicInteger::new);
    
    private final String resourceName;
    
    private final DataSource dataSource;
    
    private XADataSource xaDataSource;
    
    private XAConnectionWrapper xaConnectionWrapper;
    
    private XATransactionManagerProvider xaTransactionManagerProvider;
    
    public XATransactionDataSource(final DatabaseType databaseType, final String resourceName, final DataSource dataSource, final XATransactionManagerProvider xaTransactionManagerProvider) {
        this.resourceName = resourceName;
        this.dataSource = dataSource;
        if (!CONTAINER_DATASOURCE_NAMES.contains(dataSource.getClass().getSimpleName())) {
            DialectTransactionOption transactionOption = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getTransactionOption();
            xaDataSource = new DataSourceSwapper(databaseType, transactionOption.getXaDriverClassNames()).swap(dataSource);
            xaConnectionWrapper = DatabaseTypedSPILoader.getService(XAConnectionWrapper.class, databaseType);
            this.xaTransactionManagerProvider = xaTransactionManagerProvider;
            xaTransactionManagerProvider.registerRecoveryResource(resourceName, xaDataSource);
        }
    }
    
    /**
     * 取得连接。
     * Get connection.
     *
     * @param transactionOptionReplayCallback 事务选项重放语句设置及参数的回调 (transaction option replay callback)
     * @return XA transaction connection
     * @throws SQLException SQL exception
     * @throws SystemException system exception
     * @throws RollbackException rollback exception
     */
    public Connection getConnection(final TransactionOptionReplayCallback transactionOptionReplayCallback) throws SQLException, SystemException, RollbackException {
        if (CONTAINER_DATASOURCE_NAMES.contains(dataSource.getClass().getSimpleName())) {
            Connection result = dataSource.getConnection();
            replayTransactionOption(result, transactionOptionReplayCallback);
            return result;
        }
        Transaction transaction = xaTransactionManagerProvider.getTransactionManager().getTransaction();
        Connection connection = dataSource.getConnection();
        replayTransactionOption(connection, transactionOptionReplayCallback);
        try {
            enlistResource(connection, transaction);
            // CHECKSTYLE:OFF
        } catch (final RuntimeException | SystemException | RollbackException ex) {
            // CHECKSTYLE:ON
            closeConnection(connection);
            throw ex;
            // CHECKSTYLE:OFF
        } catch (final Exception ex) {
            // CHECKSTYLE:ON
            closeConnection(connection);
            throw new SQLException(ex);
        }
        return connection;
    }
    
    /**
     * 重放事务选项.
     *
     * @param connection 数据库连接
     * @param transactionOptionReplayCallback 事务选项重放语句设置及参数的回调
     * @throws SQLException 处理过程中抛出此异常
     */
    private void replayTransactionOption(final Connection connection, final TransactionOptionReplayCallback transactionOptionReplayCallback) throws SQLException {
        try {
            transactionOptionReplayCallback.replay(connection);
        } catch (final SQLException ex) {
            closeConnection(connection);
            throw ex;
        }
    }
    
    /**
     * 处理 {@code enlistResource} 时使用 {@link SingleXAResource}.
     *
     * @param connection 数据库连接
     * @param transaction 事务
     * @throws SQLException 处理过程中抛出此异常
     * @throws RollbackException 处理过程中抛出此异常
     * @throws SystemException 处理过程中抛出此异常
     */
    private void enlistResource(final Connection connection, final Transaction transaction) throws SQLException, RollbackException, SystemException {
        boolean originalAutoCommit = connection.getAutoCommit();
        XAConnection xaConnection = xaConnectionWrapper.wrap(xaDataSource, connection);
        boolean restoreAutoCommit = originalAutoCommit && !connection.getAutoCommit();
        transaction.enlistResource(new SingleXAResource(resourceName, String.valueOf(uniqueName.get().getAndIncrement()), xaConnection.getXAResource()));
        registerSynchronization(transaction, connection, restoreAutoCommit);
        enlistedTransactions.get().computeIfAbsent(transaction, key -> new LinkedList<>());
        enlistedTransactions.get().get(transaction).add(connection);
    }
    
    private void closeConnection(final Connection connection) {
        try {
            connection.close();
            // CHECKSTYLE:OFF
        } catch (final Throwable ex) {
            // CHECKSTYLE:ON
            log.warn("Failed to close connection after transaction setup failure. Resource: {}", resourceName, ex);
        }
    }
    
    /**
     * 将调用交给 {@code transaction.registerSynchronization}.
     *
     * @param transaction 事务
     * @param connection 数据库连接
     * @param restoreAutoCommit restore auto commit
     * @throws RollbackException 处理过程中抛出此异常
     * @throws SystemException 处理过程中抛出此异常
     */
    private void registerSynchronization(final Transaction transaction, final Connection connection, final boolean restoreAutoCommit) throws RollbackException, SystemException {
        transaction.registerSynchronization(new Synchronization() {
            
            @Override
            public void beforeCompletion() {
                enlistedTransactions.get().remove(transaction);
                uniqueName.remove();
            }
            
            @Override
            public void afterCompletion(final int status) {
                if (restoreAutoCommit) {
                    try {
                        connection.setAutoCommit(true);
                    } catch (final SQLException ex) {
                        log.warn("Failed to restore auto-commit after transaction completion. Resource: {}", resourceName, ex);
                    }
                }
                enlistedTransactions.get().clear();
            }
        });
    }
    
    /**
     * 对 {@code enlistedTransactions} 执行移除对应条目操作.
     */
    @Override
    public void close() {
        if (CONTAINER_DATASOURCE_NAMES.contains(dataSource.getClass().getSimpleName())) {
            close(dataSource);
        } else {
            xaTransactionManagerProvider.removeRecoveryResource(resourceName, xaDataSource);
        }
        enlistedTransactions.remove();
    }
    
    private void close(final DataSource dataSource) {
        try {
            ReflectionUtils.invokeMethod(dataSource.getClass().getDeclaredMethod("close"), dataSource);
        } catch (final ReflectiveOperationException ignored) {
        }
    }
}
