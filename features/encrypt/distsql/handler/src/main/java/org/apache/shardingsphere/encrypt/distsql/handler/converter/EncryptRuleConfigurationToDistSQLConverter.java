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

package org.apache.shardingsphere.encrypt.distsql.handler.converter;

import org.apache.shardingsphere.distsql.handler.constant.DistSQLConstants;
import org.apache.shardingsphere.distsql.handler.executor.configuration.convert.AlgorithmDistSQLConverter;
import org.apache.shardingsphere.distsql.handler.executor.configuration.convert.spi.RuleConfigurationToDistSQLConverter;
import org.apache.shardingsphere.encrypt.config.EncryptRuleConfiguration;
import org.apache.shardingsphere.encrypt.config.rule.EncryptColumnItemRuleConfiguration;
import org.apache.shardingsphere.encrypt.config.rule.EncryptColumnRuleConfiguration;
import org.apache.shardingsphere.encrypt.config.rule.EncryptTableRuleConfiguration;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 通过 {@link RuleConfigurationToDistSQLConverter} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code EncryptRuleConfiguration.class}。
 * Encrypt rule configuration to DistSQL converter.
 */
public final class EncryptRuleConfigurationToDistSQLConverter implements RuleConfigurationToDistSQLConverter<EncryptRuleConfiguration> {
    
    /**
     * 此方法实现 {@link RuleConfigurationToDistSQLConverter#convert} 定义的契约.
     */
    @Override
    public String convert(final EncryptRuleConfiguration ruleConfig) {
        return ruleConfig.getTables().isEmpty() ? "" : EncryptConvertDistSQLConstants.CREATE_ENCRYPT_RULE + convertEncryptTables(ruleConfig) + DistSQLConstants.SEMI;
    }
    
    /**
     * 转换加密表集合.
     *
     * @param ruleConfig 规则配置
     * @return {@code String} 类型的结果
     */
    private String convertEncryptTables(final EncryptRuleConfiguration ruleConfig) {
        return ruleConfig.getTables().stream().map(each -> convertEncryptTable(ruleConfig, each)).collect(Collectors.joining(DistSQLConstants.COMMA + System.lineSeparator()));
    }
    
    /**
     * 转换加密表.
     *
     * @param ruleConfig 规则配置
     * @param tableRuleConfig 表规则配置
     * @return {@code String} 类型的结果
     */
    private String convertEncryptTable(final EncryptRuleConfiguration ruleConfig, final EncryptTableRuleConfiguration tableRuleConfig) {
        return String.format(EncryptConvertDistSQLConstants.ENCRYPT_TABLE, tableRuleConfig.getName(), convertEncryptColumns(tableRuleConfig.getColumns(), ruleConfig.getEncryptors()));
    }
    
    /**
     * 转换加密各列.
     *
     * @param columnRuleConfigs 列规则配置集合
     * @param encryptors encryptors
     * @return {@code String} 类型的结果
     */
    private String convertEncryptColumns(final Collection<EncryptColumnRuleConfiguration> columnRuleConfigs, final Map<String, AlgorithmConfiguration> encryptors) {
        return columnRuleConfigs.stream().map(each -> convertEncryptColumn(each, encryptors)).collect(Collectors.joining(DistSQLConstants.COMMA + System.lineSeparator()));
    }
    
    /**
     * 转换加密列.
     *
     * @param columnRuleConfig 列规则配置
     * @param encryptors encryptors
     * @return {@code String} 类型的结果
     */
    private String convertEncryptColumn(final EncryptColumnRuleConfiguration columnRuleConfig, final Map<String, AlgorithmConfiguration> encryptors) {
        return String.format(EncryptConvertDistSQLConstants.ENCRYPT_COLUMN, columnRuleConfig.getName(), convertColumns(columnRuleConfig), convertEncryptAlgorithms(columnRuleConfig, encryptors));
    }
    
    /**
     * 转换各列.
     *
     * @param columnRuleConfig 列规则配置
     * @return {@code String} 类型的结果
     */
    private String convertColumns(final EncryptColumnRuleConfiguration columnRuleConfig) {
        StringBuilder result = new StringBuilder();
        result.append(String.format(EncryptConvertDistSQLConstants.CIPHER, columnRuleConfig.getCipher().getName()));
        columnRuleConfig.getAssistedQuery()
                .ifPresent(optional -> result.append(DistSQLConstants.COMMA).append(' ').append(String.format(EncryptConvertDistSQLConstants.ASSISTED_QUERY_COLUMN, optional.getName())));
        columnRuleConfig.getLikeQuery()
                .ifPresent(optional -> result.append(DistSQLConstants.COMMA).append(' ').append(String.format(EncryptConvertDistSQLConstants.LIKE_QUERY_COLUMN, optional.getName())));
        return result.toString();
    }
    
    /**
     * 转换加密算法集合.
     *
     * @param columnRuleConfig 列规则配置
     * @param encryptors encryptors
     * @return {@code String} 类型的结果
     */
    private String convertEncryptAlgorithms(final EncryptColumnRuleConfiguration columnRuleConfig, final Map<String, AlgorithmConfiguration> encryptors) {
        StringBuilder result = new StringBuilder();
        result.append(String.format(EncryptConvertDistSQLConstants.ENCRYPT_ALGORITHM, AlgorithmDistSQLConverter.getAlgorithmType(encryptors.get(columnRuleConfig.getCipher().getEncryptorName()))));
        columnRuleConfig.getAssistedQuery().map(EncryptColumnItemRuleConfiguration::getEncryptorName).ifPresent(optional -> result.append(DistSQLConstants.COMMA).append(' ')
                .append(String.format(EncryptConvertDistSQLConstants.ASSISTED_QUERY_ALGORITHM, AlgorithmDistSQLConverter.getAlgorithmType(encryptors.get(optional)))));
        columnRuleConfig.getLikeQuery().map(EncryptColumnItemRuleConfiguration::getEncryptorName).ifPresent(optional -> result.append(DistSQLConstants.COMMA).append(' ')
                .append(String.format(EncryptConvertDistSQLConstants.LIKE_QUERY_ALGORITHM, AlgorithmDistSQLConverter.getAlgorithmType(encryptors.get(optional)))));
        return result.toString();
    }
    
    /**
     * 此实现的类型标识为 {@code EncryptRuleConfiguration.class}.
     *
     * @see RuleConfigurationToDistSQLConverter#getType
     */
    @Override
    public Class<EncryptRuleConfiguration> getType() {
        return EncryptRuleConfiguration.class;
    }
}
