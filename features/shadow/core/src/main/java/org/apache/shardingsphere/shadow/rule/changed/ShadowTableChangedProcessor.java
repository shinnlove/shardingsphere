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

package org.apache.shardingsphere.shadow.rule.changed;

import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.mode.spi.rule.RuleChangedItemType;
import org.apache.shardingsphere.mode.spi.rule.RuleItemConfigurationChangedProcessor;
import org.apache.shardingsphere.shadow.config.ShadowRuleConfiguration;
import org.apache.shardingsphere.shadow.config.table.ShadowTableConfiguration;
import org.apache.shardingsphere.shadow.rule.ShadowRule;
import org.apache.shardingsphere.shadow.yaml.config.table.YamlShadowTableConfiguration;
import org.apache.shardingsphere.shadow.yaml.swapper.table.YamlShadowTableConfigurationSwapper;

/**
 * 通过 {@link RuleItemConfigurationChangedProcessor} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code new RuleChangedItemType("shadow", "tables")}。
 * Shadow table changed processor.
 */
public final class ShadowTableChangedProcessor implements RuleItemConfigurationChangedProcessor<ShadowRuleConfiguration, ShadowTableConfiguration> {
    
    /**
     * 从新建的 {@link YamlShadowTableConfigurationSwapper} 开始计算，返回表达式最终取 {@code swapToObject} 的结果，类型为 {@code ShadowTableConfiguration}.
     *
     * @see RuleItemConfigurationChangedProcessor#swapRuleItemConfiguration
     */
    @Override
    public ShadowTableConfiguration swapRuleItemConfiguration(final String itemName, final String yamlContent) {
        return new YamlShadowTableConfigurationSwapper().swapToObject(YamlEngine.unmarshal(yamlContent, YamlShadowTableConfiguration.class));
    }
    
    /**
     * 查找规则配置.
     *
     * @see RuleItemConfigurationChangedProcessor#findRuleConfiguration
     */
    @Override
    public ShadowRuleConfiguration findRuleConfiguration(final ShardingSphereDatabase database) {
        return database.getRuleMetaData().findSingleRule(ShadowRule.class).map(ShadowRule::getConfiguration).orElseGet(ShadowRuleConfiguration::new);
    }
    
    /**
     * 在此实现中调用 {@code put}.
     *
     * @see RuleItemConfigurationChangedProcessor#changeRuleItemConfiguration
     */
    @Override
    public void changeRuleItemConfiguration(final String itemName, final ShadowRuleConfiguration currentRuleConfig, final ShadowTableConfiguration toBeChangedItemConfig) {
        currentRuleConfig.getTables().put(itemName, toBeChangedItemConfig);
    }
    
    /**
     * 在此实现中调用 {@code remove}.
     *
     * @see RuleItemConfigurationChangedProcessor#dropRuleItemConfiguration
     */
    @Override
    public void dropRuleItemConfiguration(final String itemName, final ShadowRuleConfiguration currentRuleConfig) {
        currentRuleConfig.getTables().remove(itemName);
    }
    
    /**
     * 创建 {@link RuleChangedItemType} 作为返回值.
     *
     * @see RuleItemConfigurationChangedProcessor#getType
     */
    @Override
    public RuleChangedItemType getType() {
        return new RuleChangedItemType("shadow", "tables");
    }
}
