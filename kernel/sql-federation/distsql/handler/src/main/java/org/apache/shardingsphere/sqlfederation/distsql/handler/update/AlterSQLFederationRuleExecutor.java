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

package org.apache.shardingsphere.sqlfederation.distsql.handler.update;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.spi.update.rule.global.GlobalRuleDefinitionExecutor;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationCacheOption;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationRuleConfiguration;
import org.apache.shardingsphere.sqlfederation.distsql.segment.CacheOptionSegment;
import org.apache.shardingsphere.sqlfederation.distsql.statement.updatable.AlterSQLFederationRuleStatement;
import org.apache.shardingsphere.sqlfederation.rule.SQLFederationRule;

/**
 * 执行与 {@link AlterSQLFederationRuleStatement} 对应的 DistSQL 更新操作。通过 {@link GlobalRuleDefinitionExecutor} 的 SPI 描述文件注册。
 * Alter SQL federation rule executor.
 */
@Setter
public final class AlterSQLFederationRuleExecutor implements GlobalRuleDefinitionExecutor<AlterSQLFederationRuleStatement, SQLFederationRule> {
    
    private SQLFederationRule rule;
    
    /**
     * 收集这条管理语句要求变更的规则配置.
     *
     * @see GlobalRuleDefinitionExecutor#buildToBeAlteredRuleConfiguration
     */
    @Override
    public SQLFederationRuleConfiguration buildToBeAlteredRuleConfiguration(final AlterSQLFederationRuleStatement sqlStatement) {
        boolean allQueryUseSQLFederation = null == sqlStatement.getAllQueryUseSQLFederation() ? rule.getConfiguration().isAllQueryUseSQLFederation() : sqlStatement.getAllQueryUseSQLFederation();
        SQLFederationCacheOption executionPlanCache = null == sqlStatement.getExecutionPlanCache()
                ? rule.getConfiguration().getExecutionPlanCache()
                : createCacheOption(rule.getConfiguration().getExecutionPlanCache(), sqlStatement.getExecutionPlanCache());
        String providerType = null == sqlStatement.getProviderType() ? rule.getConfiguration().getProviderType() : sqlStatement.getProviderType();
        return new SQLFederationRuleConfiguration(allQueryUseSQLFederation, executionPlanCache, providerType);
    }
    
    /**
     * 创建缓存选项.构造过程使用 {@link SQLFederationCacheOption}.
     *
     * @param cacheOption 缓存选项
     * @param segment 语句片段
     * @return {@code SQLFederationCacheOption} 类型的结果
     */
    private SQLFederationCacheOption createCacheOption(final SQLFederationCacheOption cacheOption, final CacheOptionSegment segment) {
        int initialCapacity = null == segment.getInitialCapacity() ? cacheOption.getInitialCapacity() : segment.getInitialCapacity();
        long maximumSize = null == segment.getMaximumSize() ? cacheOption.getMaximumSize() : segment.getMaximumSize();
        return new SQLFederationCacheOption(initialCapacity, maximumSize);
    }
    
    /**
     * 此实现的类型标识为 {@code AlterSQLFederationRuleStatement.class}.
     *
     * @see GlobalRuleDefinitionExecutor#getType
     */
    @Override
    public Class<AlterSQLFederationRuleStatement> getType() {
        return AlterSQLFederationRuleStatement.class;
    }
    
    /**
     * 适用的规则类型为 {@code SQLFederationRule.class}.
     *
     * @see org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<SQLFederationRule> getRuleClass() {
        return SQLFederationRule.class;
    }
}
