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

package org.apache.shardingsphere.transaction.xa;

import com.cedarsoftware.util.CaseInsensitiveMap;
import lombok.SneakyThrows;
import org.apache.shardingsphere.database.connector.core.checker.DialectDatabasePrivilegeChecker;
import org.apache.shardingsphere.database.connector.core.checker.PrivilegeCheckType;
import org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPILoader;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.session.connection.transaction.TransactionOptionReplayCallback;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.transaction.api.TransactionType;
import org.apache.shardingsphere.transaction.core.ResourceDataSource;
import org.apache.shardingsphere.transaction.exception.TransactionTimeoutException;
import org.apache.shardingsphere.transaction.spi.ShardingSphereDistributedTransactionManager;
import org.apache.shardingsphere.transaction.xa.jta.datasource.XATransactionDataSource;
import org.apache.shardingsphere.transaction.xa.spi.XATransactionManagerProvider;

import javax.sql.DataSource;
import javax.transaction.HeuristicMixedException;
import javax.transaction.HeuristicRollbackException;
import javax.transaction.NotSupportedException;
import javax.transaction.RollbackException;
import javax.transaction.Status;
import javax.transaction.SystemException;
import javax.transaction.TransactionManager;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

/**
 * 通过 {@link ShardingSphereDistributedTransactionManager} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code TransactionType.XA.name()}。
 * ShardingSphere Transaction manager for XA.
 */
public final class XAShardingSphereTransactionManager implements ShardingSphereDistributedTransactionManager {
    
    private final Map<String, XATransactionDataSource> cachedDataSources = new CaseInsensitiveMap<>();
    
    private XATransactionManagerProvider xaTransactionManagerProvider;
    
    /**
     * 此方法实现 {@link ShardingSphereDistributedTransactionManager#init} 定义的契约.
     */
    @Override
    public void init(final Map<String, DatabaseType> databaseTypes, final Map<String, DataSource> dataSources, final String providerType) {
        for (Entry<String, DataSource> entry : dataSources.entrySet()) {
            DatabaseTypedSPILoader.findService(DialectDatabasePrivilegeChecker.class, databaseTypes.get(entry.getKey()))
                    .ifPresent(optional -> optional.check(entry.getValue(), PrivilegeCheckType.XA));
        }
        xaTransactionManagerProvider = TypedSPILoader.getService(XATransactionManagerProvider.class, providerType);
        xaTransactionManagerProvider.init();
        Map<String, ResourceDataSource> resourceDataSources = getResourceDataSources(dataSources);
        resourceDataSources.forEach((key, value) -> cachedDataSources.put(value.getOriginalName(), newXATransactionDataSource(databaseTypes.get(key), value)));
    }
    
    /**
     * 取得资源数据源集合.
     *
     * @param dataSourceMap 按名称索引的数据源
     * @return 资源数据源集合
     */
    private Map<String, ResourceDataSource> getResourceDataSources(final Map<String, DataSource> dataSourceMap) {
        Map<String, ResourceDataSource> result = new LinkedHashMap<>(dataSourceMap.size(), 1F);
        for (Entry<String, DataSource> entry : dataSourceMap.entrySet()) {
            result.put(entry.getKey(), new ResourceDataSource(entry.getKey(), entry.getValue()));
        }
        return result;
    }
    
    /**
     * 处理 {@code newXATransactionDataSource} 时使用 {@link XATransactionDataSource}.
     *
     * @param databaseType 数据库方言类型
     * @param resourceDataSource 资源数据源
     * @return {@code XATransactionDataSource} 类型的结果
     */
    private XATransactionDataSource newXATransactionDataSource(final DatabaseType databaseType, final ResourceDataSource resourceDataSource) {
        String resourceName = resourceDataSource.getUniqueResourceName();
        DataSource dataSource = resourceDataSource.getDataSource();
        return new XATransactionDataSource(databaseType, resourceName, dataSource, xaTransactionManagerProvider);
    }
    
    /**
     * 取得事务类型.
     *
     * @see ShardingSphereDistributedTransactionManager#getTransactionType
     */
    @Override
    public TransactionType getTransactionType() {
        return TransactionType.XA;
    }
    
    /**
     * 此方法实现 {@link ShardingSphereDistributedTransactionManager#isInTransaction} 定义的契约.
     */
    @SneakyThrows(SystemException.class)
    @Override
    public boolean isInTransaction() {
        return null != xaTransactionManagerProvider && Status.STATUS_NO_TRANSACTION != xaTransactionManagerProvider.getTransactionManager().getStatus();
    }
    
    /**
     * 取得连接.
     *
     * @see ShardingSphereDistributedTransactionManager#getConnection
     */
    @Override
    public Connection getConnection(final String databaseName, final String dataSourceName, final TransactionOptionReplayCallback transactionOptionReplayCallback) throws SQLException {
        try {
            return cachedDataSources.get(databaseName + "." + dataSourceName).getConnection(transactionOptionReplayCallback);
        } catch (final SystemException | RollbackException ex) {
            throw new SQLException(ex);
        }
    }
    
    /**
     * 实现中调用 {@code begin}.
     */
    @SneakyThrows({SystemException.class, NotSupportedException.class})
    @Override
    public void begin() {
        xaTransactionManagerProvider.getTransactionManager().begin();
    }
    
    @Override
    @SneakyThrows({SystemException.class, NotSupportedException.class})
    public void begin(final int timeout) {
        ShardingSpherePreconditions.checkState(timeout >= 0, TransactionTimeoutException::new);
        TransactionManager transactionManager = xaTransactionManagerProvider.getTransactionManager();
        transactionManager.setTransactionTimeout(timeout);
        transactionManager.begin();
    }
    
    /**
     * 在此实现中调用 {@code rollback}.
     *
     * @see ShardingSphereDistributedTransactionManager#commit
     */
    @SneakyThrows({SystemException.class, RollbackException.class, HeuristicMixedException.class, HeuristicRollbackException.class})
    @Override
    public void commit(final boolean rollbackOnly) {
        if (rollbackOnly) {
            xaTransactionManagerProvider.getTransactionManager().rollback();
        } else {
            xaTransactionManagerProvider.getTransactionManager().commit();
        }
    }
    
    /**
     * 在此实现中调用 {@code rollback}.
     *
     * @see ShardingSphereDistributedTransactionManager#rollback
     */
    @SneakyThrows(SystemException.class)
    @Override
    public void rollback() {
        xaTransactionManagerProvider.getTransactionManager().rollback();
    }
    
    /**
     * 取 {@code TypedSPILoader.containsService} 的返回值作为本次调用结果.
     *
     * @see ShardingSphereDistributedTransactionManager#containsProviderType
     */
    @Override
    public boolean containsProviderType(final String providerType) {
        return TypedSPILoader.containsService(XATransactionManagerProvider.class, providerType);
    }
    
    /**
     * 对 {@code cachedDataSources} 执行清空已有条目操作.
     *
     * @see ShardingSphereDistributedTransactionManager#close
     */
    @Override
    public void close() {
        for (XATransactionDataSource each : cachedDataSources.values()) {
            each.close();
        }
        cachedDataSources.clear();
        if (null != xaTransactionManagerProvider) {
            xaTransactionManagerProvider.close();
        }
    }
    
    /**
     * 取 {@code TransactionType.XA.name} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return TransactionType.XA.name();
    }
}
