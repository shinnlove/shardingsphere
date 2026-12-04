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

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.driver.exception.ConnectionClosedException;
import org.apache.shardingsphere.driver.jdbc.adapter.AbstractConnectionAdapter;
import org.apache.shardingsphere.driver.jdbc.adapter.executor.ForceExecuteTemplate;
import org.apache.shardingsphere.driver.jdbc.core.datasource.metadata.ShardingSphereDatabaseMetaData;
import org.apache.shardingsphere.driver.jdbc.core.statement.ShardingSpherePreparedStatement;
import org.apache.shardingsphere.driver.jdbc.core.statement.ShardingSphereStatement;
import org.apache.shardingsphere.driver.jdbc.core.statement.StatementManager;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.executor.sql.process.ProcessEngine;
import org.apache.shardingsphere.infra.session.connection.transaction.TransactionConnectionContext;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.transaction.ConnectionTransaction.DistributedTransactionOperationType;
import org.apache.shardingsphere.transaction.rule.TransactionRule;

import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;

/**
 * 应用拿到的逻辑 JDBC 连接。语句对象引用它取得会话和元数据，物理连接的获取、事务状态和资源释放由连接管理器协调。
 * ShardingSphere connection.
 */
@HighFrequencyInvocation
@Slf4j
public final class ShardingSphereConnection extends AbstractConnectionAdapter {
    
    private final ProcessEngine processEngine = new ProcessEngine();
    
    private final ForceExecuteTemplate<StatementManager> forceExecuteTemplate = new ForceExecuteTemplate<>();
    
    /** 会话当前选用的数据库名.  */
    @Getter
    private final String currentDatabaseName;
    
    /** 管理当前实例元数据和运行状态的上下文.  */
    @Getter
    private final ContextManager contextManager;
    
    /** 后端连接管理器.  */
    @Getter
    private final DriverDatabaseConnectionManager databaseConnectionManager;
    
    private final Collection<StatementManager> statementManagers = new ConcurrentLinkedQueue<>();
    
    /** 本次执行的过程标识.  */
    @Getter
    private final String processId;
    
    private boolean autoCommit = true;
    
    private int transactionIsolation = TRANSACTION_READ_UNCOMMITTED;
    
    private boolean readOnly;
    
    private volatile boolean closed;
    
    /**
     * 由 {@code processEngine.connect(currentDatabaseName)} 初始化 {@code processId}.
     *
     * @param currentDatabaseName 会话当前选用的数据库名
     * @param contextManager 管理当前实例元数据和运行状态的上下文
     */
    public ShardingSphereConnection(final String currentDatabaseName, final ContextManager contextManager) {
        this.currentDatabaseName = currentDatabaseName;
        this.contextManager = contextManager;
        databaseConnectionManager = new DriverDatabaseConnectionManager(currentDatabaseName, contextManager);
        processId = processEngine.connect(currentDatabaseName);
    }
    
    /**
     * Begin transaction if needed when auto commit is false.
     *
     * @throws SQLException SQL exception
     */
    public void beginTransactionIfNeededWhenAutoCommitFalse() throws SQLException {
        if (autoCommit || databaseConnectionManager.getConnectionContext().getTransactionContext().isInTransaction()) {
            return;
        }
        databaseConnectionManager.begin();
    }
    
    /**
     * 创建 {@link ShardingSphereDatabaseMetaData} 作为返回值.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public DatabaseMetaData getMetaData() throws SQLException {
        return new ShardingSphereDatabaseMetaData(this);
    }
    
    /**
     * 为这条逻辑连接创建预编译语句.返回对象保留逻辑 SQL，物理 PreparedStatement 由执行准备阶段创建或复用.
     *
     * @param sql SQL
     * @return 预编译语句
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public PreparedStatement prepareStatement(final String sql) throws SQLException {
        return new ShardingSpherePreparedStatement(this, sql);
    }
    
    /**
     * 为这条逻辑连接创建预编译语句.返回对象保留逻辑 SQL，物理 PreparedStatement 由执行准备阶段创建或复用.
     *
     * @param sql SQL
     * @param resultSetType JDBC 结果集类型
     * @param resultSetConcurrency JDBC 结果集并发模式
     * @return 预编译语句
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int resultSetType, final int resultSetConcurrency) throws SQLException {
        return new ShardingSpherePreparedStatement(this, sql, resultSetType, resultSetConcurrency);
    }
    
    /**
     * 为这条逻辑连接创建预编译语句.返回对象保留逻辑 SQL，物理 PreparedStatement 由执行准备阶段创建或复用.
     *
     * @param sql SQL
     * @param resultSetType JDBC 结果集类型
     * @param resultSetConcurrency JDBC 结果集并发模式
     * @param resultSetHoldability 提交事务时的结果集保持方式
     * @return 预编译语句
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int resultSetType, final int resultSetConcurrency, final int resultSetHoldability) throws SQLException {
        return new ShardingSpherePreparedStatement(this, sql, resultSetType, resultSetConcurrency, resultSetHoldability);
    }
    
    /**
     * 为这条逻辑连接创建预编译语句.返回对象保留逻辑 SQL，物理 PreparedStatement 由执行准备阶段创建或复用.
     *
     * @param sql SQL
     * @param autoGeneratedKeys JDBC 生成键选项，取 Statement.RETURN_GENERATED_KEYS 或 Statement.NO_GENERATED_KEYS
     * @return 预编译语句
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int autoGeneratedKeys) throws SQLException {
        return new ShardingSpherePreparedStatement(this, sql, autoGeneratedKeys);
    }
    
    /**
     * 为这条逻辑连接创建预编译语句.返回对象保留逻辑 SQL，物理 PreparedStatement 由执行准备阶段创建或复用.
     *
     * @param sql SQL
     * @param columnIndexes 列索引集合
     * @return 预编译语句
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final int[] columnIndexes) throws SQLException {
        return new ShardingSpherePreparedStatement(this, sql, Statement.RETURN_GENERATED_KEYS);
    }
    
    /**
     * 为这条逻辑连接创建预编译语句.返回对象保留逻辑 SQL，物理 PreparedStatement 由执行准备阶段创建或复用.
     *
     * @param sql SQL
     * @param columnNames 列名集合
     * @return 预编译语句
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public PreparedStatement prepareStatement(final String sql, final String[] columnNames) throws SQLException {
        return new ShardingSpherePreparedStatement(this, sql, columnNames);
    }
    
    /**
     * 创建 {@link ShardingSphereStatement} 作为返回值.
     *
     * @return JDBC 语句
     */
    @Override
    public Statement createStatement() {
        return new ShardingSphereStatement(this);
    }
    
    /**
     * 创建 {@link ShardingSphereStatement} 作为返回值.
     *
     * @param resultSetType JDBC 结果集类型
     * @param resultSetConcurrency JDBC 结果集并发模式
     * @return JDBC 语句
     */
    @Override
    public Statement createStatement(final int resultSetType, final int resultSetConcurrency) {
        return new ShardingSphereStatement(this, resultSetType, resultSetConcurrency);
    }
    
    /**
     * 创建 {@link ShardingSphereStatement} 作为返回值.
     *
     * @param resultSetType JDBC 结果集类型
     * @param resultSetConcurrency JDBC 结果集并发模式
     * @param resultSetHoldability 提交事务时的结果集保持方式
     * @return JDBC 语句
     */
    @Override
    public Statement createStatement(final int resultSetType, final int resultSetConcurrency, final int resultSetHoldability) {
        return new ShardingSphereStatement(this, resultSetType, resultSetConcurrency, resultSetHoldability);
    }
    
    /**
     * 返回当前保存的 {@code autoCommit}.
     */
    @Override
    public boolean getAutoCommit() {
        return autoCommit;
    }
    
    /**
     * 执行 {@code setAutoCommit} 负责的处理步骤.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public void setAutoCommit(final boolean autoCommit) throws SQLException {
        this.autoCommit = autoCommit;
        if (databaseConnectionManager.getConnectionTransaction().isLocalTransaction()) {
            processLocalTransaction();
        } else {
            processDistributedTransaction();
        }
    }
    
    /**
     * 上层入口见 {@link #setAutoCommit}.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void processLocalTransaction() throws SQLException {
        databaseConnectionManager.setAutoCommit(autoCommit);
        TransactionConnectionContext transactionContext = databaseConnectionManager.getConnectionContext().getTransactionContext();
        if (autoCommit && transactionContext.isInTransaction()) {
            transactionContext.close();
            return;
        }
        if (!autoCommit && !transactionContext.isInTransaction()) {
            transactionContext.beginTransaction(contextManager.getMetaDataContexts().getMetaData().getGlobalRuleMetaData().getSingleRule(TransactionRule.class).getDefaultType().name(),
                    databaseConnectionManager.getConnectionTransaction().getDistributedTransactionManager());
        }
    }
    
    /**
     * 满足 {@code !operationType.isPresent()}时提前结束本次处理.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void processDistributedTransaction() throws SQLException {
        Optional<DistributedTransactionOperationType> operationType = databaseConnectionManager.getConnectionTransaction().getDistributedTransactionOperationType(autoCommit);
        if (!operationType.isPresent()) {
            return;
        }
        if (DistributedTransactionOperationType.BEGIN == operationType.get()) {
            databaseConnectionManager.begin();
        } else {
            databaseConnectionManager.commit();
        }
    }
    
    /**
     * 将调用交给 {@code databaseConnectionManager.commit}.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public void commit() throws SQLException {
        databaseConnectionManager.commit();
    }
    
    /**
     * 将调用交给 {@code databaseConnectionManager.rollback}.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public void rollback() throws SQLException {
        databaseConnectionManager.rollback();
    }
    
    /**
     * 校验失败的分支使用 {@code SQLFeatureNotSupportedException} 说明失败原因.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public void rollback(final Savepoint savepoint) throws SQLException {
        checkClose();
        ShardingSpherePreconditions.checkState(databaseConnectionManager.getConnectionTransaction().isHoldTransaction(autoCommit) || !isSchemaSupportedDatabaseType(),
                () -> new SQLFeatureNotSupportedException("ROLLBACK TO SAVEPOINT can only be used in transaction blocks"));
        databaseConnectionManager.rollback(savepoint);
    }
    
    /**
     * 校验失败的分支使用 {@code SQLFeatureNotSupportedException} 说明失败原因.
     *
     * @param name 名称
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public Savepoint setSavepoint(final String name) throws SQLException {
        checkClose();
        ShardingSpherePreconditions.checkState(databaseConnectionManager.getConnectionTransaction().isHoldTransaction(autoCommit) || !isSchemaSupportedDatabaseType(),
                () -> new SQLFeatureNotSupportedException("Savepoint can only be used in transaction blocks"));
        return databaseConnectionManager.setSavepoint(name);
    }
    
    /**
     * 校验失败的分支使用 {@code SQLFeatureNotSupportedException} 说明失败原因.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public Savepoint setSavepoint() throws SQLException {
        checkClose();
        ShardingSpherePreconditions.checkState(databaseConnectionManager.getConnectionTransaction().isHoldTransaction(autoCommit) || !isSchemaSupportedDatabaseType(),
                () -> new SQLFeatureNotSupportedException("Savepoint can only be used in transaction blocks"));
        return databaseConnectionManager.setSavepoint();
    }
    
    /**
     * 校验失败的分支使用 {@code SQLFeatureNotSupportedException} 说明失败原因.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public void releaseSavepoint(final Savepoint savepoint) throws SQLException {
        checkClose();
        ShardingSpherePreconditions.checkState(databaseConnectionManager.getConnectionTransaction().isHoldTransaction(autoCommit) || !isSchemaSupportedDatabaseType(),
                () -> new SQLFeatureNotSupportedException("RELEASE SAVEPOINT can only be used in transaction blocks"));
        if (databaseConnectionManager.getConnectionTransaction().isHoldTransaction(autoCommit)) {
            databaseConnectionManager.releaseSavepoint(savepoint);
        }
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void checkClose() throws SQLException {
        ShardingSpherePreconditions.checkState(!isClosed(), () -> new ConnectionClosedException().toSQLException());
    }
    
    /**
     * 处理 {@code isSchemaSupportedDatabaseType} 时使用 {@link DatabaseTypeRegistry}.
     *
     * @return 条件满足时返回 true
     */
    private boolean isSchemaSupportedDatabaseType() {
        DatabaseType databaseType = contextManager.getDatabase(currentDatabaseName).getProtocolType();
        return new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getSchemaOption().getDefaultSchema().isPresent();
    }
    
    /**
     * 取得事务隔离级别.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @SuppressWarnings("MagicConstant")
    @Override
    public int getTransactionIsolation() throws SQLException {
        return databaseConnectionManager.getTransactionIsolation().orElseGet(() -> transactionIsolation);
    }
    
    /**
     * 设置事务隔离级别.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public void setTransactionIsolation(final int level) throws SQLException {
        transactionIsolation = level;
        databaseConnectionManager.setTransactionIsolation(level);
    }
    
    /**
     * 返回当前保存的 {@code readOnly}.
     */
    @Override
    public boolean isReadOnly() {
        return readOnly;
    }
    
    @Override
    public void setReadOnly(final boolean readOnly) throws SQLException {
        this.readOnly = readOnly;
        databaseConnectionManager.setReadOnly(readOnly);
    }
    
    /*
     * This is just to avoid the Warning in <a href="https://github.com/brettwooldridge/HikariCP/issues/2196">brettwooldridge/HikariCP#2196</a>. ShardingSphere does not propagate this property to the
     * real JDBC Driver. `0` is actually the default value of {@link java.net.Socket#getSoTimeout()}.
     */
    /**
     * 此实现返回固定数值 {@code 0}.
     *
     * @see org.apache.shardingsphere.driver.jdbc.unsupported.AbstractUnsupportedOperationConnection#getNetworkTimeout
     */
    @Override
    public int getNetworkTimeout() {
        return 0;
    }
    
    /*
     * This is just to avoid the Warning in <a href="https://github.com/brettwooldridge/HikariCP/issues/2196">brettwooldridge/HikariCP#2196</a>. ShardingSphere does not propagate this property to the
     * real JDBC Driver.
     */
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
     *
     * @param executor 执行器
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see org.apache.shardingsphere.driver.jdbc.unsupported.AbstractUnsupportedOperationConnection#setNetworkTimeout
     */
    @Override
    public void setNetworkTimeout(final Executor executor, final int milliseconds) throws SQLException {
        ShardingSpherePreconditions.checkState(0 <= milliseconds, () -> new SQLException("Network timeout must be a value greater than or equal to 0."));
    }
    
    /**
     * 取 {@code databaseConnectionManager.isValid} 的返回值作为本次调用结果.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public boolean isValid(final int timeout) throws SQLException {
        return databaseConnectionManager.isValid(timeout);
    }
    
    /**
     * 返回会话当前选用的数据库名.
     */
    @Override
    public String getSchema() {
        return currentDatabaseName;
    }
    
    /**
     * 返回当前保存的 {@code closed}.
     */
    @Override
    public boolean isClosed() {
        return closed;
    }
    
    /**
     * 关闭本对象所管理的底层资源.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public void close() throws SQLException {
        rollbackTransaction();
        closed = true;
        processEngine.disconnect(processId);
        try {
            forceExecuteTemplate.execute(statementManagers, StatementManager::close);
        } finally {
            statementManagers.clear();
            databaseConnectionManager.close();
        }
    }
    
    private void rollbackTransaction() {
        try {
            if (databaseConnectionManager.getConnectionTransaction().isInDistributedTransaction(databaseConnectionManager.getConnectionContext().getTransactionContext())) {
                databaseConnectionManager.getConnectionTransaction().rollback();
            }
            // CHECKSTYLE:OFF
        } catch (final Exception ex) {
            // CHECKSTYLE:ON
            log.warn("Rollback transaction failed on connection close", ex);
        }
    }
    
    /**
     * 将调用交给 {@code statementManagers.add}。
     * Register statement manager.
     *
     * @param statementManager statement manager to be registered
     */
    public void registerStatementManager(final StatementManager statementManager) {
        statementManagers.add(statementManager);
    }
    
    /**
     * 将调用交给 {@code statementManagers.remove}。
     * Unregister statement manager.
     *
     * @param statementManager statement manager to be unregistered
     */
    public void unregisterStatementManager(final StatementManager statementManager) {
        statementManagers.remove(statementManager);
    }
    
    /**
     * 最终按 {@code !statementManagers.isEmpty()} 判断。
     * Judge whether any statement manager is still registered.
     *
     * @return whether any statement manager is still registered
     */
    public boolean hasRegisteredStatementManagers() {
        return !statementManagers.isEmpty();
    }
}
