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

package org.apache.shardingsphere.globalclock.yaml.swapper;

import org.apache.shardingsphere.globalclock.config.GlobalClockRuleConfiguration;
import org.apache.shardingsphere.globalclock.rule.constant.GlobalClockOrder;
import org.apache.shardingsphere.globalclock.yaml.config.YamlGlobalClockRuleConfiguration;
import org.apache.shardingsphere.infra.yaml.config.swapper.rule.YamlRuleConfigurationSwapper;

/**
 * 将 YAML 节点转换为 {@code GlobalClockRuleConfiguration}，供规则或配置的 Java API 使用。通过 {@link YamlRuleConfigurationSwapper} 的 SPI 描述文件注册。
 * YAML global clock rule configuration swapper.
 */
public final class YamlGlobalClockRuleConfigurationSwapper implements YamlRuleConfigurationSwapper<YamlGlobalClockRuleConfiguration, GlobalClockRuleConfiguration> {
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点.
     *
     * @see org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper#swapToYamlConfiguration
     */
    @Override
    public YamlGlobalClockRuleConfiguration swapToYamlConfiguration(final GlobalClockRuleConfiguration data) {
        YamlGlobalClockRuleConfiguration result = new YamlGlobalClockRuleConfiguration();
        result.setType(data.getType());
        result.setProvider(data.getProvider());
        result.setEnabled(data.isEnabled());
        result.setProps(data.getProps());
        return result;
    }
    
    /**
     * 创建 {@link GlobalClockRuleConfiguration} 作为返回值.
     *
     * @see org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper#swapToObject
     */
    @Override
    public GlobalClockRuleConfiguration swapToObject(final YamlGlobalClockRuleConfiguration yamlConfig) {
        return new GlobalClockRuleConfiguration(yamlConfig.getType(), yamlConfig.getProvider(), yamlConfig.isEnabled(), yamlConfig.getProps());
    }
    
    /**
     * 规则在 YAML 中的标签为 {@code "GLOBAL_CLOCK"}.
     *
     * @see YamlRuleConfigurationSwapper#getRuleTagName
     */
    @Override
    public String getRuleTagName() {
        return "GLOBAL_CLOCK";
    }
    
    /**
     * 排序值为 {@code GlobalClockOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return GlobalClockOrder.ORDER;
    }
    
    /**
     * 匹配的目标类型为 {@code GlobalClockRuleConfiguration.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<GlobalClockRuleConfiguration> getTypeClass() {
        return GlobalClockRuleConfiguration.class;
    }
}
