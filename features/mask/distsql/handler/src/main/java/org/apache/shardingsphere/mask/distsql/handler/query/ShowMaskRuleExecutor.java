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

package org.apache.shardingsphere.mask.distsql.handler.query;

import lombok.Setter;
import org.apache.shardingsphere.distsql.handler.executor.aware.DistSQLExecutorRuleAware;
import org.apache.shardingsphere.distsql.handler.executor.spi.query.DistSQLQueryExecutor;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.infra.merge.result.impl.local.LocalDataQueryResultRow;
import org.apache.shardingsphere.mask.config.rule.MaskTableRuleConfiguration;
import org.apache.shardingsphere.mask.distsql.statement.ShowMaskRulesStatement;
import org.apache.shardingsphere.mask.rule.MaskRule;
import org.apache.shardingsphere.mode.manager.ContextManager;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 执行与 {@link ShowMaskRulesStatement} 对应的 DistSQL 查询操作。通过 {@link DistSQLQueryExecutor} 的 SPI 描述文件注册。
 * Show mask rule executor.
 */
@Setter
public final class ShowMaskRuleExecutor implements DistSQLQueryExecutor<ShowMaskRulesStatement>, DistSQLExecutorRuleAware<MaskRule> {
    
    private MaskRule rule;
    
    /**
     * 取得当前对象提供的列名集合.
     *
     * @see DistSQLQueryExecutor#getColumnNames
     */
    @Override
    public Collection<String> getColumnNames(final ShowMaskRulesStatement sqlStatement) {
        return Arrays.asList("table", "column", "algorithm_type", "algorithm_props");
    }
    
    /**
     * 组装查询输出的数据行，供调用方按结果列读取.
     *
     * @see DistSQLQueryExecutor#getRows
     */
    @Override
    public Collection<LocalDataQueryResultRow> getRows(final ShowMaskRulesStatement sqlStatement, final ContextManager contextManager) {
        return rule.getConfiguration().getTables().stream().filter(each -> null == sqlStatement.getTableName() || each.getName().equalsIgnoreCase(sqlStatement.getTableName()))
                .map(each -> buildColumnData(each, rule.getConfiguration().getMaskAlgorithms())).flatMap(Collection::stream).collect(Collectors.toList());
    }
    
    /**
     * 构建列数据.构造过程使用 {@link LocalDataQueryResultRow}.
     *
     * @param tableRuleConfig 表规则配置
     * @param maskAlgorithmConfigs mask algorithm configs
     * @return 结果
     */
    private Collection<LocalDataQueryResultRow> buildColumnData(final MaskTableRuleConfiguration tableRuleConfig, final Map<String, AlgorithmConfiguration> maskAlgorithmConfigs) {
        Collection<LocalDataQueryResultRow> result = new LinkedList<>();
        tableRuleConfig.getColumns().forEach(each -> {
            AlgorithmConfiguration maskAlgorithmConfig = maskAlgorithmConfigs.get(each.getMaskAlgorithm());
            result.add(new LocalDataQueryResultRow(tableRuleConfig.getName(), each.getLogicColumn(), maskAlgorithmConfig.getType(), maskAlgorithmConfig.getProps()));
        });
        return result;
    }
    
    /**
     * 适用的规则类型为 {@code MaskRule.class}.
     *
     * @see DistSQLExecutorRuleAware#getRuleClass
     */
    @Override
    public Class<MaskRule> getRuleClass() {
        return MaskRule.class;
    }
    
    /**
     * 此实现的类型标识为 {@code ShowMaskRulesStatement.class}.
     *
     * @see DistSQLQueryExecutor#getType
     */
    @Override
    public Class<ShowMaskRulesStatement> getType() {
        return ShowMaskRulesStatement.class;
    }
}
