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

package org.apache.shardingsphere.sharding.checker.config;

import org.apache.shardingsphere.infra.config.rule.checker.DatabaseRuleConfigurationEmptyChecker;
import org.apache.shardingsphere.sharding.api.config.ShardingRuleConfiguration;

/**
 * 通过 {@link DatabaseRuleConfigurationEmptyChecker} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code ShardingRuleConfiguration.class}。
 * Sharding rule configuration empty checker.
 */
public final class ShardingRuleConfigurationEmptyChecker implements DatabaseRuleConfigurationEmptyChecker<ShardingRuleConfiguration> {
    
    /**
     * 此方法实现 {@link DatabaseRuleConfigurationEmptyChecker#isEmpty} 定义的契约.
     */
    @Override
    public boolean isEmpty(final ShardingRuleConfiguration ruleConfig) {
        return ruleConfig.getTables().isEmpty() && ruleConfig.getAutoTables().isEmpty() && ruleConfig.getBindingTableGroups().isEmpty()
                && null == ruleConfig.getDefaultDatabaseShardingStrategy() && null == ruleConfig.getDefaultTableShardingStrategy()
                && null == ruleConfig.getDefaultKeyGenerateStrategy() && null == ruleConfig.getDefaultAuditStrategy()
                && (null == ruleConfig.getDefaultShardingColumn() || ruleConfig.getDefaultShardingColumn().isEmpty())
                && ruleConfig.getKeyGenerateStrategies().isEmpty()
                && ruleConfig.getShardingAlgorithms().isEmpty() && ruleConfig.getKeyGenerators().isEmpty()
                && ruleConfig.getAuditors().isEmpty();
    }
    
    /**
     * 此实现的类型标识为 {@code ShardingRuleConfiguration.class}.
     *
     * @see DatabaseRuleConfigurationEmptyChecker#getType
     */
    @Override
    public Class<ShardingRuleConfiguration> getType() {
        return ShardingRuleConfiguration.class;
    }
}
