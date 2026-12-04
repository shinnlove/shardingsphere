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

package org.apache.shardingsphere.readwritesplitting.distsql.handler.converter;

import com.google.common.base.Strings;
import org.apache.shardingsphere.distsql.handler.constant.DistSQLConstants;
import org.apache.shardingsphere.distsql.handler.executor.configuration.convert.AlgorithmDistSQLConverter;
import org.apache.shardingsphere.distsql.handler.executor.configuration.convert.spi.RuleConfigurationToDistSQLConverter;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.readwritesplitting.config.ReadwriteSplittingRuleConfiguration;
import org.apache.shardingsphere.readwritesplitting.config.rule.ReadwriteSplittingDataSourceGroupRuleConfiguration;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 通过 {@link RuleConfigurationToDistSQLConverter} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code ReadwriteSplittingRuleConfiguration.class}。
 * Readwrite-splitting rule configuration to DistSQL converter.
 */
public final class ReadwriteSplittingRuleConfigurationToDistSQLConverter implements RuleConfigurationToDistSQLConverter<ReadwriteSplittingRuleConfiguration> {
    
    /**
     * 此方法实现 {@link RuleConfigurationToDistSQLConverter#convert} 定义的契约.
     */
    @Override
    public String convert(final ReadwriteSplittingRuleConfiguration ruleConfig) {
        return ruleConfig.getDataSourceGroups().isEmpty()
                ? ""
                : ReadwriteSplittingConvertDistSQLConstants.CREATE_READWRITE_SPLITTING_RULE + convertReadWriteSplittingRules(ruleConfig) + DistSQLConstants.SEMI;
    }
    
    private String convertReadWriteSplittingRules(final ReadwriteSplittingRuleConfiguration ruleConfig) {
        return ruleConfig.getDataSourceGroups().stream().map(each -> convertReadWriteSplittingRule(each, ruleConfig.getLoadBalancers())).collect(Collectors.joining(DistSQLConstants.COMMA));
    }
    
    /**
     * 上层入口见 {@link #convertReadWriteSplittingRules}.
     *
     * @param dataSourceGroupRuleConfig 数据源分组规则配置
     * @param loadBalancers load balancers
     * @return {@code String} 类型的结果
     */
    private String convertReadWriteSplittingRule(final ReadwriteSplittingDataSourceGroupRuleConfiguration dataSourceGroupRuleConfig, final Map<String, AlgorithmConfiguration> loadBalancers) {
        String readDataSourceNames = convertReadDataSourceNames(dataSourceGroupRuleConfig.getReadDataSourceNames());
        String transactionalReadQueryStrategy = dataSourceGroupRuleConfig.getTransactionalReadQueryStrategy().name();
        String loadBalancerType = convertLoadBalancerType(loadBalancers.get(dataSourceGroupRuleConfig.getLoadBalancerName()));
        return String.format(ReadwriteSplittingConvertDistSQLConstants.READWRITE_SPLITTING_RULE,
                dataSourceGroupRuleConfig.getName(), dataSourceGroupRuleConfig.getWriteDataSourceName(), readDataSourceNames, transactionalReadQueryStrategy, loadBalancerType);
    }
    
    private String convertReadDataSourceNames(final Collection<String> readDataSourceNames) {
        return readDataSourceNames.stream().map(each -> String.format(ReadwriteSplittingConvertDistSQLConstants.READ_DATA_SOURCE, each)).collect(Collectors.joining(DistSQLConstants.COMMA));
    }
    
    /**
     * 上层入口见 {@link #convertReadWriteSplittingRule}.
     *
     * @param algorithmConfig 算法配置
     * @return {@code String} 类型的结果
     */
    private String convertLoadBalancerType(final AlgorithmConfiguration algorithmConfig) {
        String loadBalancerType = AlgorithmDistSQLConverter.getAlgorithmType(algorithmConfig);
        return Strings.isNullOrEmpty(loadBalancerType) ? "" : DistSQLConstants.COMMA + System.lineSeparator() + loadBalancerType;
    }
    
    /**
     * 此实现的类型标识为 {@code ReadwriteSplittingRuleConfiguration.class}.
     *
     * @see RuleConfigurationToDistSQLConverter#getType
     */
    @Override
    public Class<ReadwriteSplittingRuleConfiguration> getType() {
        return ReadwriteSplittingRuleConfiguration.class;
    }
}
