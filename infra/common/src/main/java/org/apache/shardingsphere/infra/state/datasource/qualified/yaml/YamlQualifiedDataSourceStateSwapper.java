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

package org.apache.shardingsphere.infra.state.datasource.qualified.yaml;

import org.apache.shardingsphere.infra.state.datasource.DataSourceState;
import org.apache.shardingsphere.infra.state.datasource.qualified.QualifiedDataSourceState;
import org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper;

/**
 * 将 YAML 节点转换为 {@code QualifiedDataSourceState}，供规则或配置的 Java API 使用。
 * YAML qualified data source state swapper.
 */
public final class YamlQualifiedDataSourceStateSwapper implements YamlConfigurationSwapper<YamlQualifiedDataSourceState, QualifiedDataSourceState> {
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点.
     *
     * @see YamlConfigurationSwapper#swapToYamlConfiguration
     */
    @Override
    public YamlQualifiedDataSourceState swapToYamlConfiguration(final QualifiedDataSourceState data) {
        YamlQualifiedDataSourceState result = new YamlQualifiedDataSourceState();
        result.setState(data.getState().name());
        return result;
    }
    
    /**
     * 创建 {@link QualifiedDataSourceState} 作为返回值.
     *
     * @see YamlConfigurationSwapper#swapToObject
     */
    @Override
    public QualifiedDataSourceState swapToObject(final YamlQualifiedDataSourceState yamlConfig) {
        return new QualifiedDataSourceState(DataSourceState.valueOf(yamlConfig.getState()));
    }
}
