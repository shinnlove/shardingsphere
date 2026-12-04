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

package org.apache.shardingsphere.sqlfederation.rule;

import lombok.Getter;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rule.scope.GlobalRule;
import org.apache.shardingsphere.infra.spi.exception.ServiceProviderNotFoundException;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationRuleConfiguration;
import org.apache.shardingsphere.sqlfederation.constant.SQLFederationOrder;
import org.apache.shardingsphere.sqlfederation.spi.SQLFederationProvider;

import java.util.Collection;

/**
 * 由 {@link org.apache.shardingsphere.sqlfederation.rule.builder.SQLFederationRuleBuilder#build} 构造。调用方可通过 {@link GlobalRule} 的契约使用该实现。
 * SQL federation rule.
 */
@Getter
public final class SQLFederationRule implements GlobalRule {
    
    private final SQLFederationRuleConfiguration configuration;
    
    private final SQLFederationProvider provider;
    
    private final boolean sqlFederationEnabled;
    
    /**
     * 由 {@code createProvider(databases)} 初始化 {@code provider}.
     *
     * @param ruleConfig 规则配置
     * @param databases 数据库集合
     */
    public SQLFederationRule(final SQLFederationRuleConfiguration ruleConfig, final Collection<ShardingSphereDatabase> databases) {
        configuration = ruleConfig;
        provider = createProvider(databases);
        sqlFederationEnabled = provider.isSQLFederationEnabled();
    }
    
    private SQLFederationProvider createProvider(final Collection<ShardingSphereDatabase> databases) {
        SQLFederationProvider result = TypedSPILoader.findService(SQLFederationProvider.class, configuration.getProviderType())
                .orElseThrow(() -> new ServiceProviderNotFoundException(SQLFederationProvider.class, configuration.getProviderType()));
        result.initialize(configuration, databases);
        return result;
    }
    
    /**
     * 将调用交给 {@code provider.refresh}.
     *
     * @see GlobalRule#refresh
     */
    @Override
    public void refresh(final Collection<ShardingSphereDatabase> databases, final GlobalRuleChangedType changedType) {
        provider.refresh(databases);
    }
    
    /**
     * 排序值为 {@code SQLFederationOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.rule.ShardingSphereRule#getOrder
     */
    @Override
    public int getOrder() {
        return SQLFederationOrder.ORDER;
    }
}
