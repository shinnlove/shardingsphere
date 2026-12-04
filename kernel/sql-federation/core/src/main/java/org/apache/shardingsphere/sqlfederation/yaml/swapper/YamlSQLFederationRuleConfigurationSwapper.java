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

package org.apache.shardingsphere.sqlfederation.yaml.swapper;

import org.apache.shardingsphere.infra.yaml.config.swapper.rule.YamlRuleConfigurationSwapper;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationCacheOption;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationRuleConfiguration;
import org.apache.shardingsphere.sqlfederation.constant.SQLFederationOrder;
import org.apache.shardingsphere.sqlfederation.rule.builder.DefaultSQLFederationRuleConfigurationBuilder;
import org.apache.shardingsphere.sqlfederation.yaml.config.YamlSQLFederationRuleConfiguration;

/**
 * 将 YAML 节点转换为 {@code SQLFederationRuleConfiguration}，供规则或配置的 Java API 使用。通过 {@link YamlRuleConfigurationSwapper} 的 SPI 描述文件注册。
 * YAML SQL federation rule configuration swapper.
 */
public final class YamlSQLFederationRuleConfigurationSwapper implements YamlRuleConfigurationSwapper<YamlSQLFederationRuleConfiguration, SQLFederationRuleConfiguration> {
    
    private final YamlSQLFederationExecutionPlanCacheConfigurationSwapper executionPlanCacheConfigSwapper = new YamlSQLFederationExecutionPlanCacheConfigurationSwapper();
    
    /**
     * 将 Java 配置写成对应的 YAML 配置节点.
     *
     * @see org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper#swapToYamlConfiguration
     */
    @Override
    public YamlSQLFederationRuleConfiguration swapToYamlConfiguration(final SQLFederationRuleConfiguration data) {
        YamlSQLFederationRuleConfiguration result = new YamlSQLFederationRuleConfiguration();
        result.setAllQueryUseSQLFederation(data.isAllQueryUseSQLFederation());
        result.setExecutionPlanCache(executionPlanCacheConfigSwapper.swapToYamlConfiguration(data.getExecutionPlanCache()));
        result.setProviderType(data.getProviderType());
        return result;
    }
    
    /**
     * 从 YAML 节点还原对应的 Java 配置对象.
     *
     * @see org.apache.shardingsphere.infra.util.yaml.swapper.YamlConfigurationSwapper#swapToObject
     */
    @Override
    public SQLFederationRuleConfiguration swapToObject(final YamlSQLFederationRuleConfiguration yamlConfig) {
        SQLFederationCacheOption executionPlanCacheConfig = null == yamlConfig.getExecutionPlanCache()
                ? DefaultSQLFederationRuleConfigurationBuilder.DEFAULT_EXECUTION_PLAN_CACHE_OPTION
                : executionPlanCacheConfigSwapper.swapToObject(yamlConfig.getExecutionPlanCache());
        return new SQLFederationRuleConfiguration(yamlConfig.isAllQueryUseSQLFederation(), executionPlanCacheConfig, yamlConfig.getProviderType());
    }
    
    /**
     * 匹配的目标类型为 {@code SQLFederationRuleConfiguration.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<SQLFederationRuleConfiguration> getTypeClass() {
        return SQLFederationRuleConfiguration.class;
    }
    
    /**
     * 规则在 YAML 中的标签为 {@code "SQL_FEDERATION"}.
     *
     * @see YamlRuleConfigurationSwapper#getRuleTagName
     */
    @Override
    public String getRuleTagName() {
        return "SQL_FEDERATION";
    }
    
    /**
     * 排序值为 {@code SQLFederationOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return SQLFederationOrder.ORDER;
    }
}
