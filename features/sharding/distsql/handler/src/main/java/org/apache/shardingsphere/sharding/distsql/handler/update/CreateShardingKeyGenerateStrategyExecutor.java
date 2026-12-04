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

package org.apache.shardingsphere.sharding.distsql.handler.update;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.type.DatabaseRuleCreateExecutor;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.infra.algorithm.core.exception.UnregisteredAlgorithmException;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.external.sql.identifier.SQLExceptionIdentifier;
import org.apache.shardingsphere.infra.exception.kernel.metadata.rule.DuplicateRuleException;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.sharding.api.config.ShardingRuleConfiguration;
import org.apache.shardingsphere.sharding.distsql.handler.converter.ShardingKeyGenerateStrategyStatementConverter;
import org.apache.shardingsphere.sharding.distsql.segment.strategy.AbstractKeyGenerateStrategyDefinitionSegment;
import org.apache.shardingsphere.sharding.distsql.statement.CreateShardingKeyGenerateStrategyStatement;
import org.apache.shardingsphere.sharding.rule.ShardingRule;

import java.util.Collections;

/**
 * 执行与 {@link CreateShardingKeyGenerateStrategyStatement} 对应的 DistSQL 更新操作。通过 {@link org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor} 的 SPI
 * 描述文件注册。
 * Create sharding key generate strategy executor.
 */
@Setter
public final class CreateShardingKeyGenerateStrategyExecutor
        implements
            DatabaseRuleCreateExecutor<CreateShardingKeyGenerateStrategyStatement, ShardingRule, ShardingRuleConfiguration> {
    
    private ShardingSphereDatabase database;
    
    private ShardingRule rule;
    
    /**
     * 执行更新前的规则约束检查.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor#checkBeforeUpdate
     */
    @Override
    public void checkBeforeUpdate(final CreateShardingKeyGenerateStrategyStatement sqlStatement) {
        if (!sqlStatement.isIfNotExists()) {
            checkDuplicateStrategy(sqlStatement);
        }
        if (isSkipped(sqlStatement)) {
            return;
        }
        String keyGeneratorName = ShardingKeyGenerateStrategyStatementConverter.getKeyGeneratorName(sqlStatement.getName(), sqlStatement.getKeyGenerateStrategySegment());
        if (sqlStatement.getKeyGenerateStrategySegment().getAlgorithmSegment().isPresent()) {
            checkDuplicateGeneratedKeyGenerator(keyGeneratorName);
        } else if (sqlStatement.getKeyGenerateStrategySegment().getKeyGeneratorName().isPresent()) {
            checkReferencedKeyGenerator(sqlStatement.getKeyGenerateStrategySegment().getKeyGeneratorName().get());
        }
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
     *
     * @param sqlStatement 语法解析得到的语句对象
     */
    private void checkDuplicateStrategy(final CreateShardingKeyGenerateStrategyStatement sqlStatement) {
        ShardingSpherePreconditions.checkState(!getCurrentRuleConfig().getKeyGenerateStrategies().containsKey(sqlStatement.getName()),
                () -> new DuplicateRuleException("sharding key generate strategy", database.getName(), Collections.singleton(sqlStatement.getName())));
    }
    
    /**
     * 由 {@link #checkBeforeUpdate} 和 {@link #buildToBeCreatedRuleConfiguration} 复用该处理步骤.
     *
     * @param sqlStatement 语法解析得到的语句对象
     * @return 条件满足时返回 true
     */
    private boolean isSkipped(final CreateShardingKeyGenerateStrategyStatement sqlStatement) {
        return sqlStatement.isIfNotExists() && getCurrentRuleConfig().getKeyGenerateStrategies().containsKey(sqlStatement.getName());
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}.
     *
     * @param generatorName 生成器名称
     */
    private void checkDuplicateGeneratedKeyGenerator(final String generatorName) {
        ShardingSpherePreconditions.checkState(!getCurrentRuleConfig().getKeyGenerators().containsKey(generatorName),
                () -> new DuplicateRuleException("key generator", database.getName(), Collections.singleton(generatorName)));
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkContains}.
     *
     * @param keyGeneratorName 主键生成器名称
     */
    private void checkReferencedKeyGenerator(final String keyGeneratorName) {
        ShardingSpherePreconditions.checkContains(getCurrentRuleConfig().getKeyGenerators().keySet(), keyGeneratorName,
                () -> new UnregisteredAlgorithmException("Key generator", keyGeneratorName, new SQLExceptionIdentifier(database.getName())));
    }
    
    /**
     * 满足 {@code isSkipped(sqlStatement)}时返回 {@code result}.
     *
     * @see DatabaseRuleCreateExecutor#buildToBeCreatedRuleConfiguration
     */
    @Override
    public ShardingRuleConfiguration buildToBeCreatedRuleConfiguration(final CreateShardingKeyGenerateStrategyStatement sqlStatement) {
        ShardingRuleConfiguration result = new ShardingRuleConfiguration();
        if (isSkipped(sqlStatement)) {
            return result;
        }
        AbstractKeyGenerateStrategyDefinitionSegment keyGenerateStrategySegment = sqlStatement.getKeyGenerateStrategySegment();
        String keyGeneratorName = ShardingKeyGenerateStrategyStatementConverter.getKeyGeneratorName(sqlStatement.getName(), keyGenerateStrategySegment);
        result.getKeyGenerateStrategies().put(sqlStatement.getName(), ShardingKeyGenerateStrategyStatementConverter.createKeyGenerateStrategiesConfig(keyGenerateStrategySegment, keyGeneratorName));
        keyGenerateStrategySegment.getAlgorithmSegment().ifPresent(each -> result.getKeyGenerators().put(keyGeneratorName, new AlgorithmConfiguration(each.getName(), each.getProps())));
        return result;
    }
    
    /**
     * 取得当前规则配置.
     *
     * @return Java 分片规则配置
     */
    private ShardingRuleConfiguration getCurrentRuleConfig() {
        return null == rule ? new ShardingRuleConfiguration() : rule.getConfiguration();
    }
    
    /**
     * 适用的规则类型为 {@code ShardingRule.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<ShardingRule> getRuleClass() {
        return ShardingRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code CreateShardingKeyGenerateStrategyStatement.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.database.DatabaseRuleDefinitionExecutor#getType
     */
    @Override
    public Class<CreateShardingKeyGenerateStrategyStatement> getType() {
        return CreateShardingKeyGenerateStrategyStatement.class;
    }
}
