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

package org.apache.shardingsphere.distsql.handler.executor.configuration.yaml.swapper;

import org.apache.shardingsphere.distsql.handler.executor.configuration.yaml.YamlDataSourceConfiguration;
import org.apache.shardingsphere.infra.datasource.pool.config.ConnectionConfiguration;
import org.apache.shardingsphere.infra.datasource.pool.config.DataSourceConfiguration;
import org.apache.shardingsphere.infra.datasource.pool.config.PoolConfiguration;

/**
 * 处理 YAML 表示和配置对象之间的映射。
 * YAML data source configuration swapper for DistSQL.
 */
public final class YamlDataSourceConfigurationSwapper {
    
    /**
     * 创建 {@link DataSourceConfiguration} 作为返回值。
     * Swap YAML data source configuration to data source configuration.
     *
     * @param yamlConfig YAML 配置对象 (YAML data source configuration)
     * @return data source configuration
     */
    public DataSourceConfiguration swap(final YamlDataSourceConfiguration yamlConfig) {
        return new DataSourceConfiguration(swapConnectionConfiguration(yamlConfig), swapPoolConfiguration(yamlConfig));
    }
    
    /**
     * 创建 {@link ConnectionConfiguration} 作为返回值.
     *
     * @param yamlConfig YAML 配置对象
     * @return {@code ConnectionConfiguration} 类型的结果
     */
    private ConnectionConfiguration swapConnectionConfiguration(final YamlDataSourceConfiguration yamlConfig) {
        return new ConnectionConfiguration(yamlConfig.getDataSourceClassName(), yamlConfig.getDriverClassName(), yamlConfig.getUrl(), yamlConfig.getUsername(), yamlConfig.getPassword());
    }
    
    private PoolConfiguration swapPoolConfiguration(final YamlDataSourceConfiguration yamlConfig) {
        return new PoolConfiguration(yamlConfig.getConnectionTimeoutMilliseconds(), yamlConfig.getIdleTimeoutMilliseconds(),
                yamlConfig.getMaxLifetimeMilliseconds(), yamlConfig.getMaxPoolSize(), yamlConfig.getMinPoolSize(), yamlConfig.getReadOnly(), yamlConfig.getCustomPoolProps());
    }
}
