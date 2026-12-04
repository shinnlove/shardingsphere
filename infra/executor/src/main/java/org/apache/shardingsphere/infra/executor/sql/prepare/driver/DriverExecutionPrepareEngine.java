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

package org.apache.shardingsphere.infra.executor.sql.prepare.driver;

import lombok.Getter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.exception.core.exception.syntax.database.UnknownDatabaseException;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.executor.kernel.model.ExecutionGroup;
import org.apache.shardingsphere.infra.executor.sql.context.ExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.ConnectionMode;
import org.apache.shardingsphere.infra.executor.sql.execute.engine.driver.DriverExecutionUnit;
import org.apache.shardingsphere.infra.executor.sql.prepare.AbstractExecutionPrepareEngine;
import org.apache.shardingsphere.infra.executor.sql.prepare.driver.jdbc.JDBCDriverType;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 将逻辑执行分组落实为底层驱动资源，向连接管理器申请连接，再把 SQL 单元与可实际执行的 Statement 关联起来。
 * Driver execution prepare engine.
 * 
 * @param <T> type of driver execution unit
 * @param <C> type of resource connection
 */
@HighFrequencyInvocation
public final class DriverExecutionPrepareEngine<T extends DriverExecutionUnit<?>, C> extends AbstractExecutionPrepareEngine<T> {
    
    @SuppressWarnings("rawtypes")
    private static final Map<JDBCDriverType, SQLExecutionUnitBuilder> TYPE_TO_BUILDER_MAP = new ConcurrentHashMap<>(8, 1F);
    
    /** 类型.  */
    @Getter
    private final JDBCDriverType type;
    
    /** 后端连接管理器.  */
    private final DatabaseConnectionManager<C> databaseConnectionManager;
    
    private final ExecutorStatementManager<C, ?, ?> statementManager;
    
    private final StorageResourceOption option;
    
    @SuppressWarnings("rawtypes")
    private final SQLExecutionUnitBuilder sqlExecutionUnitBuilder;
    
    /** 元数据.  */
    private final ShardingSphereMetaData metaData;
    
    /**
     * 由 {@code getCachedSQLExecutionUnitBuilder(type)} 初始化 {@code sqlExecutionUnitBuilder}.
     *
     * @param type 类型
     * @param maxConnectionsSizePerQuery max connections size per query
     * @param databaseConnectionManager 后端连接管理器
     * @param statementManager statement manager
     * @param option 选项
     * @param rules 本次处理的规则集合
     * @param metaData 元数据
     */
    public DriverExecutionPrepareEngine(final JDBCDriverType type, final int maxConnectionsSizePerQuery, final DatabaseConnectionManager<C> databaseConnectionManager,
                                        final ExecutorStatementManager<C, ?, ?> statementManager, final StorageResourceOption option, final Collection<ShardingSphereRule> rules,
                                        final ShardingSphereMetaData metaData) {
        super(maxConnectionsSizePerQuery, rules);
        this.type = type;
        this.databaseConnectionManager = databaseConnectionManager;
        this.statementManager = statementManager;
        this.option = option;
        sqlExecutionUnitBuilder = getCachedSQLExecutionUnitBuilder(type);
        this.metaData = metaData;
    }
    
    /*
     * Refer to <a href="https://bugs.openjdk.java.net/browse/JDK-8161372">JDK-8161372</a>.
     */
    /**
     * 先按 JDBC 驱动类型读取缓存，缺项时通过类型化 SPI 加载对应的执行单元构建器并缓存.
     *
     * @param type JDBC 驱动类型
     * @return 当前驱动类型使用的构建器
     */
    @SuppressWarnings("rawtypes")
    private SQLExecutionUnitBuilder getCachedSQLExecutionUnitBuilder(final JDBCDriverType type) {
        SQLExecutionUnitBuilder result;
        if (null == (result = TYPE_TO_BUILDER_MAP.get(type))) {
            result = TYPE_TO_BUILDER_MAP.computeIfAbsent(type, key -> TypedSPILoader.getService(SQLExecutionUnitBuilder.class, key));
        }
        return result;
    }
    
    /**
     * 按本数据源的组数取得一批连接，各组依次取其中一条。一个组内的 SQL 单元共享该组连接，由 createExecutionGroup 准备对应语句.
     *
     * @param databaseName 逻辑数据库名
     * @param dataSourceName 实际数据源名
     * @param connectionOffset 该数据源获取连接时使用的起始偏移
     * @param executionUnitGroups 同一数据源内已切分的 SQL 单元组
     * @param connectionMode 本次准备阶段选定的连接模式
     * @return 当前物理数据源的 JDBC 执行组
     * @throws SQLException 准备数据库执行组时底层操作失败
     * @see org.apache.shardingsphere.infra.executor.sql.prepare.AbstractExecutionPrepareEngine#group
     */
    @Override
    protected List<ExecutionGroup<T>> group(final String databaseName, final String dataSourceName, final int connectionOffset, final List<List<ExecutionUnit>> executionUnitGroups,
                                            final ConnectionMode connectionMode) throws SQLException {
        List<ExecutionGroup<T>> result = new ArrayList<>(executionUnitGroups.size());
        List<C> connections = databaseConnectionManager.getConnections(databaseName, dataSourceName, connectionOffset, executionUnitGroups.size(), connectionMode);
        int count = 0;
        for (List<ExecutionUnit> each : executionUnitGroups) {
            result.add(createExecutionGroup(databaseName, dataSourceName, each, connections.get(count++), connectionOffset, connectionMode));
        }
        return result;
    }
    
    /**
     * 为当前执行单元准备物理语句，并将它们封装进 ExecutionGroup。逻辑数据库不存在时终止准备.
     *
     * @param databaseName 逻辑数据库名称
     * @param dataSourceName 数据源名称
     * @param executionUnits 待执行的物理 SQL 单元
     * @param connection 数据库连接
     * @param connectionOffset 连接偏移量
     * @param connectionMode 连接模式
     * @return {@code ExecutionGroup<T>} 类型的结果
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @SuppressWarnings("unchecked")
    private ExecutionGroup<T> createExecutionGroup(final String databaseName, final String dataSourceName, final List<ExecutionUnit> executionUnits, final C connection, final int connectionOffset,
                                                   final ConnectionMode connectionMode) throws SQLException {
        List<T> inputs = new ArrayList<>(executionUnits.size());
        ShardingSphereDatabase database = metaData.getDatabase(databaseName);
        ShardingSpherePreconditions.checkNotNull(database, () -> new UnknownDatabaseException(databaseName));
        Map<String, StorageUnit> storageUnits = database.getResourceMetaData().getStorageUnits();
        StorageUnit storageUnit = storageUnits.get(dataSourceName);
        DatabaseType databaseType = null == storageUnit ? storageUnits.values().iterator().next().getStorageType() : storageUnit.getStorageType();
        for (ExecutionUnit each : executionUnits) {
            inputs.add((T) sqlExecutionUnitBuilder.build(each, statementManager, connection, connectionOffset, connectionMode, option, databaseType));
        }
        return new ExecutionGroup<>(inputs);
    }
}
