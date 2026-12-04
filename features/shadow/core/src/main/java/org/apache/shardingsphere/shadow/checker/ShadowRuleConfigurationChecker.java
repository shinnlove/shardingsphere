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

package org.apache.shardingsphere.shadow.checker;

import org.apache.shardingsphere.infra.config.rule.checker.DatabaseRuleConfigurationChecker;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.shadow.config.ShadowRuleConfiguration;
import org.apache.shardingsphere.shadow.config.datasource.ShadowDataSourceConfiguration;
import org.apache.shardingsphere.shadow.constant.ShadowOrder;
import org.apache.shardingsphere.shadow.exception.metadata.MissingRequiredProductionDataSourceException;
import org.apache.shardingsphere.shadow.exception.metadata.MissingRequiredShadowDataSourceException;

import javax.sql.DataSource;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;

/**
 * 通过 {@link DatabaseRuleConfigurationChecker} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code ShadowRuleConfiguration.class}。
 * Shadow rule configuration checker.
 */
public final class ShadowRuleConfigurationChecker implements DatabaseRuleConfigurationChecker<ShadowRuleConfiguration> {
    
    /**
     * 在此实现中调用 {@code checkDataSources}.
     *
     * @see DatabaseRuleConfigurationChecker#check
     */
    @Override
    public void check(final String databaseName, final ShadowRuleConfiguration ruleConfig, final Map<String, DataSource> dataSourceMap, final Collection<ShardingSphereRule> builtRules) {
        checkDataSources(ruleConfig.getDataSources(), dataSourceMap, databaseName);
    }
    
    /**
     * 检查数据源集合.
     *
     * @param shadowDataSources shadow data sources
     * @param dataSourceMap 按名称索引的数据源
     * @param databaseName 逻辑数据库名称
     */
    private void checkDataSources(final Collection<ShadowDataSourceConfiguration> shadowDataSources, final Map<String, DataSource> dataSourceMap, final String databaseName) {
        for (ShadowDataSourceConfiguration each : shadowDataSources) {
            ShardingSpherePreconditions.checkContainsKey(dataSourceMap, each.getProductionDataSourceName(), () -> new MissingRequiredProductionDataSourceException(databaseName));
            ShardingSpherePreconditions.checkContainsKey(dataSourceMap, each.getShadowDataSourceName(), () -> new MissingRequiredShadowDataSourceException(databaseName));
        }
    }
    
    /**
     * 取得必需数据源名称集合.
     *
     * @see DatabaseRuleConfigurationChecker#getRequiredDataSourceNames
     */
    @Override
    public Collection<String> getRequiredDataSourceNames(final ShadowRuleConfiguration ruleConfig) {
        Collection<String> result = new LinkedHashSet<>();
        for (ShadowDataSourceConfiguration each : ruleConfig.getDataSources()) {
            result.add(each.getShadowDataSourceName());
            result.add(each.getProductionDataSourceName());
        }
        return result;
    }
    
    /**
     * 排序值为 {@code ShadowOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return ShadowOrder.ORDER;
    }
    
    /**
     * 匹配的目标类型为 {@code ShadowRuleConfiguration.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<ShadowRuleConfiguration> getTypeClass() {
        return ShadowRuleConfiguration.class;
    }
}
