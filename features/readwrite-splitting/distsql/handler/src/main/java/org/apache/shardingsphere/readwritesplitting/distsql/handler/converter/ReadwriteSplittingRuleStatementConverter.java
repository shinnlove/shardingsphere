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

package org.apache.shardingsphere.readwritesplitting.distsql.handler.converter;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.readwritesplitting.config.ReadwriteSplittingRuleConfiguration;
import org.apache.shardingsphere.readwritesplitting.config.rule.ReadwriteSplittingDataSourceGroupRuleConfiguration;
import org.apache.shardingsphere.readwritesplitting.distsql.segment.ReadwriteSplittingRuleSegment;
import org.apache.shardingsphere.readwritesplitting.transaction.TransactionalReadQueryStrategy;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Locale;
import java.util.Map;

/**
 * 从 {@link #convert} 可进入读写分离的处理逻辑。
 * Readwrite-splitting rule statement converter.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReadwriteSplittingRuleStatementConverter {
    
    /**
     * 可在本方法内定位到 {@link ReadwriteSplittingRuleConfiguration} 的构造表达式.
     * Convert readwrite-splitting rule segments to readwrite-splitting rule configuration.
     *
     * @param ruleSegments 规则片段集合 (readwrite-splitting rule segments)
     * @return readwrite-splitting rule configuration
     */
    public static ReadwriteSplittingRuleConfiguration convert(final Collection<ReadwriteSplittingRuleSegment> ruleSegments) {
        Collection<ReadwriteSplittingDataSourceGroupRuleConfiguration> dataSourceGroups = new LinkedList<>();
        Map<String, AlgorithmConfiguration> loadBalancers = new HashMap<>(ruleSegments.size(), 1F);
        for (ReadwriteSplittingRuleSegment each : ruleSegments) {
            if (null == each.getLoadBalancer()) {
                dataSourceGroups.add(createDataSourceGroupRuleConfiguration(each, null));
            } else {
                String loadBalancerName = getLoadBalancerName(each.getName(), each.getLoadBalancer().getName());
                loadBalancers.put(loadBalancerName, createLoadBalancer(each));
                dataSourceGroups.add(createDataSourceGroupRuleConfiguration(each, loadBalancerName));
            }
        }
        return new ReadwriteSplittingRuleConfiguration(dataSourceGroups, loadBalancers);
    }
    
    /**
     * 创建数据源分组规则配置.构造过程使用 {@link ReadwriteSplittingDataSourceGroupRuleConfiguration}.
     *
     * @param segment 语句片段
     * @param loadBalancerName load balancer name
     * @return {@code ReadwriteSplittingDataSourceGroupRuleConfiguration} 类型的结果
     */
    private static ReadwriteSplittingDataSourceGroupRuleConfiguration createDataSourceGroupRuleConfiguration(final ReadwriteSplittingRuleSegment segment, final String loadBalancerName) {
        return null == segment.getTransactionalReadQueryStrategy()
                ? new ReadwriteSplittingDataSourceGroupRuleConfiguration(segment.getName(), segment.getWriteDataSource(), new LinkedList<>(segment.getReadDataSources()), loadBalancerName)
                : new ReadwriteSplittingDataSourceGroupRuleConfiguration(segment.getName(), segment.getWriteDataSource(), new LinkedList<>(segment.getReadDataSources()),
                        TransactionalReadQueryStrategy.valueOf(segment.getTransactionalReadQueryStrategy().toUpperCase(Locale.ROOT)), loadBalancerName);
    }
    
    /**
     * 创建 {@link AlgorithmConfiguration} 作为返回值.
     *
     * @param ruleSegment 规则片段
     * @return {@code AlgorithmConfiguration} 类型的结果
     */
    private static AlgorithmConfiguration createLoadBalancer(final ReadwriteSplittingRuleSegment ruleSegment) {
        return new AlgorithmConfiguration(ruleSegment.getLoadBalancer().getName(), ruleSegment.getLoadBalancer().getProps());
    }
    
    /**
     * 取 {@code String.format} 的返回值作为本次调用结果.
     *
     * @param ruleName 规则名称
     * @param type 类型
     * @return {@code String} 类型的结果
     */
    private static String getLoadBalancerName(final String ruleName, final String type) {
        return String.format("%s_%s", ruleName, type);
    }
}
