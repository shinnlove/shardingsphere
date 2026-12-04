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

package org.apache.shardingsphere.transaction.distsql.handler.update;

import org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.global.GlobalRuleDefinitionExecutor;
import org.apache.shardingsphere.transaction.config.TransactionRuleConfiguration;
import org.apache.shardingsphere.transaction.distsql.statement.updatable.AlterTransactionRuleStatement;
import org.apache.shardingsphere.transaction.rule.TransactionRule;

/**
 * 执行与 {@link AlterTransactionRuleStatement} 对应的 DistSQL 更新操作。通过 {@link GlobalRuleDefinitionExecutor} 的 SPI 描述文件注册。
 * Alter transaction rule executor.
 */
public final class AlterTransactionRuleExecutor implements GlobalRuleDefinitionExecutor<AlterTransactionRuleStatement, TransactionRule> {
    
    /**
     * 创建 {@link TransactionRuleConfiguration} 作为返回值.
     *
     * @see GlobalRuleDefinitionExecutor#buildToBeAlteredRuleConfiguration
     */
    @Override
    public TransactionRuleConfiguration buildToBeAlteredRuleConfiguration(final AlterTransactionRuleStatement sqlStatement) {
        return new TransactionRuleConfiguration(sqlStatement.getDefaultType(), sqlStatement.getProvider().getProviderType(), sqlStatement.getProvider().getProps());
    }
    
    /**
     * 此实现保留空方法体，调用后直接返回.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#setRule
     */
    @Override
    public void setRule(final TransactionRule rule) {
    }
    
    /**
     * 适用的规则类型为 {@code TransactionRule.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<TransactionRule> getRuleClass() {
        return TransactionRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code AlterTransactionRuleStatement.class}.
     *
     * @see GlobalRuleDefinitionExecutor#getType
     */
    @Override
    public Class<AlterTransactionRuleStatement> getType() {
        return AlterTransactionRuleStatement.class;
    }
}
