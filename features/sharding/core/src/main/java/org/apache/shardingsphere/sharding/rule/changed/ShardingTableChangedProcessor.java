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

package org.apache.shardingsphere.sharding.rule.changed;

import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.mode.spi.rule.RuleChangedItemType;
import org.apache.shardingsphere.mode.spi.rule.RuleItemConfigurationChangedProcessor;
import org.apache.shardingsphere.sharding.api.config.ShardingRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.rule.ShardingTableRuleConfiguration;
import org.apache.shardingsphere.sharding.rule.ShardingRule;
import org.apache.shardingsphere.sharding.yaml.config.rule.YamlTableRuleConfiguration;
import org.apache.shardingsphere.sharding.yaml.swapper.rule.YamlShardingTableRuleConfigurationSwapper;

/**
 * 通过 {@link RuleItemConfigurationChangedProcessor} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code new RuleChangedItemType("sharding", "tables")}。
 * Sharding table changed processor.
 */
public final class ShardingTableChangedProcessor implements RuleItemConfigurationChangedProcessor<ShardingRuleConfiguration, ShardingTableRuleConfiguration> {
    
    /**
     * 从新建的 {@link YamlShardingTableRuleConfigurationSwapper} 开始计算，返回表达式最终取 {@code swapToObject} 的结果，类型为 {@code ShardingTableRuleConfiguration}.
     *
     * @see RuleItemConfigurationChangedProcessor#swapRuleItemConfiguration
     */
    @Override
    public ShardingTableRuleConfiguration swapRuleItemConfiguration(final String itemName, final String yamlContent) {
        return new YamlShardingTableRuleConfigurationSwapper().swapToObject(YamlEngine.unmarshal(yamlContent, YamlTableRuleConfiguration.class));
    }
    
    /**
     * 查找规则配置.
     *
     * @see RuleItemConfigurationChangedProcessor#findRuleConfiguration
     */
    @Override
    public ShardingRuleConfiguration findRuleConfiguration(final ShardingSphereDatabase database) {
        return database.getRuleMetaData().findSingleRule(ShardingRule.class).map(ShardingRule::getConfiguration).orElseGet(ShardingRuleConfiguration::new);
    }
    
    /**
     * 此方法实现 {@link RuleItemConfigurationChangedProcessor#changeRuleItemConfiguration} 定义的契约.
     */
    @Override
    public void changeRuleItemConfiguration(final String itemName, final ShardingRuleConfiguration currentRuleConfig, final ShardingTableRuleConfiguration toBeChangedItemConfig) {
        currentRuleConfig.getTables().removeIf(each -> each.getLogicTable().equals(itemName));
        currentRuleConfig.getTables().add(toBeChangedItemConfig);
    }
    
    /**
     * 在此实现中调用 {@code removeIf}.
     *
     * @see RuleItemConfigurationChangedProcessor#dropRuleItemConfiguration
     */
    @Override
    public void dropRuleItemConfiguration(final String itemName, final ShardingRuleConfiguration currentRuleConfig) {
        currentRuleConfig.getTables().removeIf(each -> each.getLogicTable().equals(itemName));
    }
    
    /**
     * 创建 {@link RuleChangedItemType} 作为返回值.
     *
     * @see RuleItemConfigurationChangedProcessor#getType
     */
    @Override
    public RuleChangedItemType getType() {
        return new RuleChangedItemType("sharding", "tables");
    }
}
