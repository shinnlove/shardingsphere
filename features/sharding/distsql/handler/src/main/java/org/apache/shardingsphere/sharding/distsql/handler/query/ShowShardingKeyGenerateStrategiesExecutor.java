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

package org.apache.shardingsphere.sharding.distsql.handler.query;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware;
import org.apache.shardingsphere.distsql.handler.executor.spi.query.DistSQLQueryExecutor;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.infra.config.keygen.KeyGenerateStrategiesConfiguration;
import org.apache.shardingsphere.infra.config.keygen.impl.ColumnKeyGenerateStrategiesRuleConfiguration;
import org.apache.shardingsphere.infra.config.keygen.impl.SequenceKeyGenerateStrategiesRuleConfiguration;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingKeyGenerateStrategiesStatement;
import org.apache.shardingsphere.sharding.rule.ShardingRule;

import java.util.Arrays;
import java.util.Collection;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 执行与 {@link ShowShardingKeyGenerateStrategiesStatement} 对应的 DistSQL 查询操作。通过 {@link DistSQLQueryExecutor} 的 SPI 描述文件注册。
 * Show sharding key generate strategies executor.
 */
@Setter
public final class ShowShardingKeyGenerateStrategiesExecutor
        implements
            DistSQLQueryExecutor<ShowShardingKeyGenerateStrategiesStatement>,
            DistSQLExecutorRuleAware<ShardingRule> {
    
    private ShardingRule rule;
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @see DistSQLQueryExecutor#getColumnNames
     */
    @Override
    public Collection<String> getColumnNames(final ShowShardingKeyGenerateStrategiesStatement sqlStatement) {
        return Arrays.asList("name", "type", "table", "column", "sequence", "generator_name", "generator_type", "generator_props");
    }
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取.
     *
     * @see DistSQLQueryExecutor#getRows
     */
    @Override
    public Collection<LocalDataQueryResultRow> getRows(final ShowShardingKeyGenerateStrategiesStatement sqlStatement, final ContextManager contextManager) {
        return rule.getConfiguration().getKeyGenerateStrategies().entrySet().stream()
                .filter(entry -> !sqlStatement.getName().isPresent() || sqlStatement.getName().get().equalsIgnoreCase(entry.getKey()))
                .map(entry -> createRow(entry.getKey(), entry.getValue())).collect(Collectors.toList());
    }
    
    /**
     * 创建行.
     *
     * @param name 名称
     * @param ruleConfig 规则配置
     * @return {@code LocalDataQueryResultRow} 类型的结果
     */
    private LocalDataQueryResultRow createRow(final String name, final KeyGenerateStrategiesConfiguration ruleConfig) {
        return ruleConfig instanceof ColumnKeyGenerateStrategiesRuleConfiguration
                ? createColumnRow(name, (ColumnKeyGenerateStrategiesRuleConfiguration) ruleConfig)
                : createSequenceRow(name, (SequenceKeyGenerateStrategiesRuleConfiguration) ruleConfig);
    }
    
    /**
     * 创建列行.构造过程使用 {@link LocalDataQueryResultRow}.
     *
     * @param name 名称
     * @param ruleConfig 规则配置
     * @return {@code LocalDataQueryResultRow} 类型的结果
     */
    private LocalDataQueryResultRow createColumnRow(final String name, final ColumnKeyGenerateStrategiesRuleConfiguration ruleConfig) {
        AlgorithmConfiguration algorithmConfig = getAlgorithmConfiguration(ruleConfig.getKeyGeneratorName());
        return new LocalDataQueryResultRow(name, ruleConfig.getKeyGenerateType(), ruleConfig.getLogicTable(), ruleConfig.getKeyGenerateColumn(), "",
                ruleConfig.getKeyGeneratorName(), getAlgorithmType(algorithmConfig), getAlgorithmProps(algorithmConfig));
    }
    
    /**
     * 创建序列行.构造过程使用 {@link LocalDataQueryResultRow}.
     *
     * @param name 名称
     * @param ruleConfig 规则配置
     * @return {@code LocalDataQueryResultRow} 类型的结果
     */
    private LocalDataQueryResultRow createSequenceRow(final String name, final SequenceKeyGenerateStrategiesRuleConfiguration ruleConfig) {
        AlgorithmConfiguration algorithmConfig = getAlgorithmConfiguration(ruleConfig.getKeyGeneratorName());
        return new LocalDataQueryResultRow(name, ruleConfig.getKeyGenerateType(), "", "", ruleConfig.getKeyGenerateSequence(),
                ruleConfig.getKeyGeneratorName(), getAlgorithmType(algorithmConfig), getAlgorithmProps(algorithmConfig));
    }
    
    /**
     * 取得算法配置.
     *
     * @param keyGeneratorName 主键生成器名称
     * @return 算法配置
     */
    private AlgorithmConfiguration getAlgorithmConfiguration(final String keyGeneratorName) {
        return rule.getConfiguration().getKeyGenerators().get(keyGeneratorName);
    }
    
    /**
     * 取得算法类型.
     *
     * @param algorithmConfig 算法配置
     * @return 算法类型
     */
    private String getAlgorithmType(final AlgorithmConfiguration algorithmConfig) {
        return null == algorithmConfig ? "" : algorithmConfig.getType();
    }
    
    /**
     * 由 {@link #createColumnRow} 和 {@link #createSequenceRow} 复用该处理步骤.
     *
     * @param algorithmConfig 算法配置
     * @return 配置属性
     */
    private Properties getAlgorithmProps(final AlgorithmConfiguration algorithmConfig) {
        return null == algorithmConfig ? new Properties() : algorithmConfig.getProps();
    }
    
    /**
     * 适用的规则类型为 {@code ShardingRule.class}.
     *
     * @see DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<ShardingRule> getRuleClass() {
        return ShardingRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code ShowShardingKeyGenerateStrategiesStatement.class}.
     *
     * @see DistSQLQueryExecutor#getType
     */
    @Override
    public Class<ShowShardingKeyGenerateStrategiesStatement> getType() {
        return ShowShardingKeyGenerateStrategiesStatement.class;
    }
}
