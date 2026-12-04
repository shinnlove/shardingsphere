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

package org.apache.shardingsphere.mode.metadata.factory;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.config.database.DatabaseConfiguration;
import org.apache.shardingsphere.infra.config.database.impl.DataSourceProvidedDatabaseConfiguration;
import org.apache.shardingsphere.infra.config.props.ConfigurationProperties;
import org.apache.shardingsphere.infra.config.props.temporary.TemporaryConfigurationPropertyKey;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.database.DatabaseTypeEngine;
import org.apache.shardingsphere.infra.datasource.pool.props.domain.DataSourcePoolProperties;
import org.apache.shardingsphere.infra.instance.ComputeNodeInstanceContext;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabaseFactory;
import org.apache.shardingsphere.infra.metadata.database.resource.ResourceMetaData;
import org.apache.shardingsphere.infra.metadata.database.resource.node.StorageNode;
import org.apache.shardingsphere.infra.metadata.database.resource.unit.StorageUnit;
import org.apache.shardingsphere.infra.metadata.database.rule.RuleMetaData;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.infra.metadata.statistics.builder.ShardingSphereStatisticsFactory;
import org.apache.shardingsphere.infra.rule.builder.global.GlobalRulesBuilder;
import org.apache.shardingsphere.mode.manager.builder.ContextManagerBuilderParameter;
import org.apache.shardingsphere.mode.metadata.MetaDataContexts;
import org.apache.shardingsphere.mode.metadata.factory.init.MetaDataContextsInitFactory;
import org.apache.shardingsphere.mode.metadata.factory.init.type.LocalConfigurationMetaDataContextsInitFactory;
import org.apache.shardingsphere.mode.metadata.factory.init.type.RegisterCenterMetaDataContextsInitFactory;
import org.apache.shardingsphere.mode.metadata.manager.resource.SwitchingResource;
import org.apache.shardingsphere.mode.metadata.persist.MetaDataPersistFacade;
import org.apache.shardingsphere.mode.metadata.persist.metadata.service.DatabaseMetaDataPersistService;
import org.apache.shardingsphere.mode.spi.repository.PersistRepository;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

/**
 * 决定启动时从哪里恢复元数据。仓库中已有注册数据库时采用注册中心初始化路径，否则根据本地配置构建初始上下文。
 * Meta data contexts factory.
 */
@RequiredArgsConstructor
public final class MetaDataContextsFactory {
    
    private final MetaDataPersistFacade persistFacade;
    
    private final ComputeNodeInstanceContext instanceContext;
    
    /**
     * 检查持久化仓库是否已有注册数据库，选择相应的初始化工厂并创建上下文。
     * Create meta data contexts.
     *
     * @param param 上下文构建参数 (context manager builder parameter)
     * @return meta data contexts result
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求 (SQL exception)
     */
    public MetaDataContexts create(final ContextManagerBuilderParameter param) throws SQLException {
        MetaDataContextsInitFactory initFactory = containsRegisteredDatabases(persistFacade.getRepository())
                ? new RegisterCenterMetaDataContextsInitFactory(persistFacade.getRepository(), instanceContext)
                : new LocalConfigurationMetaDataContextsInitFactory(persistFacade.getRepository(), instanceContext);
        return initFactory.create(param);
    }
    
    /**
     * 探测持久化仓库中的数据库注册信息，用于决定初次初始化还是恢复已有元数据.
     *
     * @param repository 持久化仓库
     * @return 布尔值
     */
    private boolean containsRegisteredDatabases(final PersistRepository repository) {
        return !new DatabaseMetaDataPersistService(repository).loadAllDatabaseNames().isEmpty();
    }
    
    /**
     * 处理 {@code createBySwitchResource} 时使用 {@link RuleMetaData}、{@link ShardingSphereMetaData}。
     * Create meta data contexts by switch resource.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param switchingResource switching resource
     * @param originalMetaDataContexts 原始元数据上下文集合 (original meta data contexts)
     * @return meta data contexts
     */
    public MetaDataContexts createBySwitchResource(final String databaseName, final SwitchingResource switchingResource,
                                                   final MetaDataContexts originalMetaDataContexts) {
        ShardingSphereDatabase changedDatabase = createChangedDatabase(databaseName, switchingResource, null, originalMetaDataContexts);
        ConfigurationProperties props = originalMetaDataContexts.getMetaData().getProps();
        ShardingSphereMetaData clonedMetaData = cloneMetaData(originalMetaDataContexts.getMetaData(), changedDatabase);
        RuleMetaData changedGlobalMetaData = new RuleMetaData(
                GlobalRulesBuilder.buildRules(originalMetaDataContexts.getMetaData().getGlobalRuleMetaData().getConfigurations(), clonedMetaData.getAllDatabases(), props));
        ShardingSphereMetaData metaData = new ShardingSphereMetaData(
                clonedMetaData.getAllDatabases(), originalMetaDataContexts.getMetaData().getGlobalResourceMetaData(),
                changedGlobalMetaData, props, originalMetaDataContexts.getMetaData().getProtocolType());
        return new MetaDataContexts(metaData, ShardingSphereStatisticsFactory.create(metaData, persistFacade.getStatisticsService().load(metaData)));
    }
    
    /**
     * 处理 {@code createByAlterRule} 时使用 {@link RuleMetaData}、{@link ShardingSphereMetaData}。
     * Create meta data contexts by alter rule.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param ruleConfigs 规则配置集合 (rule configs)
     * @param originalMetaDataContexts 原始元数据上下文集合 (original meta data contexts)
     * @return meta data contexts
     */
    public MetaDataContexts createByAlterRule(final String databaseName, final Collection<RuleConfiguration> ruleConfigs,
                                              final MetaDataContexts originalMetaDataContexts) {
        ShardingSphereDatabase changedDatabase = createChangedDatabase(databaseName, null, ruleConfigs, originalMetaDataContexts);
        ShardingSphereMetaData clonedMetaData = cloneMetaData(originalMetaDataContexts.getMetaData(), changedDatabase);
        ConfigurationProperties props = originalMetaDataContexts.getMetaData().getProps();
        RuleMetaData changedGlobalMetaData = new RuleMetaData(
                GlobalRulesBuilder.buildRules(originalMetaDataContexts.getMetaData().getGlobalRuleMetaData().getConfigurations(), clonedMetaData.getAllDatabases(), props));
        ShardingSphereMetaData metaData = new ShardingSphereMetaData(
                clonedMetaData.getAllDatabases(), originalMetaDataContexts.getMetaData().getGlobalResourceMetaData(),
                changedGlobalMetaData, props, originalMetaDataContexts.getMetaData().getProtocolType());
        return new MetaDataContexts(metaData, ShardingSphereStatisticsFactory.create(metaData, persistFacade.getStatisticsService().load(metaData)));
    }
    
    /**
     * 处理 {@code cloneMetaData} 时使用 {@link ShardingSphereMetaData}.
     *
     * @param originalMetaData 原始元数据
     * @param changedDatabase 逻辑数据库
     * @return 实例元数据
     */
    private ShardingSphereMetaData cloneMetaData(final ShardingSphereMetaData originalMetaData, final ShardingSphereDatabase changedDatabase) {
        ShardingSphereMetaData result = new ShardingSphereMetaData(
                originalMetaData.getAllDatabases(), originalMetaData.getGlobalResourceMetaData(),
                originalMetaData.getGlobalRuleMetaData(), originalMetaData.getProps(), originalMetaData.getProtocolType());
        result.putDatabase(changedDatabase);
        return result;
    }
    
    /**
     * 由 {@link #createBySwitchResource} 和 {@link #createByAlterRule} 复用该处理步骤.
     *
     * @param databaseName 逻辑数据库名称
     * @param switchingResource switching resource
     * @param ruleConfigs 规则配置集合
     * @param originalMetaDataContext 原始元数据上下文
     * @return 逻辑数据库
     */
    private ShardingSphereDatabase createChangedDatabase(final String databaseName, final SwitchingResource switchingResource, final Collection<RuleConfiguration> ruleConfigs,
                                                         final MetaDataContexts originalMetaDataContext) {
        ShardingSphereDatabase database = originalMetaDataContext.getMetaData().getDatabase(databaseName);
        ResourceMetaData effectiveResourceMetaData = getEffectiveResourceMetaData(database, switchingResource);
        Collection<RuleConfiguration> toBeCreatedRuleConfigs = null == ruleConfigs ? database.getRuleMetaData().getConfigurations() : ruleConfigs;
        DatabaseConfiguration toBeCreatedDatabaseConfig = getDatabaseConfiguration(effectiveResourceMetaData, switchingResource, toBeCreatedRuleConfigs, originalMetaDataContext);
        return createChangedDatabaseByLoad(database.getName(), toBeCreatedDatabaseConfig, originalMetaDataContext);
    }
    
    /**
     * 上层入口见 {@link #createChangedDatabase}.
     *
     * @param databaseName 逻辑数据库名称
     * @param databaseConfig 数据库配置
     * @param originalMetaDataContext 原始元数据上下文
     * @return 逻辑数据库
     */
    private ShardingSphereDatabase createChangedDatabaseByLoad(final String databaseName, final DatabaseConfiguration databaseConfig, final MetaDataContexts originalMetaDataContext) {
        ConfigurationProperties props = originalMetaDataContext.getMetaData().getProps();
        DatabaseType protocolType = DatabaseTypeEngine.getProtocolType(databaseConfig, props);
        Collection<ShardingSphereSchema> schemas = persistFacade.getDatabaseMetaDataFacade().getSchema().load(databaseName, protocolType);
        return ShardingSphereDatabaseFactory.create(databaseName, protocolType, databaseConfig, props, instanceContext, schemas);
    }
    
    /**
     * Create changed database by reloading schema from data sources.
     *
     * @param databaseName database name
     * @param switchingResource switching resource
     * @param ruleConfigs rule configurations
     * @param originalMetaDataContext original meta data contexts
     * @return changed database
     * @throws SQLException SQL exception
     */
    public ShardingSphereDatabase createChangedDatabaseByRebuild(final String databaseName, final SwitchingResource switchingResource, final Collection<RuleConfiguration> ruleConfigs,
                                                                 final MetaDataContexts originalMetaDataContext) throws SQLException {
        ShardingSphereDatabase database = originalMetaDataContext.getMetaData().getDatabase(databaseName);
        ResourceMetaData effectiveResourceMetaData = getEffectiveResourceMetaData(database, switchingResource);
        Collection<RuleConfiguration> toBeCreatedRuleConfigs = null == ruleConfigs ? database.getRuleMetaData().getConfigurations() : ruleConfigs;
        DatabaseConfiguration toBeCreatedDatabaseConfig = getDatabaseConfiguration(effectiveResourceMetaData, switchingResource, toBeCreatedRuleConfigs, originalMetaDataContext);
        return createChangedDatabaseByRebuild(databaseName, toBeCreatedDatabaseConfig, originalMetaDataContext);
    }
    
    private ShardingSphereDatabase createChangedDatabaseByRebuild(final String databaseName, final DatabaseConfiguration databaseConfig,
                                                                  final MetaDataContexts originalMetaDataContext) throws SQLException {
        ConfigurationProperties props = originalMetaDataContext.getMetaData().getProps();
        DatabaseType protocolType = DatabaseTypeEngine.getProtocolType(databaseConfig, props);
        return ShardingSphereDatabaseFactory.createWithRevisionCandidateSchemas(databaseName, protocolType, databaseConfig, props, instanceContext,
                originalMetaDataContext.getMetaData().getDatabase(databaseName).getAllSchemas());
    }
    
    /**
     * 处理 {@code getEffectiveResourceMetaData} 时使用 {@link ResourceMetaData}.
     *
     * @param database 数据库
     * @param switchingResource switching resource
     * @return {@code ResourceMetaData} 类型的结果
     */
    private ResourceMetaData getEffectiveResourceMetaData(final ShardingSphereDatabase database, final SwitchingResource switchingResource) {
        Map<StorageNode, DataSource> storageNodes = getStorageNodes(database.getResourceMetaData().getDataSources(), switchingResource);
        Map<String, StorageUnit> storageUnits = getStorageUnits(database.getResourceMetaData().getStorageUnits(), switchingResource);
        return new ResourceMetaData(storageNodes, storageUnits);
    }
    
    /**
     * 取得存储节点集合.
     *
     * @param currentStorageNodes 当前存储节点集合
     * @param switchingResource switching resource
     * @return 存储节点集合
     */
    private Map<StorageNode, DataSource> getStorageNodes(final Map<StorageNode, DataSource> currentStorageNodes, final SwitchingResource switchingResource) {
        return currentStorageNodes.entrySet().stream()
                .filter(entry -> null == switchingResource || !switchingResource.getStaleDataSources().containsKey(entry.getKey()))
                .collect(Collectors.toMap(Entry::getKey, Entry::getValue, (oldValue, currentValue) -> currentValue, () -> new LinkedHashMap<>(currentStorageNodes.size(), 1F)));
    }
    
    /**
     * 取得存储单元集合.
     *
     * @param currentStorageUnits 当前存储单元集合
     * @param switchingResource switching resource
     * @return 存储单元集合
     */
    private Map<String, StorageUnit> getStorageUnits(final Map<String, StorageUnit> currentStorageUnits, final SwitchingResource switchingResource) {
        return currentStorageUnits.entrySet().stream()
                .filter(entry -> null == switchingResource || !switchingResource.getStaleStorageUnitNames().contains(entry.getKey()))
                .collect(Collectors.toMap(Entry::getKey, Entry::getValue, (oldValue, currentValue) -> currentValue, () -> new LinkedHashMap<>(currentStorageUnits.size(), 1F)));
    }
    
    /**
     * 取得数据库配置.
     *
     * @param currentResourceMetaData 当前存储资源元数据
     * @param switchingResource switching resource
     * @param toBeCreatedRuleConfigs to be created rule configs
     * @param metaDataContexts 元数据上下文集合
     * @return 数据库配置
     */
    private DatabaseConfiguration getDatabaseConfiguration(final ResourceMetaData currentResourceMetaData, final SwitchingResource switchingResource,
                                                           final Collection<RuleConfiguration> toBeCreatedRuleConfigs, final MetaDataContexts metaDataContexts) {
        Map<String, DataSourcePoolProperties> propsMap = null == switchingResource ? currentResourceMetaData.getStorageUnits().entrySet().stream()
                .collect(Collectors.toMap(Entry::getKey, entry -> entry.getValue().getDataSourcePoolProperties(), (oldValue, currentValue) -> oldValue, LinkedHashMap::new))
                : switchingResource.getMergedDataSourcePoolPropertiesMap();
        boolean isInstanceConnectionEnabled = metaDataContexts.getMetaData().getTemporaryProps().<Boolean>getValue(TemporaryConfigurationPropertyKey.INSTANCE_CONNECTION_ENABLED);
        Map<StorageNode, DataSource> storageNodeDataSources = getMergedStorageNodeDataSources(currentResourceMetaData, switchingResource);
        return new DataSourceProvidedDatabaseConfiguration(storageNodeDataSources, toBeCreatedRuleConfigs, propsMap, isInstanceConnectionEnabled);
    }
    
    /**
     * 上层入口见 {@link #getDatabaseConfiguration}.
     *
     * @param currentResourceMetaData 当前存储资源元数据
     * @param switchingResource switching resource
     * @return 结果
     */
    private Map<StorageNode, DataSource> getMergedStorageNodeDataSources(final ResourceMetaData currentResourceMetaData, final SwitchingResource switchingResource) {
        Map<StorageNode, DataSource> result = new LinkedHashMap<>(currentResourceMetaData.getDataSources());
        if (null != switchingResource && !switchingResource.getNewDataSources().isEmpty()) {
            result.putAll(switchingResource.getNewDataSources());
        }
        return result;
    }
}
