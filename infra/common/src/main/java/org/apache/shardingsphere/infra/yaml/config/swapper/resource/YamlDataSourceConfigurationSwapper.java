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

package org.apache.shardingsphere.infra.yaml.config.swapper.resource;

import com.google.common.base.Preconditions;
import org.apache.shardingsphere.infra.datasource.pool.props.domain.DataSourcePoolProperties;
import org.apache.shardingsphere.infra.yaml.config.pojo.YamlRootConfiguration;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 处理 YAML 表示和配置对象之间的映射。
 * YAML data source configuration swapper.
 */
public final class YamlDataSourceConfigurationSwapper {
    
    private static final String DATA_SOURCE_CLASS_NAME_KEY = "dataSourceClassName";
    
    private static final String CUSTOM_POOL_PROPS_KEY = "customPoolProps";
    
    /**
     * 取得数据源连接池属性集合映射。
     * Get data source pool properties.
     *
     * @param yamlRootConfig YAML root configuration
     * @return data source name to data source pool properties map
     */
    public Map<String, DataSourcePoolProperties> getDataSourcePoolPropertiesMap(final YamlRootConfiguration yamlRootConfig) {
        return getDataSourcePoolPropertiesMap(yamlRootConfig.getDataSources());
    }
    
    /**
     * 取得数据源连接池属性集合映射。
     * Get data source pool properties.
     *
     * @param yamlDataSourceConfigs YAML data source configurations
     * @return data source name to data source pool properties map
     */
    public Map<String, DataSourcePoolProperties> getDataSourcePoolPropertiesMap(final Map<String, Map<String, Object>> yamlDataSourceConfigs) {
        Map<String, DataSourcePoolProperties> result = new LinkedHashMap<>(yamlDataSourceConfigs.size(), 1F);
        yamlDataSourceConfigs.forEach((key, value) -> result.put(key, swapToDataSourcePoolProperties(value)));
        return result;
    }
    
    /**
     * 处理 {@code swapToDataSourcePoolProperties} 时使用 {@link DataSourcePoolProperties}。
     * Swap to data source pool properties.
     *
     * @param yamlConfig YAML 配置对象 (YAML configurations)
     * @return data source pool properties
     */
    public DataSourcePoolProperties swapToDataSourcePoolProperties(final Map<String, Object> yamlConfig) {
        Preconditions.checkState(yamlConfig.containsKey(DATA_SOURCE_CLASS_NAME_KEY), "%s can not be null.", DATA_SOURCE_CLASS_NAME_KEY);
        return new DataSourcePoolProperties(yamlConfig.get(DATA_SOURCE_CLASS_NAME_KEY).toString(), getProperties(yamlConfig));
    }
    
    /**
     * 取得属性集合.
     *
     * @param yamlConfig YAML 配置对象
     * @return 属性集合
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private Map<String, Object> getProperties(final Map<String, Object> yamlConfig) {
        Map<String, Object> result = new HashMap<>(yamlConfig);
        if ("com.zaxxer.hikari.HikariDataSource".equals(result.get(DATA_SOURCE_CLASS_NAME_KEY).toString())) {
            result.remove(DATA_SOURCE_CLASS_NAME_KEY);
        }
        if (null != yamlConfig.get(CUSTOM_POOL_PROPS_KEY)) {
            result.putAll((Map) yamlConfig.get(CUSTOM_POOL_PROPS_KEY));
        }
        result.remove(CUSTOM_POOL_PROPS_KEY);
        return result;
    }
    
    /**
     * Swap to map from data source properties.
     *
     * @param props data source pool properties
     * @return data source map
     */
    public Map<String, Object> swapToMap(final DataSourcePoolProperties props) {
        Map<String, Object> result = new HashMap<>(props.getAllStandardProperties());
        result.put(DATA_SOURCE_CLASS_NAME_KEY, props.getPoolClassName());
        return result;
    }
}
