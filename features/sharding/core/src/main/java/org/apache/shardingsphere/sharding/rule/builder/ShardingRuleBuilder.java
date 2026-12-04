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

package org.apache.shardingsphere.sharding.rule.builder;

import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.instance.ComputeNodeInstanceContext;
import org.apache.shardingsphere.infra.metadata.database.resource.ResourceMetaData;
import org.apache.shardingsphere.infra.rule.ShardingSphereRule;
import org.apache.shardingsphere.infra.rule.builder.database.DatabaseRuleBuilder;
import org.apache.shardingsphere.sharding.api.config.ShardingRuleConfiguration;
import org.apache.shardingsphere.sharding.constant.ShardingOrder;
import org.apache.shardingsphere.sharding.exception.metadata.MissingRequiredShardingConfigurationException;
import org.apache.shardingsphere.sharding.rule.ShardingRule;

import java.util.Collection;

/**
 * 将数据库级分片声明和已注册数据源组装为运行时分片规则。路由阶段从构造好的 ShardingRule 读取算法和表拓扑。
 * Sharding rule builder.
 */
public final class ShardingRuleBuilder implements DatabaseRuleBuilder<ShardingRuleConfiguration> {
    
    /**
     * 先验证数据源映射非空，再将分片配置、存储资源和实例上下文交给 {@link ShardingRule}.
     *
     * @param ruleConfig 规则配置
     * @param databaseName 逻辑数据库名称
     * @param protocolType 对外使用的数据库协议类型
     * @param resourceMetaData 存储资源元数据
     * @param computeNodeInstanceContext 计算节点实例上下文
     * @return 运行时分片规则
     * @see DatabaseRuleBuilder#build
     */
    @Override
    public ShardingRule build(final ShardingRuleConfiguration ruleConfig, final String databaseName, final DatabaseType protocolType,
                              final ResourceMetaData resourceMetaData, final Collection<ShardingSphereRule> builtRules, final ComputeNodeInstanceContext computeNodeInstanceContext) {
        ShardingSpherePreconditions.checkNotEmpty(resourceMetaData.getDataSourceMap(), () -> new MissingRequiredShardingConfigurationException("Data source", databaseName));
        return new ShardingRule(ruleConfig, resourceMetaData.getDataSourceMap(), computeNodeInstanceContext, builtRules);
    }
    
    /**
     * 排序值为 {@code ShardingOrder.ORDER}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getOrder
     */
    @Override
    public int getOrder() {
        return ShardingOrder.ORDER;
    }
    
    /**
     * 匹配的目标类型为 {@code ShardingRuleConfiguration.class}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.ordered.OrderedSPI#getTypeClass
     */
    @Override
    public Class<ShardingRuleConfiguration> getTypeClass() {
        return ShardingRuleConfiguration.class;
    }
}
