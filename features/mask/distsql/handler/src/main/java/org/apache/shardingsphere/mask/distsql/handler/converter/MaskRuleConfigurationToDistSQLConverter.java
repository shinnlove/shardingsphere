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

package org.apache.shardingsphere.mask.distsql.handler.converter;

import org.apache.shardingsphere.distsql.handler.constant.DistSQLConstants;
import org.apache.shardingsphere.distsql.handler.executor.configuration.convert.AlgorithmDistSQLConverter;
import org.apache.shardingsphere.distsql.handler.executor.configuration.convert.spi.RuleConfigurationToDistSQLConverter;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.mask.config.MaskRuleConfiguration;
import org.apache.shardingsphere.mask.config.rule.MaskColumnRuleConfiguration;
import org.apache.shardingsphere.mask.config.rule.MaskTableRuleConfiguration;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 通过 {@link RuleConfigurationToDistSQLConverter} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code MaskRuleConfiguration.class}。
 * Mask rule configuration to DistSQL converter.
 */
public final class MaskRuleConfigurationToDistSQLConverter implements RuleConfigurationToDistSQLConverter<MaskRuleConfiguration> {
    
    /**
     * 此方法实现 {@link RuleConfigurationToDistSQLConverter#convert} 定义的契约.
     */
    @Override
    public String convert(final MaskRuleConfiguration ruleConfig) {
        return ruleConfig.getTables().isEmpty() ? "" : MaskConvertDistSQLConstants.CREATE_MASK_RULE + convertMaskTables(ruleConfig) + DistSQLConstants.SEMI;
    }
    
    /**
     * 转换脱敏表集合.
     *
     * @param ruleConfig 规则配置
     * @return {@code String} 类型的结果
     */
    private String convertMaskTables(final MaskRuleConfiguration ruleConfig) {
        return ruleConfig.getTables().stream().map(each -> convertMaskTable(each, ruleConfig.getMaskAlgorithms())).collect(Collectors.joining(DistSQLConstants.COMMA + System.lineSeparator()));
    }
    
    /**
     * 转换脱敏表.
     *
     * @param tableRuleConfig 表规则配置
     * @param maskAlgorithms 脱敏算法集合
     * @return {@code String} 类型的结果
     */
    private String convertMaskTable(final MaskTableRuleConfiguration tableRuleConfig, final Map<String, AlgorithmConfiguration> maskAlgorithms) {
        return String.format(MaskConvertDistSQLConstants.MASK_TABLE, tableRuleConfig.getName(), convertMaskColumns(tableRuleConfig.getColumns(), maskAlgorithms));
    }
    
    /**
     * 转换脱敏各列.
     *
     * @param columnRuleConfigs 列规则配置集合
     * @param maskAlgorithms 脱敏算法集合
     * @return {@code String} 类型的结果
     */
    private String convertMaskColumns(final Collection<MaskColumnRuleConfiguration> columnRuleConfigs, final Map<String, AlgorithmConfiguration> maskAlgorithms) {
        return columnRuleConfigs.stream().map(each -> convertMaskColumn(each, maskAlgorithms)).collect(Collectors.joining(DistSQLConstants.COMMA + System.lineSeparator()));
    }
    
    /**
     * 转换脱敏列.
     *
     * @param columnRuleConfig 列规则配置
     * @param maskAlgorithms 脱敏算法集合
     * @return {@code String} 类型的结果
     */
    private String convertMaskColumn(final MaskColumnRuleConfiguration columnRuleConfig, final Map<String, AlgorithmConfiguration> maskAlgorithms) {
        return String.format(MaskConvertDistSQLConstants.MASK_COLUMN,
                columnRuleConfig.getLogicColumn(), AlgorithmDistSQLConverter.getAlgorithmType(maskAlgorithms.get(columnRuleConfig.getMaskAlgorithm())));
    }
    
    /**
     * 此实现的类型标识为 {@code MaskRuleConfiguration.class}.
     *
     * @see RuleConfigurationToDistSQLConverter#getType
     */
    @Override
    public Class<MaskRuleConfiguration> getType() {
        return MaskRuleConfiguration.class;
    }
}
