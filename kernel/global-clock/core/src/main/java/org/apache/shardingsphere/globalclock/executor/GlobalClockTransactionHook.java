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

package org.apache.shardingsphere.globalclock.executor;

import com.google.common.base.Preconditions;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.globalclock.provider.GlobalClockProvider;
import org.apache.shardingsphere.globalclock.rule.GlobalClockRule;
import org.apache.shardingsphere.globalclock.rule.constant.GlobalClockOrder;
import org.apache.shardingsphere.infra.session.connection.transaction.TransactionConnectionContext;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TransactionIsolationLevel;
import org.apache.shardingsphere.transaction.spi.TransactionHook;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

/**
 * 通过 {@link TransactionHook} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code GlobalClockRule.class}。
 * Global clock transaction hook.
 */
public final class GlobalClockTransactionHook implements TransactionHook<GlobalClockRule> {
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void beforeBegin(final GlobalClockRule rule, final DatabaseType databaseType, final TransactionConnectionContext transactionContext) {
    }
    
    /**
     * 在此实现中调用 {@code ifPresent}.
     *
     * @see TransactionHook#afterBegin
     */
    @Override
    public void afterBegin(final GlobalClockRule rule, final DatabaseType databaseType, final TransactionConnectionContext transactionContext) {
        rule.getGlobalClockProvider().ifPresent(optional -> transactionContext.setBeginMillis(optional.getCurrentTimestamp()));
    }
    
    /**
     * 满足 {@code !rule.getConfiguration().isEnabled()}时提前结束本次处理.
     *
     * @see TransactionHook#afterCreateConnections
     */
    @Override
    public void afterCreateConnections(final GlobalClockRule rule, final DatabaseType databaseType, final Collection<Connection> connections,
                                       final TransactionConnectionContext transactionContext) throws SQLException {
        if (!rule.getConfiguration().isEnabled()) {
            return;
        }
        Optional<GlobalClockTransactionExecutor> globalClockTransactionExecutor = DatabaseTypedSPILoader.findService(GlobalClockTransactionExecutor.class, databaseType);
        if (globalClockTransactionExecutor.isPresent()) {
            globalClockTransactionExecutor.get().sendSnapshotTimestamp(connections, transactionContext.getBeginMillis());
        }
    }
    
    /**
     * 满足 {@code !globalClockTransactionExecutor.isPresent()}时提前结束本次处理.
     *
     * @see TransactionHook#beforeExecuteSQL
     */
    @Override
    public void beforeExecuteSQL(final GlobalClockRule rule, final DatabaseType databaseType, final Collection<Connection> connections, final TransactionConnectionContext connectionContext,
                                 final TransactionIsolationLevel isolationLevel) throws SQLException {
        if (!rule.getConfiguration().isEnabled() || null != isolationLevel && TransactionIsolationLevel.READ_COMMITTED != isolationLevel) {
            return;
        }
        Optional<GlobalClockTransactionExecutor> globalClockTransactionExecutor = DatabaseTypedSPILoader.findService(GlobalClockTransactionExecutor.class, databaseType);
        if (!globalClockTransactionExecutor.isPresent()) {
            return;
        }
        Optional<GlobalClockProvider> globalClockProvider = rule.getGlobalClockProvider();
        Preconditions.checkState(globalClockProvider.isPresent());
        globalClockTransactionExecutor.get().sendSnapshotTimestamp(connections, globalClockProvider.get().getCurrentTimestamp());
    }
    
    /**
     * 满足 {@code !rule.getConfiguration().isEnabled()}时提前结束本次处理.
     *
     * @see TransactionHook#beforeCommit
     */
    @Override
    public void beforeCommit(final GlobalClockRule rule, final DatabaseType databaseType, final Collection<Connection> connections,
                             final TransactionConnectionContext transactionContext) throws SQLException {
        if (!rule.getConfiguration().isEnabled()) {
            return;
        }
        Optional<GlobalClockTransactionExecutor> globalClockTransactionExecutor = DatabaseTypedSPILoader.findService(GlobalClockTransactionExecutor.class, databaseType);
        Preconditions.checkArgument(globalClockTransactionExecutor.isPresent());
        Optional<GlobalClockProvider> globalClockProvider = rule.getGlobalClockProvider();
        Preconditions.checkState(globalClockProvider.isPresent());
        globalClockTransactionExecutor.get().sendCommitTimestamp(connections, globalClockProvider.get().getCurrentTimestamp());
    }
    
    /**
     * 满足 {@code !rule.getConfiguration().isEnabled()}时提前结束本次处理.
     *
     * @see TransactionHook#afterCommit
     */
    @Override
    public void afterCommit(final GlobalClockRule rule, final DatabaseType databaseType, final Collection<Connection> connections, final TransactionConnectionContext transactionContext) {
        if (!rule.getConfiguration().isEnabled()) {
            return;
        }
        Optional<GlobalClockProvider> globalClockProvider = rule.getGlobalClockProvider();
        Preconditions.checkState(globalClockProvider.isPresent());
        globalClockProvider.get().getNextTimestamp();
    }
    
    /**
     * 此方法实现 {@link TransactionHook#isNeedLockWhenCommit} 定义的契约.
     */
    @Override
    public boolean isNeedLockWhenCommit(final GlobalClockRule rule) {
        return rule.getConfiguration().isEnabled();
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void beforeRollback(final GlobalClockRule rule, final DatabaseType databaseType, final Collection<Connection> connections, final TransactionConnectionContext transactionContext) {
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     */
    @Override
    public void afterRollback(final GlobalClockRule rule, final DatabaseType databaseType, final Collection<Connection> connections, final TransactionConnectionContext transactionContext) {
    }
    
    /**
     * 排序值为 {@code GlobalClockOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return GlobalClockOrder.ORDER;
    }
    
    /**
     * 匹配的目标类型为 {@code GlobalClockRule.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<GlobalClockRule> getTypeClass() {
        return GlobalClockRule.class;
    }
}
