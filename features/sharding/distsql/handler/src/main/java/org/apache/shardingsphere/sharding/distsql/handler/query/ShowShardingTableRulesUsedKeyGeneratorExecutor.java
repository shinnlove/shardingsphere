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
import org.apache.shardingsphere.infra.config.keygen.impl.ColumnKeyGenerateStrategiesRuleConfiguration;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.sharding.distsql.statement.ShowShardingTableRulesUsedKeyGeneratorStatement;
import org.apache.shardingsphere.sharding.rule.ShardingRule;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;

/**
 * 执行与 {@link ShowShardingTableRulesUsedKeyGeneratorStatement} 对应的 DistSQL 查询操作。通过 {@link DistSQLQueryExecutor} 的 SPI 描述文件注册。
 * Show sharding table rules used key generator executor.
 */
@Setter
public final class ShowShardingTableRulesUsedKeyGeneratorExecutor implements DistSQLQueryExecutor<ShowShardingTableRulesUsedKeyGeneratorStatement>, DistSQLExecutorRuleAware<ShardingRule> {
    
    private ShardingRule rule;
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @see DistSQLQueryExecutor#getColumnNames
     */
    @Override
    public Collection<String> getColumnNames(final ShowShardingTableRulesUsedKeyGeneratorStatement sqlStatement) {
        return Arrays.asList("type", "name");
    }
    
    /**
     * 满足 {@code !sqlStatement.getKeyGeneratorName().isPresent()}时返回 {@code Collections.emptyList()}.
     *
     * @see DistSQLQueryExecutor#getRows
     */
    @Override
    public Collection<LocalDataQueryResultRow> getRows(final ShowShardingTableRulesUsedKeyGeneratorStatement sqlStatement, final ContextManager contextManager) {
        if (!sqlStatement.getKeyGeneratorName().isPresent()) {
            return Collections.emptyList();
        }
        Collection<LocalDataQueryResultRow> result = new LinkedList<>();
        rule.getConfiguration().getTables().forEach(each -> {
            if (isMatchedKeyGenerator(each.getLogicTable(), sqlStatement.getKeyGeneratorName().get())) {
                result.add(new LocalDataQueryResultRow("table", each.getLogicTable()));
            }
        });
        rule.getConfiguration().getAutoTables().forEach(each -> {
            if (isMatchedKeyGenerator(each.getLogicTable(), sqlStatement.getKeyGeneratorName().get())) {
                result.add(new LocalDataQueryResultRow("auto_table", each.getLogicTable()));
            }
        });
        return result;
    }
    
    private boolean isMatchedKeyGenerator(final String logicTable, final String keyGeneratorName) {
        return rule.getConfiguration().getKeyGenerateStrategies().values().stream().filter(ColumnKeyGenerateStrategiesRuleConfiguration.class::isInstance)
                .map(ColumnKeyGenerateStrategiesRuleConfiguration.class::cast)
                .anyMatch(each -> logicTable.equalsIgnoreCase(each.getLogicTable()) && keyGeneratorName.equals(each.getKeyGeneratorName()));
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
     * 此实现的类型标识为 {@code ShowShardingTableRulesUsedKeyGeneratorStatement.class}.
     *
     * @see DistSQLQueryExecutor#getType
     */
    @Override
    public Class<ShowShardingTableRulesUsedKeyGeneratorStatement> getType() {
        return ShowShardingTableRulesUsedKeyGeneratorStatement.class;
    }
}
