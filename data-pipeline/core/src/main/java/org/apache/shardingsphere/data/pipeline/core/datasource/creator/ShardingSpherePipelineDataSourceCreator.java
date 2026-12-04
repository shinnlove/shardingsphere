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

package org.apache.shardingsphere.data.pipeline.core.datasource.creator;

import org.apache.shardingsphere.authority.config.AuthorityRuleConfiguration;
import org.apache.shardingsphere.data.pipeline.api.type.ShardingSpherePipelineDataSourceConfiguration;
import org.apache.shardingsphere.data.pipeline.core.context.PipelineContextManager;
import org.apache.shardingsphere.data.pipeline.core.datasource.rule.PipelineRuleConfigurationReviser;
import org.apache.shardingsphere.data.pipeline.spi.PipelineDataSourceCreator;
import org.apache.shardingsphere.driver.api.ShardingSphereDataSourceFactory;
import org.apache.shardingsphere.infra.config.mode.ModeConfiguration;
import org.apache.shardingsphere.infra.config.props.ConfigurationPropertyKey;
import org.apache.shardingsphere.infra.config.props.temporary.TemporaryConfigurationPropertyKey;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.datasource.pool.creator.DataSourcePoolCreator;
import org.apache.shardingsphere.infra.datasource.pool.destroyer.DataSourcePoolDestroyer;
import org.apache.shardingsphere.infra.datasource.pool.props.domain.DataSourcePoolProperties;
import org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPILoader;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.infra.yaml.config.pojo.YamlRootConfiguration;
import org.apache.shardingsphere.infra.yaml.config.swapper.rule.YamlRuleConfigurationSwapperEngine;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.mode.repository.standalone.StandalonePersistRepositoryConfiguration;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * 通过 {@link PipelineDataSourceCreator} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code ShardingSpherePipelineDataSourceConfiguration.TYPE}。
 * ShardingSphere pipeline data source creator.
 */
public final class ShardingSpherePipelineDataSourceCreator implements PipelineDataSourceCreator {
    
    /**
     * 完成 {@code create} 后返回 {@code createShardingSphereDataSource(config, ruleConfigs)}.
     *
     * @see PipelineDataSourceCreator#create
     */
    @Override
    public DataSource create(final Object dataSourceConfig) throws SQLException {
        ShardingSpherePipelineDataSourceConfiguration config = (ShardingSpherePipelineDataSourceConfiguration) dataSourceConfig;
        Collection<RuleConfiguration> ruleConfigs = copyRuleConfigurations(config.getRuleConfigurations());
        removeAuthorityRuleConfiguration(ruleConfigs);
        reviseRuleConfiguration(ruleConfigs);
        return createShardingSphereDataSource(config, ruleConfigs);
    }
    
    /**
     * 处理 {@code copyRuleConfigurations} 时使用 {@link YamlRuleConfigurationSwapperEngine}、{@link YamlRootConfiguration}.
     *
     * @param ruleConfigs 规则配置集合
     * @return 结果集合，元素类型为 {@code RuleConfiguration}
     */
    private Collection<RuleConfiguration> copyRuleConfigurations(final Collection<RuleConfiguration> ruleConfigs) {
        YamlRuleConfigurationSwapperEngine swapper = new YamlRuleConfigurationSwapperEngine();
        YamlRootConfiguration yamlConfig = new YamlRootConfiguration();
        yamlConfig.setRules(swapper.swapToYamlRuleConfigurations(ruleConfigs));
        return swapper.swapToRuleConfigurations(YamlEngine.unmarshal(YamlEngine.marshal(yamlConfig), YamlRootConfiguration.class, true).getRules());
    }
    
    /**
     * 将调用交给 {@code ruleConfigs.removeIf}.
     *
     * @param ruleConfigs 规则配置集合
     */
    private void removeAuthorityRuleConfiguration(final Collection<RuleConfiguration> ruleConfigs) {
        ruleConfigs.removeIf(AuthorityRuleConfiguration.class::isInstance);
    }
    
    /**
     * 创建配置属性集合.
     *
     * @return 配置属性
     */
    private Properties createConfigurationProperties() {
        Properties realtimeProps = getRealtimeProperties();
        Properties result = new Properties();
        for (String each : getConfigurationPropertyKeys()) {
            Object value = realtimeProps.get(each);
            if (null != value) {
                result.put(each, value);
            }
        }
        result.put(TemporaryConfigurationPropertyKey.SYSTEM_SCHEMA_METADATA_ASSEMBLY_ENABLED.getKey(), String.valueOf(Boolean.FALSE));
        // Set a large enough value to enable ConnectionMode.MEMORY_STRICTLY, make sure streaming query work.
        result.put(ConfigurationPropertyKey.MAX_CONNECTIONS_SIZE_PER_QUERY.getKey(), 100000);
        return result;
    }
    
    /**
     * 上层入口见 {@link #createConfigurationProperties}.
     *
     * @return 配置属性
     */
    private Properties getRealtimeProperties() {
        ContextManager contextManager = PipelineContextManager.getProxyContext();
        if (null == contextManager) {
            return new Properties();
        }
        return contextManager.getMetaDataContexts().getMetaData().getProps().getProps();
    }
    
    /**
     * 取得配置属性键集合.
     *
     * @return 配置属性键集合
     */
    private List<String> getConfigurationPropertyKeys() {
        List<String> result = new LinkedList<>();
        result.add(ConfigurationPropertyKey.KERNEL_EXECUTOR_SIZE.getKey());
        result.add(ConfigurationPropertyKey.SQL_SHOW.getKey());
        return result;
    }
    
    @SuppressWarnings("unchecked")
    private void reviseRuleConfiguration(final Collection<RuleConfiguration> ruleConfigs) {
        OrderedSPILoader.getServices(PipelineRuleConfigurationReviser.class, ruleConfigs).forEach((key, value) -> value.revise(key));
    }
    
    private ModeConfiguration createStandaloneModeConfiguration() {
        return new ModeConfiguration("Standalone", new StandalonePersistRepositoryConfiguration("Memory", new Properties()));
    }
    
    /**
     * 创建ShardingSphere数据源.
     *
     * @param config 配置对象
     * @param ruleConfigs 规则配置集合
     * @return 数据源
     * @throws SQLException 处理过程中抛出此异常
     */
    private DataSource createShardingSphereDataSource(final ShardingSpherePipelineDataSourceConfiguration config, final Collection<RuleConfiguration> ruleConfigs) throws SQLException {
        Map<String, DataSourcePoolProperties> dataSourcePropsMap = config.getDataSourcePoolPropertiesMap();
        Map<String, DataSource> dataSourceMap = DataSourcePoolCreator.create(dataSourcePropsMap, false);
        try {
            return ShardingSphereDataSourceFactory.createDataSource(config.getDatabaseName(), createStandaloneModeConfiguration(), dataSourceMap, ruleConfigs, createConfigurationProperties());
            // CHECKSTYLE:OFF
        } catch (final SQLException | RuntimeException ex) {
            // CHECKSTYLE:ON
            dataSourceMap.values().stream().map(DataSourcePoolDestroyer::new).forEach(DataSourcePoolDestroyer::asyncDestroy);
            throw ex;
        }
    }
    
    /**
     * 此实现的类型标识为 {@code ShardingSpherePipelineDataSourceConfiguration.TYPE}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return ShardingSpherePipelineDataSourceConfiguration.TYPE;
    }
}
