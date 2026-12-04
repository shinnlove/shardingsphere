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

package org.apache.shardingsphere.transaction;

import lombok.Getter;
import org.apache.shardingsphere.infra.session.connection.transaction.TransactionConnectionContext;
import org.apache.shardingsphere.infra.session.connection.transaction.TransactionOptionReplayCallback;
import org.apache.shardingsphere.transaction.api.TransactionType;
import org.apache.shardingsphere.transaction.rule.TransactionRule;
import org.apache.shardingsphere.transaction.spi.ShardingSphereDistributedTransactionManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/**
 * 事务管理中的{@code ConnectionTransaction}，保存{@code transactionType}、{@code distributedTransactionManager}、{@code transactionContext}。
 * Connection transaction.
 */
public final class ConnectionTransaction {
    
    @Getter
    private final TransactionType transactionType;
    
    @Getter
    private final ShardingSphereDistributedTransactionManager distributedTransactionManager;
    
    private final TransactionConnectionContext transactionContext;
    
    public ConnectionTransaction(final TransactionRule rule, final TransactionConnectionContext transactionContext) {
        transactionType = transactionContext.getTransactionType().isPresent() ? TransactionType.valueOf(transactionContext.getTransactionType().get()) : rule.getDefaultType();
        this.transactionContext = transactionContext;
        if (transactionContext.getTransactionManager().isPresent()) {
            distributedTransactionManager = (ShardingSphereDistributedTransactionManager) transactionContext.getTransactionManager().get();
        } else {
            distributedTransactionManager = TransactionType.LOCAL == transactionType ? null : rule.getResource().getTransactionManager(rule.getDefaultType());
        }
    }
    
    /**
     * 最终按 {@code transactionContext.isTransactionStarted() && isInDistributedTransaction()} 判断。
     * Whether in distributed transaction.
     *
     * @param transactionContext 事务上下文 (transaction connection context)
     * @return in distributed transaction or not
     */
    public boolean isInDistributedTransaction(final TransactionConnectionContext transactionContext) {
        return transactionContext.isTransactionStarted() && isInDistributedTransaction();
    }
    
    /**
     * 可从本类的 {@link #isHoldTransaction} 跟入此方法.
     * Whether in distributed transaction.
     *
     * @return in distributed transaction or not
     */
    public boolean isInDistributedTransaction() {
        return null != distributedTransactionManager && distributedTransactionManager.isInTransaction();
    }
    
    /**
     * 最终按 {@code TransactionType.LOCAL == transactionType} 判断。
     * Judge is local transaction or not.
     *
     * @return is local transaction or not
     */
    public boolean isLocalTransaction() {
        return TransactionType.LOCAL == transactionType;
    }
    
    /**
     * Whether hold transaction.
     *
     * @param autoCommit is auto commit
     * @return hold transaction or not
     */
    public boolean isHoldTransaction(final boolean autoCommit) {
        return TransactionType.LOCAL == transactionType && !autoCommit || TransactionType.XA == transactionType && isInDistributedTransaction();
    }
    
    /**
     * 取得连接。
     * Get connection in transaction.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param dataSourceName 数据源名称 (data source name)
     * @param transactionConnectionContext 事务连接级上下文 (transaction connection context)
     * @param transactionOptionReplayCallback 事务选项重放语句设置及参数的回调 (transaction option replay callback)
     * @return connection in transaction
     * @throws SQLException SQL exception
     */
    public Optional<Connection> getConnection(final String databaseName, final String dataSourceName, final TransactionConnectionContext transactionConnectionContext,
                                              final TransactionOptionReplayCallback transactionOptionReplayCallback) throws SQLException {
        return isInDistributedTransaction(transactionConnectionContext)
                ? Optional.of(distributedTransactionManager.getConnection(databaseName, dataSourceName, transactionOptionReplayCallback))
                : Optional.empty();
    }
    
    /**
     * 将调用交给 {@code distributedTransactionManager.begin}。
     * Begin transaction.
     */
    public void begin() {
        distributedTransactionManager.begin();
    }
    
    /**
     * 将调用交给 {@code distributedTransactionManager.commit}。
     * Commit transaction.
     */
    public void commit() {
        distributedTransactionManager.commit(transactionContext.isExceptionOccur());
    }
    
    /**
     * 将调用交给 {@code distributedTransactionManager.rollback}。
     * Rollback transaction.
     */
    public void rollback() {
        distributedTransactionManager.rollback();
    }
    
    /**
     * Get distributed transaction operation type.
     *
     * @param autoCommit is auto commit
     * @return got distributed transaction operation type
     */
    public Optional<DistributedTransactionOperationType> getDistributedTransactionOperationType(final boolean autoCommit) {
        if (!autoCommit && !distributedTransactionManager.isInTransaction()) {
            return Optional.of(DistributedTransactionOperationType.BEGIN);
        }
        if (autoCommit && distributedTransactionManager.isInTransaction()) {
            return Optional.of(DistributedTransactionOperationType.COMMIT);
        }
        return Optional.empty();
    }
    
    /**
     * 枚举 事务管理中的{@code DistributedTransactionOperationType} 取值.
     */
    public enum DistributedTransactionOperationType {
        
        BEGIN, COMMIT
    }
}
