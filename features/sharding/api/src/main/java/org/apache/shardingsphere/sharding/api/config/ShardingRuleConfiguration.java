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

package org.apache.shardingsphere.sharding.api.config;

import com.cedarsoftware.util.CaseInsensitiveSet;
import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.infra.config.keygen.KeyGenerateStrategiesConfiguration;
import org.apache.shardingsphere.infra.config.rule.function.DistributedRuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.scope.DatabaseRuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.validator.constraint.spi.SPITypeExists;
import org.apache.shardingsphere.infra.config.rule.validator.group.RuleConfigurationTypeValidationGroup;
import org.apache.shardingsphere.sharding.api.config.rule.ShardingAutoTableRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.rule.ShardingTableReferenceRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.rule.ShardingTableRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.strategy.audit.ShardingAuditStrategyConfiguration;
import org.apache.shardingsphere.sharding.api.config.strategy.keygen.KeyGenerateStrategyConfiguration;
import org.apache.shardingsphere.sharding.api.config.strategy.sharding.ShardingStrategyConfiguration;
import org.apache.shardingsphere.sharding.api.config.validator.ValidShardingRuleConfiguration;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * 数据库级分片声明。表规则引用算法名称，算法定义保存 type 与 props。{@link org.apache.shardingsphere.sharding.api.config.rule.ShardingTableRuleConfiguration} 记录每张手工分片表的拓扑与策略。
 * Sharding rule configuration.
 */
@Getter
@Setter
@ValidShardingRuleConfiguration(groups = RuleConfigurationTypeValidationGroup.class)
public final class ShardingRuleConfiguration implements DatabaseRuleConfiguration, DistributedRuleConfiguration {
    
    /** 显式声明实际数据节点的逻辑表规则.  */
    @NotNull
    @Valid
    private Collection<@NotNull ShardingTableRuleConfiguration> tables = new LinkedList<>();
    
    /** 由自动分片算法推导拓扑的表规则.  */
    @NotNull
    @Valid
    private Collection<@NotNull ShardingAutoTableRuleConfiguration> autoTables = new LinkedList<>();
    
    /** 配置为绑定关系的逻辑表组，可供关联查询匹配共置分片.  */
    @NotNull
    @Valid
    private Collection<@NotNull ShardingTableReferenceRuleConfiguration> bindingTableGroups = new LinkedList<>();
    
    @Valid
    private ShardingStrategyConfiguration defaultDatabaseShardingStrategy;
    
    @Valid
    private ShardingStrategyConfiguration defaultTableShardingStrategy;
    
    @Valid
    private KeyGenerateStrategyConfiguration defaultKeyGenerateStrategy;
    
    @Valid
    private ShardingAuditStrategyConfiguration defaultAuditStrategy;
    
    private String defaultShardingColumn;
    
    @NotNull
    @Valid
    private Map<@NotBlank String, @NotNull KeyGenerateStrategiesConfiguration> keyGenerateStrategies = new LinkedHashMap<>();
    
    /** 配置名到算法类型和属性的映射，供分库与分表策略按名称引用.  */
    @NotNull
    @Valid
    @SPITypeExists(spiClassName = "org.apache.shardingsphere.sharding.spi.ShardingAlgorithm", groups = RuleConfigurationTypeValidationGroup.class)
    private Map<@NotBlank String, @NotNull AlgorithmConfiguration> shardingAlgorithms = new LinkedHashMap<>();
    
    /** 主键生成器.  */
    @NotNull
    @Valid
    @SPITypeExists(spiClassName = "org.apache.shardingsphere.infra.algorithm.keygen.spi.KeyGenerateAlgorithm", groups = RuleConfigurationTypeValidationGroup.class)
    private Map<@NotBlank String, @NotNull AlgorithmConfiguration> keyGenerators = new LinkedHashMap<>();
    
    @NotNull
    @Valid
    @SPITypeExists(spiClassName = "org.apache.shardingsphere.sharding.spi.ShardingAuditAlgorithm", groups = RuleConfigurationTypeValidationGroup.class)
    private Map<@NotBlank String, @NotNull AlgorithmConfiguration> auditors = new LinkedHashMap<>();
    
    /**
     * 取得逻辑表名集合.
     *
     * @see org.apache.shardingsphere.infra.config.rule.RuleConfiguration#getLogicTableNames
     */
    @Override
    public Collection<String> getLogicTableNames() {
        Collection<String> result = new CaseInsensitiveSet<>(tables.size() + autoTables.size());
        tables.forEach(each -> result.add(each.getLogicTable()));
        autoTables.forEach(each -> result.add(each.getLogicTable()));
        return result;
    }
}
