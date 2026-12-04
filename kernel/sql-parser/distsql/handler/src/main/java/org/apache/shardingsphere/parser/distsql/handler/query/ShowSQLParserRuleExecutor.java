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

package org.apache.shardingsphere.parser.distsql.handler.query;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware;
import org.apache.shardingsphere.distsql.handler.executor.spi.query.DistSQLQueryExecutor;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.parser.config.SQLParserRuleConfiguration;
import org.apache.shardingsphere.parser.distsql.statement.queryable.ShowSQLParserRuleStatement;
import org.apache.shardingsphere.parser.rule.SQLParserRule;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * 执行与 {@link ShowSQLParserRuleStatement} 对应的 DistSQL 查询操作。通过 {@link DistSQLQueryExecutor} 的 SPI 描述文件注册。
 * Show SQL parser rule executor.
 */
@Setter
public final class ShowSQLParserRuleExecutor implements DistSQLQueryExecutor<ShowSQLParserRuleStatement>, DistSQLExecutorRuleAware<SQLParserRule> {
    
    private SQLParserRule rule;
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @see DistSQLQueryExecutor#getColumnNames
     */
    @Override
    public Collection<String> getColumnNames(final ShowSQLParserRuleStatement sqlStatement) {
        return Arrays.asList("parse_tree_cache", "sql_statement_cache");
    }
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取.
     *
     * @see DistSQLQueryExecutor#getRows
     */
    @Override
    public Collection<LocalDataQueryResultRow> getRows(final ShowSQLParserRuleStatement sqlStatement, final ContextManager contextManager) {
        SQLParserRuleConfiguration ruleConfig = rule.getConfiguration();
        return Collections.singleton(new LocalDataQueryResultRow(String.valueOf(ruleConfig.getParseTreeCache()), String.valueOf(ruleConfig.getSqlStatementCache())));
    }
    
    /**
     * 适用的规则类型为 {@code SQLParserRule.class}.
     *
     * @see DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<SQLParserRule> getRuleClass() {
        return SQLParserRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code ShowSQLParserRuleStatement.class}.
     *
     * @see DistSQLQueryExecutor#getType
     */
    @Override
    public Class<ShowSQLParserRuleStatement> getType() {
        return ShowSQLParserRuleStatement.class;
    }
}
