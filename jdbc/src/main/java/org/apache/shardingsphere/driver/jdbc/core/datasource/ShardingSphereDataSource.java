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

package org.apache.shardingsphere.driver.jdbc.core.datasource;

import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.driver.jdbc.adapter.AbstractDataSourceAdapter;
import org.apache.shardingsphere.driver.state.DriverStateContext;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.config.database.impl.DataSourceProvidedDatabaseConfiguration;
import org.apache.shardingsphere.infra.config.mode.ModeConfiguration;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.scope.GlobalRuleConfiguration;
import org.apache.shardingsphere.infra.instance.metadata.InstanceMetaData;
import org.apache.shardingsphere.infra.instance.metadata.InstanceMetaDataBuilder;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.infra.util.eventbus.EventBusContext;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.mode.manager.builder.ContextManagerBuilder;
import org.apache.shardingsphere.mode.manager.builder.ContextManagerBuilderParameter;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 对应用暴露的逻辑 DataSource。构造阶段初始化共享的 ContextManager，取连接时按实例状态创建逻辑 Connection。
 * ShardingSphere data source.
 */
@Slf4j
public final class ShardingSphereDataSource extends AbstractDataSourceAdapter implements AutoCloseable {
    
    /** 此数据源对外暴露的逻辑数据库名.  */
    private final String databaseName;
    
    /** 多个逻辑连接共享的元数据、规则和实例运行上下文.  */
    private final ContextManager contextManager;
    
    public ShardingSphereDataSource(final String databaseName, final ModeConfiguration modeConfig) throws SQLException {
        this(databaseName, modeConfig, new LinkedHashMap<>(), new LinkedList<>(), new Properties());
    }
    
    public ShardingSphereDataSource(final String databaseName, final ModeConfiguration modeConfig, final Map<String, DataSource> dataSourceMap,
                                    final Collection<RuleConfiguration> ruleConfigs, final Properties props) throws SQLException {
        this.databaseName = databaseName;
        contextManager = createContextManager(modeConfig, dataSourceMap, ruleConfigs, null == props ? new Properties() : props);
        printDriverInstanceId(contextManager);
    }
    
    /**
     * 将全局规则从数据库级规则中分开，以 JDBC 实例身份构造参数，再按 mode.type 选择 {@link ContextManagerBuilder}.
     *
     * @param modeConfig 运行模式配置
     * @param dataSourceMap 按名称索引的数据源
     * @param ruleConfigs 规则配置集合
     * @param props 配置属性
     * @return 实例运行上下文
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private ContextManager createContextManager(final ModeConfiguration modeConfig, final Map<String, DataSource> dataSourceMap,
                                                final Collection<RuleConfiguration> ruleConfigs, final Properties props) throws SQLException {
        InstanceMetaData instanceMetaData = TypedSPILoader.getService(InstanceMetaDataBuilder.class, "JDBC").build(-1, databaseName);
        Collection<RuleConfiguration> globalRuleConfigs = ruleConfigs.stream().filter(GlobalRuleConfiguration.class::isInstance).collect(Collectors.toList());
        // 副本里仅保留本库规则，全局规则随单独的参数传递。
        Collection<RuleConfiguration> databaseRuleConfigs = new LinkedList<>(ruleConfigs);
        databaseRuleConfigs.removeAll(globalRuleConfigs);
        ContextManagerBuilderParameter param = new ContextManagerBuilderParameter(modeConfig, Collections.singletonMap(databaseName,
                new DataSourceProvidedDatabaseConfiguration(dataSourceMap, databaseRuleConfigs)), Collections.emptyMap(), globalRuleConfigs, props, instanceMetaData);
        return TypedSPILoader.getService(ContextManagerBuilder.class, null == modeConfig ? null : modeConfig.getType()).build(param, new EventBusContext());
    }
    
    private void printDriverInstanceId(final ContextManager contextManager) {
        log.info("ShardingSphere-JDBC {} mode started successfully.", contextManager.getComputeNodeInstanceContext().getModeConfiguration().getType());
        InstanceMetaData instanceMetaData = contextManager.getComputeNodeInstanceContext().getInstance().getMetaData();
        log.info("Instance id: {}, IP: {}", instanceMetaData.getId(), instanceMetaData.getIp());
    }
    
    /**
     * 取得当前实例状态所允许的逻辑连接.物理存储单元留在上下文里，由后续执行路径按需选取.
     *
     * @return 数据库连接
     */
    @HighFrequencyInvocation(canBeCached = true)
    @Override
    public Connection getConnection() {
        return DriverStateContext.getConnection(databaseName, contextManager);
    }
    
    /**
     * 复用无参取连接路径，底层连接池的认证信息来自数据源配置.
     *
     * @param username 用户名
     * @param password 密码
     * @return 数据库连接
     */
    @HighFrequencyInvocation(canBeCached = true)
    @Override
    public Connection getConnection(final String username, final String password) {
        return getConnection();
    }
    
    @Override
    public int getLoginTimeout() throws SQLException {
        Map<String, StorageUnit> storageUnits = contextManager.getStorageUnits(databaseName);
        return storageUnits.isEmpty() ? 0 : storageUnits.values().iterator().next().getDataSource().getLoginTimeout();
    }
    
    /**
     * 逐个调用当前逻辑库所辖存储单元的底层 DataSource，将登录超时设置为相同的秒数.
     *
     * @param seconds 底层数据源建立连接时使用的登录超时秒数
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     * @see javax.sql.CommonDataSource#setLoginTimeout(int)
     */
    @Override
    public void setLoginTimeout(final int seconds) throws SQLException {
        for (StorageUnit each : contextManager.getStorageUnits(databaseName).values()) {
            each.getDataSource().setLoginTimeout(seconds);
        }
    }
    
    /**
     * 逐个关闭存储单元并收集 SQLException，关闭上下文后抛出首个异常，其余关闭异常附在 suppressed 列表中.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    @Override
    public void close() throws SQLException {
        SQLException exception = null;
        for (StorageUnit each : contextManager.getStorageUnits(databaseName).values()) {
            try {
                close(each.getDataSource());
            } catch (final SQLException ex) {
                if (null == exception) {
                    exception = ex;
                } else {
                    exception.addSuppressed(ex);
                }
            }
        }
        contextManager.close();
        if (null != exception) {
            throw exception;
        }
    }
    
    /**
     * 单独关闭实现 AutoCloseable 的物理数据源，遇到关闭异常将其包装为 SQLException，交给外层统一汇总.
     *
     * @param dataSource 数据源
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    private void close(final DataSource dataSource) throws SQLException {
        if (dataSource instanceof AutoCloseable) {
            try {
                ((AutoCloseable) dataSource).close();
                // CHECKSTYLE:OFF
            } catch (final Exception ex) {
                // CHECKSTYLE:ON
                throw new SQLException(ex);
            }
        }
    }
}
