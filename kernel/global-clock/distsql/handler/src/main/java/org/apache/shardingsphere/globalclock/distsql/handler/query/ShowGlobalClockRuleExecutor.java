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

package org.apache.shardingsphere.globalclock.distsql.handler.query;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware;
import org.apache.shardingsphere.distsql.handler.executor.spi.query.DistSQLQueryExecutor;
import org.apache.shardingsphere.globalclock.config.GlobalClockRuleConfiguration;
import org.apache.shardingsphere.globalclock.distsql.statement.queryable.ShowGlobalClockRuleStatement;
import org.apache.shardingsphere.globalclock.rule.GlobalClockRule;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.mode.manager.ContextManager;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * 执行与 {@link ShowGlobalClockRuleStatement} 对应的 DistSQL 查询操作。通过 {@link DistSQLQueryExecutor} 的 SPI 描述文件注册。
 * Show global clock rule executor.
 */
@Setter
public final class ShowGlobalClockRuleExecutor implements DistSQLQueryExecutor<ShowGlobalClockRuleStatement>, DistSQLExecutorRuleAware<GlobalClockRule> {
    
    private GlobalClockRule rule;
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @see DistSQLQueryExecutor#getColumnNames
     */
    @Override
    public Collection<String> getColumnNames(final ShowGlobalClockRuleStatement sqlStatement) {
        return Arrays.asList("type", "provider", "enable", "props");
    }
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取.
     *
     * @see DistSQLQueryExecutor#getRows
     */
    @Override
    public Collection<LocalDataQueryResultRow> getRows(final ShowGlobalClockRuleStatement sqlStatement, final ContextManager contextManager) {
        GlobalClockRuleConfiguration ruleConfig = rule.getConfiguration();
        return Collections.singleton(new LocalDataQueryResultRow(ruleConfig.getType(), ruleConfig.getProvider(), ruleConfig.isEnabled(), ruleConfig.getProps()));
    }
    
    /**
     * 适用的规则类型为 {@code GlobalClockRule.class}.
     *
     * @see DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<GlobalClockRule> getRuleClass() {
        return GlobalClockRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code ShowGlobalClockRuleStatement.class}.
     *
     * @see DistSQLQueryExecutor#getType
     */
    @Override
    public Class<ShowGlobalClockRuleStatement> getType() {
        return ShowGlobalClockRuleStatement.class;
    }
}
