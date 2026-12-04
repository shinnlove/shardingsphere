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

package org.apache.shardingsphere.infra.rule.builder.database;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.config.database.DatabaseConfiguration;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.checker.DatabaseRuleConfigurationCheckEngine;
import org.apache.shardingsphere.infra.config.rule.checker.DatabaseRuleConfigurationChecker;
import org.apache.shardingsphere.infra.config.rule.checker.DatabaseRuleConfigurationEmptyChecker;
import org.apache.shardingsphere.infra.config.rule.function.DistributedRuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.function.EnhancedRuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.scope.DatabaseRuleConfiguration;
import org.apache.shardingsphere.infra.config.rule.validator.RuleConfigurationValidator;
import org.apache.shardingsphere.infra.instance.ComputeNodeInstanceContext;
import org.apache.shardingsphere.infra.metadata.database.resource.ResourceMetaData;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.scope.DatabaseRule;
import org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPILoader;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

/**
 * 按配置类型选择数据库规则构建器，并把已构建规则传入后续构建步骤。分片配置最终交给 ShardingRuleBuilder。
 * Database rules builder.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DatabaseRulesBuilder {
    
    /**
     * 完成 {@code build} 后返回 {@code result}.
     * Build database rules.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param protocolType 当前操作使用的数据库协议类型 (protocol type)
     * @param databaseConfig 数据库配置 (database configuration)
     * @param computeNodeInstanceContext 计算节点实例上下文 (compute node instance context)
     * @param resourceMetaData 存储资源元数据 (resource meta data)
     * @return built rules
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Collection<ShardingSphereRule> build(final String databaseName, final DatabaseType protocolType, final DatabaseConfiguration databaseConfig,
                                                       final ComputeNodeInstanceContext computeNodeInstanceContext, final ResourceMetaData resourceMetaData) {
        RuleConfigurationValidator.validate(databaseConfig.getRuleConfigurations());
        Map<RuleConfiguration, DatabaseRuleBuilder> ruleBuilderMap = getRuleBuilderMap(databaseConfig);
        Collection<ShardingSphereRule> result = new LinkedList<>();
        for (Entry<RuleConfiguration, DatabaseRuleBuilder> entry : ruleBuilderMap.entrySet()) {
            DatabaseRuleConfigurationChecker configChecker = OrderedSPILoader.getServicesByClass(
                    DatabaseRuleConfigurationChecker.class, Collections.singleton(entry.getKey().getClass())).get(entry.getKey().getClass());
            if (null != configChecker) {
                DatabaseRuleConfigurationCheckEngine.checkTableNamesNotDuplicated(entry.getKey(), databaseName, configChecker);
                configChecker.check(databaseName, entry.getKey(), resourceMetaData.getDataSourceMap(), result);
            }
            DatabaseRule rule = entry.getValue().build(entry.getKey(), databaseName, protocolType, resourceMetaData, result, computeNodeInstanceContext);
            result.add(rule);
        }
        return result;
    }
    
    /**
     * 返回值取自 {@code build} 的调用结果，类型为 {@code ShardingSphereRule}.
     * Build database rule.
     *
     * @param databaseName 逻辑数据库名称 (database name)
     * @param protocolType 当前操作使用的数据库协议类型 (protocol type)
     * @param rules 本次处理的规则集合 (rules)
     * @param ruleConfig 规则配置 (rule configuration)
     * @param computeNodeInstanceContext 计算节点实例上下文 (compute node instance context)
     * @param resourceMetaData 存储资源元数据 (resource meta data)
     * @return built rule
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static ShardingSphereRule build(final String databaseName, final DatabaseType protocolType, final Collection<ShardingSphereRule> rules, final RuleConfiguration ruleConfig,
                                           final ComputeNodeInstanceContext computeNodeInstanceContext, final ResourceMetaData resourceMetaData) {
        RuleConfigurationValidator.validate(ruleConfig);
        DatabaseRuleBuilder databaseRuleBuilder = OrderedSPILoader.getServices(DatabaseRuleBuilder.class, Collections.singleton(ruleConfig)).get(ruleConfig);
        DatabaseRuleConfigurationChecker configChecker =
                OrderedSPILoader.getServicesByClass(DatabaseRuleConfigurationChecker.class, Collections.singleton(ruleConfig.getClass())).get(ruleConfig.getClass());
        if (null != configChecker) {
            DatabaseRuleConfigurationCheckEngine.checkTableNamesNotDuplicated(ruleConfig, databaseName, configChecker);
            configChecker.check(databaseName, ruleConfig, resourceMetaData.getDataSourceMap(), rules);
        }
        return databaseRuleBuilder.build(ruleConfig, databaseName, protocolType, resourceMetaData, rules, computeNodeInstanceContext);
    }
    
    /**
     * 取得规则构建器映射.
     *
     * @param databaseConfig 数据库配置
     * @return 规则构建器映射
     */
    @SuppressWarnings("rawtypes")
    private static Map<RuleConfiguration, DatabaseRuleBuilder> getRuleBuilderMap(final DatabaseConfiguration databaseConfig) {
        Collection<RuleConfiguration> filteredRuleConfigs = filterEmptyRuleConfigurations(databaseConfig.getRuleConfigurations());
        Map<RuleConfiguration, DatabaseRuleBuilder> result = new LinkedHashMap<>();
        result.putAll(getDistributedRuleBuilderMap(filteredRuleConfigs));
        result.putAll(getEnhancedRuleBuilderMap(filteredRuleConfigs));
        result.putAll(getMissedDefaultRuleBuilderMap(result.values()));
        return result;
    }
    
    private static Collection<RuleConfiguration> filterEmptyRuleConfigurations(final Collection<RuleConfiguration> ruleConfigs) {
        return ruleConfigs.stream().filter(each -> !isRuleConfigurationEmpty(each)).collect(Collectors.toList());
    }
    
    /**
     * 满足 {@code !(ruleConfig instanceof DatabaseRuleConfiguration)}时返回 {@code false}.
     *
     * @param ruleConfig 规则配置
     * @return 条件满足时返回 true
     */
    @SuppressWarnings("unchecked")
    private static boolean isRuleConfigurationEmpty(final RuleConfiguration ruleConfig) {
        if (!(ruleConfig instanceof DatabaseRuleConfiguration)) {
            return false;
        }
        return TypedSPILoader.findService(DatabaseRuleConfigurationEmptyChecker.class, ruleConfig.getClass())
                .map(checker -> checker.isEmpty((DatabaseRuleConfiguration) ruleConfig)).orElse(false);
    }
    
    /**
     * 取得分布式规则构建器映射.
     *
     * @param ruleConfigs 规则配置集合
     * @return 分布式规则构建器映射
     */
    @SuppressWarnings("rawtypes")
    private static Map<RuleConfiguration, DatabaseRuleBuilder> getDistributedRuleBuilderMap(final Collection<RuleConfiguration> ruleConfigs) {
        Collection<RuleConfiguration> distributedRuleConfigs = ruleConfigs.stream().filter(each -> isAssignableFrom(each, DistributedRuleConfiguration.class)).collect(Collectors.toList());
        return OrderedSPILoader.getServices(DatabaseRuleBuilder.class, distributedRuleConfigs, Comparator.reverseOrder());
    }
    
    /**
     * 上层入口见 {@link #getRuleBuilderMap}.
     *
     * @param ruleConfigs 规则配置集合
     * @return 按键组织的结果映射
     */
    @SuppressWarnings("rawtypes")
    private static Map<RuleConfiguration, DatabaseRuleBuilder> getEnhancedRuleBuilderMap(final Collection<RuleConfiguration> ruleConfigs) {
        Collection<RuleConfiguration> enhancedRuleConfigs = ruleConfigs.stream().filter(each -> isAssignableFrom(each, EnhancedRuleConfiguration.class)).collect(Collectors.toList());
        return OrderedSPILoader.getServices(DatabaseRuleBuilder.class, enhancedRuleConfigs);
    }
    
    /**
     * 由 {@link #getDistributedRuleBuilderMap} 和 {@link #getEnhancedRuleBuilderMap} 复用该处理步骤.
     *
     * @param ruleConfig 规则配置
     * @param ruleConfigClass 规则配置类
     * @return 条件满足时返回 true
     */
    private static boolean isAssignableFrom(final RuleConfiguration ruleConfig, final Class<? extends RuleConfiguration> ruleConfigClass) {
        return Arrays.stream(ruleConfig.getClass().getInterfaces()).anyMatch(ruleConfigClass::isAssignableFrom);
    }
    
    /**
     * 上层入口见 {@link #getRuleBuilderMap}.
     *
     * @param configuredBuilders configured builders
     * @return 结果
     */
    @SuppressWarnings("rawtypes")
    private static Map<RuleConfiguration, DatabaseRuleBuilder> getMissedDefaultRuleBuilderMap(final Collection<DatabaseRuleBuilder> configuredBuilders) {
        Map<DatabaseRuleBuilder, DefaultDatabaseRuleConfigurationBuilder> defaultBuilders =
                OrderedSPILoader.getServices(DefaultDatabaseRuleConfigurationBuilder.class, getMissedDefaultRuleBuilders(configuredBuilders));
        Map<RuleConfiguration, DatabaseRuleBuilder> result = new LinkedHashMap<>(defaultBuilders.size(), 1F);
        // TODO consider about order for new put items
        for (Entry<DatabaseRuleBuilder, DefaultDatabaseRuleConfigurationBuilder> entry : defaultBuilders.entrySet()) {
            RuleConfiguration ruleConfig = entry.getValue().build();
            RuleConfigurationValidator.validate(ruleConfig);
            result.put(ruleConfig, entry.getKey());
        }
        return result;
    }
    
    /**
     * 上层入口见 {@link #getMissedDefaultRuleBuilderMap}.
     *
     * @param configuredBuilders configured builders
     * @return 结果集合，元素类型为 {@code DatabaseRuleBuilder}
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Collection<DatabaseRuleBuilder> getMissedDefaultRuleBuilders(final Collection<DatabaseRuleBuilder> configuredBuilders) {
        Collection<Class<DatabaseRuleBuilder>> configuredBuilderClasses = configuredBuilders.stream().map(each -> (Class<DatabaseRuleBuilder>) each.getClass()).collect(Collectors.toSet());
        return OrderedSPILoader.getServices(DatabaseRuleBuilder.class).stream().filter(each -> !configuredBuilderClasses.contains(each.getClass())).collect(Collectors.toList());
    }
}
