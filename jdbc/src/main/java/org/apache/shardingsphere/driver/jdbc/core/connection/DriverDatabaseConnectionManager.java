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

package org.apache.shardingsphere.driver.jdbc.core.connection;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import lombok.Getter;
import org.apache.shardingsphere.driver.jdbc.adapter.executor.ForceExecuteTemplate;
import org.apache.shardingsphere.driver.jdbc.adapter.invocation.MethodInvocationRecorder;
import org.apache.shardingsphere.driver.jdbc.core.savepoint.ShardingSphereSavepoint;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.kernel.connection.OverallConnectionNotEnoughException;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.ConnectionMode;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.DatabaseConnectionManager;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;
import org.apache.shardingsphere.infra.session.connection.ConnectionContext;
import org.apache.shardingsphere.infra.session.connection.transaction.TransactionConnectionContext;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.transaction.ConnectionTransaction;
import org.apache.shardingsphere.transaction.rule.TransactionRule;
import org.apache.shardingsphere.transaction.savepoint.ConnectionSavepointManager;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * JDBC 驱动中的{@code DriverDatabaseConnectionManager}，保存会话当前选用的数据库名、管理当前实例元数据和运行状态的上下文、按名称索引的数据源。
 * Database connection manager of ShardingSphere-JDBC.
 */
public final class DriverDatabaseConnectionManager implements DatabaseConnectionManager<Connection>, AutoCloseable {
    
    private final String currentDatabaseName;
    
    private final ContextManager contextManager;
    
    private final Map<String, DataSource> dataSourceMap;
    
    /** 连接级上下文.  */
    @Getter
    private final ConnectionContext connectionContext;
    
    private final Multimap<String, Connection> cachedConnections = LinkedHashMultimap.create();
    
    private final MethodInvocationRecorder<Connection> preTransactionMethodInvocationRecorder = new MethodInvocationRecorder<>();
    
    private final MethodInvocationRecorder<Connection> postConnectionCreationMethodInvocationRecorder = new MethodInvocationRecorder<>();
    
    private final ForceExecuteTemplate<Connection> forceExecuteTemplate = new ForceExecuteTemplate<>();
    
    /**
     * 初始化 {@code connectionContext}，由 {@code ConnectionContext} 承担该对象内的相应职责.
     *
     * @param currentDatabaseName 会话当前选用的数据库名
     * @param contextManager 管理当前实例元数据和运行状态的上下文
     */
    public DriverDatabaseConnectionManager(final String currentDatabaseName, final ContextManager contextManager) {
        this.currentDatabaseName = currentDatabaseName;
        this.contextManager = contextManager;
        dataSourceMap = contextManager.getStorageUnits(currentDatabaseName).entrySet()
                .stream().collect(Collectors.toMap(entry -> getKey(currentDatabaseName, entry.getKey()), entry -> entry.getValue().getDataSource()));
        connectionContext = new ConnectionContext(cachedConnections::keySet);
        connectionContext.setCurrentDatabaseName(currentDatabaseName);
    }
    
    /**
     * 取得键.
     *
     * @param databaseName 逻辑数据库名称
     * @param dataSourceName 数据源名称
     * @return 键
     */
    private String getKey(final String databaseName, final String dataSourceName) {
        return String.join(".", databaseName.toLowerCase(), dataSourceName);
    }
    
    /**
     * 取得连接事务。
     * Get connection transaction.
     *
     * @return connection transaction
     */
    public ConnectionTransaction getConnectionTransaction() {
        TransactionRule rule = contextManager.getMetaDataContexts().getMetaData().getGlobalRuleMetaData().getSingleRule(TransactionRule.class);
        return new ConnectionTransaction(rule, connectionContext.getTransactionContext());
    }
    
    /**
     * 上层入口见 {@link #doBegin}。
     * Set auto commit.
     *
     * @param autoCommit auto commit
     * @throws SQLException SQL exception
     */
    public void setAutoCommit(final boolean autoCommit) throws SQLException {
        postConnectionCreationMethodInvocationRecorder.record("setAutoCommit", connection -> connection.setAutoCommit(autoCommit));
        forceExecuteTemplate.execute(getCachedConnections(), connection -> connection.setAutoCommit(autoCommit));
        if (autoCommit) {
            clearCachedConnections();
        }
    }
    
    /**
     * 取 {@code cachedConnections.values} 的返回值作为本次调用结果.
     *
     * @return 结果集合，元素类型为 {@code Connection}
     */
    private Collection<Connection> getCachedConnections() {
        return cachedConnections.values();
    }
    
    /**
     * 取 {@code cachedConnections.size} 的返回值作为本次调用结果。
     * Get cached physical connection size.
     *
     * @return cached physical connection size
     */
    public int getConnectionSize() {
        return cachedConnections.size();
    }
    
    /**
     * Clear cached connections.
     *
     * @throws SQLException SQL exception
     */
    public void clearCachedConnections() throws SQLException {
        try {
            forceExecuteTemplate.execute(cachedConnections.values(), Connection::close);
        } finally {
            cachedConnections.clear();
        }
    }
    
    /**
     * Begin transaction.
     *
     * @throws SQLException SQL exception
     */
    public void begin() throws SQLException {
        ConnectionTransaction connectionTransaction = getConnectionTransaction();
        connectionContext.getTransactionContext().beginTransaction(connectionTransaction.getTransactionType().name(), connectionTransaction.getDistributedTransactionManager());
        if (!connectionTransaction.isLocalTransaction()) {
            close();
        }
        doBegin(connectionTransaction);
    }
    
    private void doBegin(final ConnectionTransaction connectionTransaction) throws SQLException {
        if (connectionTransaction.isLocalTransaction()) {
            setAutoCommit(false);
        } else {
            connectionTransaction.begin();
        }
    }
    
    /**
     * Commit.
     *
     * @throws SQLException SQL exception
     */
    public void commit() throws SQLException {
        ConnectionTransaction connectionTransaction = getConnectionTransaction();
        if (!connectionContext.getTransactionContext().isInTransaction() && !connectionTransaction.isInDistributedTransaction()) {
            return;
        }
        try {
            if (connectionTransaction.isLocalTransaction() && connectionContext.getTransactionContext().isExceptionOccur()) {
                forceExecuteTemplate.execute(getCachedConnections(), Connection::rollback);
            } else if (connectionTransaction.isLocalTransaction()) {
                forceExecuteTemplate.execute(getCachedConnections(), Connection::commit);
            } else {
                connectionTransaction.commit();
            }
        } finally {
            clear();
        }
    }
    
    /**
     * Rollback.
     *
     * @throws SQLException SQL exception
     */
    public void rollback() throws SQLException {
        ConnectionTransaction connectionTransaction = getConnectionTransaction();
        if (!connectionContext.getTransactionContext().isInTransaction() && !connectionTransaction.isInDistributedTransaction()) {
            return;
        }
        try {
            if (connectionTransaction.isLocalTransaction()) {
                forceExecuteTemplate.execute(getCachedConnections(), Connection::rollback);
            } else {
                connectionTransaction.rollback();
            }
        } finally {
            clear();
        }
    }
    
    /**
     * Rollback to savepoint.
     *
     * @param savepoint savepoint
     * @throws SQLException SQL exception
     */
    public void rollback(final Savepoint savepoint) throws SQLException {
        for (Connection each : getCachedConnections()) {
            ConnectionSavepointManager.getInstance().rollbackToSavepoint(each, savepoint.getSavepointName());
        }
        connectionContext.getTransactionContext().setExceptionOccur(false);
    }
    
    /**
     * 对 {@code postConnectionCreationMethodInvocationRecorder} 执行移除对应条目操作.
     */
    private void clear() {
        postConnectionCreationMethodInvocationRecorder.remove("setSavepoint");
        for (Connection each : getCachedConnections()) {
            ConnectionSavepointManager.getInstance().transactionFinished(each);
        }
        connectionContext.close();
    }
    
    /**
     * 处理 {@code setSavepoint} 时使用 {@link ShardingSphereSavepoint}。
     * Set savepoint.
     *
     * @param savepointName savepoint name
     * @return savepoint savepoint
     * @throws SQLException SQL exception
     */
    public Savepoint setSavepoint(final String savepointName) throws SQLException {
        ShardingSphereSavepoint result = new ShardingSphereSavepoint(savepointName);
        for (Connection each : getCachedConnections()) {
            ConnectionSavepointManager.getInstance().setSavepoint(each, savepointName);
        }
        postConnectionCreationMethodInvocationRecorder.record("setSavepoint", target -> ConnectionSavepointManager.getInstance().setSavepoint(target, savepointName));
        return result;
    }
    
    /**
     * 处理 {@code setSavepoint} 时使用 {@link ShardingSphereSavepoint}。
     * Set savepoint.
     *
     * @return savepoint savepoint
     * @throws SQLException SQL exception
     */
    public Savepoint setSavepoint() throws SQLException {
        ShardingSphereSavepoint result = new ShardingSphereSavepoint();
        for (Connection each : getCachedConnections()) {
            ConnectionSavepointManager.getInstance().setSavepoint(each, result.getSavepointName());
        }
        postConnectionCreationMethodInvocationRecorder.record("setSavepoint", target -> ConnectionSavepointManager.getInstance().setSavepoint(target, result.getSavepointName()));
        return result;
    }
    
    /**
     * 对 {@code postConnectionCreationMethodInvocationRecorder} 执行移除对应条目操作。
     * Release savepoint.
     *
     * @param savepoint savepoint
     * @throws SQLException SQL exception
     */
    public void releaseSavepoint(final Savepoint savepoint) throws SQLException {
        postConnectionCreationMethodInvocationRecorder.remove("setSavepoint");
        for (Connection each : getCachedConnections()) {
            ConnectionSavepointManager.getInstance().releaseSavepoint(each, savepoint.getSavepointName());
        }
    }
    
    /**
     * 取得事务隔离级别。
     * Get transaction isolation.
     *
     * @return transaction isolation level
     * @throws SQLException SQL exception
     */
    public Optional<Integer> getTransactionIsolation() throws SQLException {
        return cachedConnections.values().isEmpty() ? Optional.empty() : Optional.of(cachedConnections.values().iterator().next().getTransactionIsolation());
    }
    
    /**
     * 设置事务隔离级别。
     * Set transaction isolation.
     *
     * @param level transaction isolation level
     * @throws SQLException SQL exception
     */
    public void setTransactionIsolation(final int level) throws SQLException {
        preTransactionMethodInvocationRecorder.record("setTransactionIsolation", connection -> connection.setTransactionIsolation(level));
        forceExecuteTemplate.execute(cachedConnections.values(), connection -> connection.setTransactionIsolation(level));
    }
    
    /**
     * Set read only.
     *
     * @param readOnly read only
     * @throws SQLException SQL exception
     */
    public void setReadOnly(final boolean readOnly) throws SQLException {
        preTransactionMethodInvocationRecorder.record("setReadOnly", connection -> connection.setReadOnly(readOnly));
        forceExecuteTemplate.execute(cachedConnections.values(), connection -> connection.setReadOnly(readOnly));
    }
    
    /**
     * Whether connection valid.
     *
     * @param timeout timeout
     * @return connection valid or not
     * @throws SQLException SQL exception
     */
    public boolean isValid(final int timeout) throws SQLException {
        for (Connection each : cachedConnections.values()) {
            if (!each.isValid(timeout)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Get random physical data source name.
     *
     * @return random physical data source name
     */
    public String getRandomPhysicalDataSourceName() {
        return getRandomPhysicalDatabaseAndDataSourceName()[1];
    }
    
    /**
     * 由 {@link #getRandomPhysicalDataSourceName} 和 {@link #getRandomConnection} 复用该处理步骤.
     *
     * @return {@code String[]} 类型的结果
     */
    private String[] getRandomPhysicalDatabaseAndDataSourceName() {
        Collection<String> cachedPhysicalDataSourceNames = Sets.intersection(dataSourceMap.keySet(), cachedConnections.keySet());
        Collection<String> databaseAndDatasourceNames = cachedPhysicalDataSourceNames.isEmpty() ? dataSourceMap.keySet() : cachedPhysicalDataSourceNames;
        return new ArrayList<>(databaseAndDatasourceNames).get(ThreadLocalRandom.current().nextInt(databaseAndDatasourceNames.size())).split("\\.");
    }
    
    /**
     * Get random connection.
     *
     * @return random connection
     * @throws SQLException SQL exception
     */
    public Connection getRandomConnection() throws SQLException {
        String[] databaseAndDataSourceName = getRandomPhysicalDatabaseAndDataSourceName();
        return getConnections0(databaseAndDataSourceName[0], databaseAndDataSourceName[1], 0, 1, ConnectionMode.MEMORY_STRICTLY).get(0);
    }
    
    /**
     * 此方法实现 {@link DatabaseConnectionManager#getConnections} 定义的契约.
     */
    @Override
    public List<Connection> getConnections(final String databaseName, final String dataSourceName, final int connectionOffset, final int connectionSize,
                                           final ConnectionMode connectionMode) throws SQLException {
        return getConnections0(databaseName, dataSourceName, connectionOffset, connectionSize, connectionMode);
    }
    
    /**
     * 由 {@link #getRandomConnection} 和 {@link #getConnections} 复用该处理步骤.
     *
     * @param databaseName 逻辑数据库名称
     * @param dataSourceName 数据源名称
     * @param connectionOffset 连接偏移量
     * @param connectionSize 连接大小
     * @param connectionMode 连接模式
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    @HighFrequencyInvocation
    private List<Connection> getConnections0(final String databaseName, final String dataSourceName, final int connectionOffset, final int connectionSize,
                                             final ConnectionMode connectionMode) throws SQLException {
        String cacheKey = getKey(databaseName, dataSourceName);
        DataSource dataSource = getDataSource(databaseName, dataSourceName, cacheKey);
        Collection<Connection> connections;
        synchronized (cachedConnections) {
            connections = cachedConnections.get(cacheKey);
        }
        List<Connection> result;
        int maxConnectionSize = connectionOffset + connectionSize;
        if (connections.size() >= maxConnectionSize) {
            result = new ArrayList<>(connections).subList(connectionOffset, maxConnectionSize);
        } else if (connections.isEmpty()) {
            Collection<Connection> newConnections = createConnections(databaseName, dataSourceName, dataSource, maxConnectionSize, connectionMode);
            result = new ArrayList<>(newConnections).subList(connectionOffset, maxConnectionSize);
            synchronized (cachedConnections) {
                cachedConnections.putAll(cacheKey, newConnections);
            }
        } else {
            List<Connection> allConnections = new ArrayList<>(maxConnectionSize);
            allConnections.addAll(connections);
            Collection<Connection> newConnections = createConnections(databaseName, dataSourceName, dataSource, maxConnectionSize - connections.size(), connectionMode);
            allConnections.addAll(newConnections);
            result = allConnections.subList(connectionOffset, maxConnectionSize);
            synchronized (cachedConnections) {
                cachedConnections.putAll(cacheKey, newConnections);
            }
        }
        return result;
    }
    
    /**
     * 取得数据源.
     *
     * @param databaseName 逻辑数据库名称
     * @param dataSourceName 数据源名称
     * @param cacheKey 缓存键
     * @return 数据源
     * @throws SQLException 处理过程中抛出此异常
     */
    private DataSource getDataSource(final String databaseName, final String dataSourceName, final String cacheKey) throws SQLException {
        if (!currentDatabaseName.equals(databaseName) || connectionContext.getTransactionContext().isTransactionStarted()) {
            DataSource dataSource = currentDatabaseName.equals(databaseName) ? dataSourceMap.get(cacheKey) : contextManager.getStorageUnits(databaseName).get(dataSourceName).getDataSource();
            ShardingSpherePreconditions.checkNotNull(dataSource, () -> new NullPointerException(String.format("Missing the data source name: '%s'", dataSourceName)));
            return dataSource;
        }
        StorageUnit storageUnit = contextManager.getStorageUnits(databaseName).get(dataSourceName);
        ShardingSpherePreconditions.checkNotNull(storageUnit, () -> new NullPointerException(String.format("Missing the data source name: '%s'", dataSourceName)));
        DataSource result = storageUnit.getDataSource();
        if (result != dataSourceMap.get(cacheKey)) {
            forceExecuteTemplate.execute(cachedConnections.removeAll(cacheKey), Connection::close);
            dataSourceMap.put(cacheKey, result);
        }
        return result;
    }
    
    /**
     * 处理 {@code createConnections}，将结果作为 {@code List<Connection>} 交还调用方.
     *
     * @param databaseName 逻辑数据库名称
     * @param dataSourceName 数据源名称
     * @param dataSource 数据源
     * @param connectionSize 连接大小
     * @param connectionMode 连接模式
     * @return 结果集合，元素类型为 {@code Connection}
     * @throws SQLException 处理过程中抛出此异常
     */
    @SuppressWarnings("SynchronizationOnLocalVariableOrMethodParameter")
    private List<Connection> createConnections(final String databaseName, final String dataSourceName, final DataSource dataSource, final int connectionSize,
                                               final ConnectionMode connectionMode) throws SQLException {
        if (1 == connectionSize) {
            Connection connection = createConnection(databaseName, dataSourceName, dataSource, connectionContext.getTransactionContext());
            try {
                postConnectionCreationMethodInvocationRecorder.replay(connection);
            } catch (final SQLException ex) {
                connection.close();
                throw ex;
            }
            return Collections.singletonList(connection);
        }
        if (ConnectionMode.CONNECTION_STRICTLY == connectionMode) {
            return createConnections(databaseName, dataSourceName, dataSource, connectionSize, connectionContext.getTransactionContext());
        }
        synchronized (dataSource) {
            return createConnections(databaseName, dataSourceName, dataSource, connectionSize, connectionContext.getTransactionContext());
        }
    }
    
    /**
     * 本方法的异常处理涉及 {@code OverallConnectionNotEnoughException}，可从抛出位置向上查看原始失败原因.
     *
     * @param databaseName 逻辑数据库名称
     * @param dataSourceName 数据源名称
     * @param dataSource 数据源
     * @param connectionSize 连接大小
     * @param transactionConnectionContext 事务连接级上下文
     * @return 结果
     * @throws SQLException 处理过程中抛出此异常
     */
    private List<Connection> createConnections(final String databaseName, final String dataSourceName, final DataSource dataSource, final int connectionSize,
                                               final TransactionConnectionContext transactionConnectionContext) throws SQLException {
        List<Connection> result = new ArrayList<>(connectionSize);
        for (int i = 0; i < connectionSize; i++) {
            try {
                Connection connection = createConnection(databaseName, dataSourceName, dataSource, transactionConnectionContext);
                postConnectionCreationMethodInvocationRecorder.replay(connection);
                result.add(connection);
            } catch (final SQLException ex) {
                for (Connection each : result) {
                    each.close();
                }
                throw new OverallConnectionNotEnoughException(connectionSize, result.size(), ex).toSQLException();
            }
        }
        return result;
    }
    
    /**
     * 创建连接.
     *
     * @param databaseName 逻辑数据库名称
     * @param dataSourceName 数据源名称
     * @param dataSource 数据源
     * @param transactionConnectionContext 事务连接级上下文
     * @return 数据库连接
     * @throws SQLException 处理过程中抛出此异常
     */
    private Connection createConnection(final String databaseName, final String dataSourceName, final DataSource dataSource,
                                        final TransactionConnectionContext transactionConnectionContext) throws SQLException {
        Optional<Connection> connectionInTransaction = getConnectionTransaction().getConnection(
                databaseName, dataSourceName, transactionConnectionContext, preTransactionMethodInvocationRecorder::replay);
        if (connectionInTransaction.isPresent()) {
            return connectionInTransaction.get();
        }
        Connection result = dataSource.getConnection();
        try {
            preTransactionMethodInvocationRecorder.replay(result);
        } catch (final SQLException ex) {
            result.close();
            throw ex;
        }
        return result;
    }
    
    /**
     * 实现中调用 {@code clearCachedConnections}.
     */
    @Override
    public void close() throws SQLException {
        clearCachedConnections();
    }
}
