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

package org.apache.shardingsphere.encrypt.rule.changed;

import org.apache.shardingsphere.encrypt.config.EncryptRuleConfiguration;
import org.apache.shardingsphere.encrypt.config.rule.EncryptTableRuleConfiguration;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.encrypt.yaml.config.rule.YamlEncryptTableRuleConfiguration;
import org.apache.shardingsphere.encrypt.yaml.swapper.rule.YamlEncryptTableRuleConfigurationSwapper;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.mode.spi.rule.RuleChangedItemType;
import org.apache.shardingsphere.mode.spi.rule.RuleItemConfigurationChangedProcessor;

import java.util.LinkedHashMap;
import java.util.LinkedList;

/**
 * 通过 {@link RuleItemConfigurationChangedProcessor} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code new RuleChangedItemType("encrypt", "tables")}。
 * Encrypt table changed processor.
 */
public final class EncryptTableChangedProcessor implements RuleItemConfigurationChangedProcessor<EncryptRuleConfiguration, EncryptTableRuleConfiguration> {
    
    /**
     * 从新建的 {@link YamlEncryptTableRuleConfigurationSwapper} 开始计算，返回表达式最终取 {@code swapToObject} 的结果，类型为 {@code EncryptTableRuleConfiguration}.
     *
     * @see RuleItemConfigurationChangedProcessor#swapRuleItemConfiguration
     */
    @Override
    public EncryptTableRuleConfiguration swapRuleItemConfiguration(final String itemName, final String yamlContent) {
        return new YamlEncryptTableRuleConfigurationSwapper().swapToObject(YamlEngine.unmarshal(yamlContent, YamlEncryptTableRuleConfiguration.class));
    }
    
    /**
     * 查找规则配置.
     *
     * @see RuleItemConfigurationChangedProcessor#findRuleConfiguration
     */
    @Override
    public EncryptRuleConfiguration findRuleConfiguration(final ShardingSphereDatabase database) {
        return database.getRuleMetaData().findSingleRule(EncryptRule.class).map(EncryptRule::getConfiguration)
                .orElseGet(() -> new EncryptRuleConfiguration(new LinkedList<>(), new LinkedHashMap<>()));
    }
    
    /**
     * 此方法实现 {@link RuleItemConfigurationChangedProcessor#changeRuleItemConfiguration} 定义的契约.
     */
    @Override
    public void changeRuleItemConfiguration(final String itemName, final EncryptRuleConfiguration currentRuleConfig, final EncryptTableRuleConfiguration toBeChangedItemConfig) {
        // TODO refactor DistSQL to only persist config
        currentRuleConfig.getTables().removeIf(each -> each.getName().equalsIgnoreCase(toBeChangedItemConfig.getName()));
        currentRuleConfig.getTables().add(toBeChangedItemConfig);
    }
    
    /**
     * 在此实现中调用 {@code removeIf}.
     *
     * @see RuleItemConfigurationChangedProcessor#dropRuleItemConfiguration
     */
    @Override
    public void dropRuleItemConfiguration(final String itemName, final EncryptRuleConfiguration currentRuleConfig) {
        currentRuleConfig.getTables().removeIf(each -> each.getName().equalsIgnoreCase(itemName));
    }
    
    /**
     * 创建 {@link RuleChangedItemType} 作为返回值.
     *
     * @see RuleItemConfigurationChangedProcessor#getType
     */
    @Override
    public RuleChangedItemType getType() {
        return new RuleChangedItemType("encrypt", "tables");
    }
}
