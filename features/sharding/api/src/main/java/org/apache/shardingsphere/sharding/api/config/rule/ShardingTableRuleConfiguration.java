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

package org.apache.shardingsphere.sharding.api.config.rule;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.infra.config.rule.validator.group.RuleConfigurationTypeValidationGroup;
import org.apache.shardingsphere.sharding.api.config.strategy.audit.ShardingAuditStrategyConfiguration;
import org.apache.shardingsphere.sharding.api.config.strategy.sharding.ShardingStrategyConfiguration;
import org.apache.shardingsphere.sharding.api.config.validator.ValidShardingTableRuleConfiguration;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 描述一张逻辑表的实际数据节点及库、表两级策略。actualDataNodes 可以是行表达式，由运行时规则展开。
 * Sharding table rule configuration.
 */
@ValidShardingTableRuleConfiguration(groups = RuleConfigurationTypeValidationGroup.class)
@RequiredArgsConstructor
@Getter
@Setter
public final class ShardingTableRuleConfiguration {
    
    /** SQL 中出现的逻辑表名.  */
    @NotBlank
    private final String logicTable;
    
    /** 实际库名与表名组成的节点表达式.  */
    private final String actualDataNodes;
    
    /** 分库策略.  */
    @Valid
    private ShardingStrategyConfiguration databaseShardingStrategy;
    
    /** 分表策略.  */
    @Valid
    private ShardingStrategyConfiguration tableShardingStrategy;
    
    @Valid
    private ShardingAuditStrategyConfiguration auditStrategy;
}
