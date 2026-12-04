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

package org.apache.shardingsphere.infra.algorithm.core.yaml;

import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper;

/**
 * 将 YAML 节点转换为 {@code AlgorithmConfiguration}，供规则或配置的 Java API 使用。可在
 * {@link org.apache.shardingsphere.infra.algorithm.core.processor.AlgorithmChangedProcessor#swapRuleItemConfiguration} 查看构造位置。
 * YAML algorithm configuration swapper.
 */
public final class YamlAlgorithmConfigurationSwapper implements YamlConfigurationSwapper<YamlAlgorithmConfiguration, AlgorithmConfiguration> {
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点.
     *
     * @see YamlConfigurationSwapper#swapToYamlConfiguration
     */
    @Override
    public YamlAlgorithmConfiguration swapToYamlConfiguration(final AlgorithmConfiguration data) {
        if (null == data) {
            return null;
        }
        YamlAlgorithmConfiguration result = new YamlAlgorithmConfiguration();
        result.setType(data.getType());
        result.setProps(data.getProps());
        return result;
    }
    
    /**
     * 从 YAML 节点还原对应的 Java 配置对象.
     *
     * @see YamlConfigurationSwapper#swapToObject
     */
    @Override
    public AlgorithmConfiguration swapToObject(final YamlAlgorithmConfiguration yamlConfig) {
        return null == yamlConfig ? null : new AlgorithmConfiguration(yamlConfig.getType(), yamlConfig.getProps());
    }
}
