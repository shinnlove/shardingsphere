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

package org.apache.shardingsphere.shadow.yaml.swapper.table;

import org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper;
import org.apache.shardingsphere.shadow.config.table.ShadowTableConfiguration;
import org.apache.shardingsphere.shadow.yaml.config.table.YamlShadowTableConfiguration;

import java.util.LinkedList;

/**
 * 将 YAML 节点转换为 {@code ShadowTableConfiguration}，供规则或配置的 Java API 使用。可在 {@link org.apache.shardingsphere.shadow.rule.changed.ShadowTableChangedProcessor#swapRuleItemConfiguration}
 * 查看构造位置。
 * YAML shadow table configuration swapper.
 */
public final class YamlShadowTableConfigurationSwapper implements YamlConfigurationSwapper<YamlShadowTableConfiguration, ShadowTableConfiguration> {
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点.
     *
     * @see YamlConfigurationSwapper#swapToYamlConfiguration
     */
    @Override
    public YamlShadowTableConfiguration swapToYamlConfiguration(final ShadowTableConfiguration data) {
        YamlShadowTableConfiguration result = new YamlShadowTableConfiguration();
        result.setDataSourceNames(new LinkedList<>(data.getDataSourceNames()));
        result.setShadowAlgorithmNames(new LinkedList<>(data.getShadowAlgorithmNames()));
        return result;
    }
    
    /**
     * 从 YAML 节点还原对应的 Java 配置对象.
     *
     * @see YamlConfigurationSwapper#swapToObject
     */
    @Override
    public ShadowTableConfiguration swapToObject(final YamlShadowTableConfiguration yamlConfig) {
        return new ShadowTableConfiguration(yamlConfig.getDataSourceNames(), new LinkedList<>(yamlConfig.getShadowAlgorithmNames()));
    }
}
