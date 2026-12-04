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

package org.apache.shardingsphere.sqlfederation.rule.builder;

import org.apache.shardingsphere.infra.rule.builder.global.DefaultGlobalRuleConfigurationBuilder;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationCacheOption;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationRuleConfiguration;
import org.apache.shardingsphere.sqlfederation.constant.SQLFederationOrder;

/**
 * 通过 {@link DefaultGlobalRuleConfigurationBuilder} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code SQLFederationRuleBuilder.class}。
 * Default SQL federation rule configuration builder.
 */
public final class DefaultSQLFederationRuleConfigurationBuilder implements DefaultGlobalRuleConfigurationBuilder<SQLFederationRuleConfiguration, SQLFederationRuleBuilder> {
    
    public static final SQLFederationCacheOption DEFAULT_EXECUTION_PLAN_CACHE_OPTION = new SQLFederationCacheOption(2000, 65535L);
    
    /**
     * 创建 {@link SQLFederationRuleConfiguration} 作为返回值.
     *
     * @see org.apache.shardingsphere.infra.rule.builder.DefaultRuleConfigurationBuilder#build
     */
    @Override
    public SQLFederationRuleConfiguration build() {
        return new SQLFederationRuleConfiguration(false, DEFAULT_EXECUTION_PLAN_CACHE_OPTION, null);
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
    
    /**
     * 匹配的目标类型为 {@code SQLFederationRuleBuilder.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<SQLFederationRuleBuilder> getTypeClass() {
        return SQLFederationRuleBuilder.class;
    }
}
