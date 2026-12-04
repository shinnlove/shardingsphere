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

package org.apache.shardingsphere.sqlfederation.distsql.handler.query;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware;
import org.apache.shardingsphere.distsql.handler.executor.spi.query.DistSQLQueryExecutor;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationRuleConfiguration;
import org.apache.shardingsphere.sqlfederation.distsql.statement.queryable.ShowSQLFederationRuleStatement;
import org.apache.shardingsphere.sqlfederation.rule.SQLFederationRule;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * 执行与 {@link ShowSQLFederationRuleStatement} 对应的 DistSQL 查询操作。通过 {@link DistSQLQueryExecutor} 的 SPI 描述文件注册。
 * Show SQL federation rule executor.
 */
@Setter
public final class ShowSQLFederationRuleExecutor implements DistSQLQueryExecutor<ShowSQLFederationRuleStatement>, DistSQLExecutorRuleAware<SQLFederationRule> {
    
    private SQLFederationRule rule;
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @see DistSQLQueryExecutor#getColumnNames
     */
    @Override
    public Collection<String> getColumnNames(final ShowSQLFederationRuleStatement sqlStatement) {
        return Arrays.asList("sql_federation_enabled", "all_query_use_sql_federation", "execution_plan_cache", "provider_type");
    }
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取.
     *
     * @see DistSQLQueryExecutor#getRows
     */
    @Override
    public Collection<LocalDataQueryResultRow> getRows(final ShowSQLFederationRuleStatement sqlStatement, final ContextManager contextManager) {
        SQLFederationRuleConfiguration ruleConfig = rule.getConfiguration();
        boolean sqlFederationEnabled = rule.isSqlFederationEnabled();
        boolean allQueryUseSQLFederation = ruleConfig.isAllQueryUseSQLFederation();
        String executionPlanCache = String.valueOf(ruleConfig.getExecutionPlanCache());
        String providerType = rule.getProvider().getType();
        return Collections.singleton(new LocalDataQueryResultRow(sqlFederationEnabled, allQueryUseSQLFederation, executionPlanCache, providerType));
    }
    
    /**
     * 适用的规则类型为 {@code SQLFederationRule.class}.
     *
     * @see DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<SQLFederationRule> getRuleClass() {
        return SQLFederationRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code ShowSQLFederationRuleStatement.class}.
     *
     * @see DistSQLQueryExecutor#getType
     */
    @Override
    public Class<ShowSQLFederationRuleStatement> getType() {
        return ShowSQLFederationRuleStatement.class;
    }
}
