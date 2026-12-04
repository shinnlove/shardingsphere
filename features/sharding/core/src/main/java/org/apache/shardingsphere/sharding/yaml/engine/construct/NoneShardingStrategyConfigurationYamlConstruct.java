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

package org.apache.shardingsphere.sharding.yaml.engine.construct;

import org.apache.shardingsphere.infra.util.yaml.constructor.ShardingSphereYamlConstruct;
import org.apache.shardingsphere.sharding.yaml.config.strategy.sharding.YamlNoneShardingStrategyConfiguration;
import org.yaml.snakeyaml.nodes.Node;

/**
 * 通过 {@link ShardingSphereYamlConstruct} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code YamlNoneShardingStrategyConfiguration.class}。
 * YAML none sharding strategy configuration YAML construct.
 */
public final class NoneShardingStrategyConfigurationYamlConstruct implements ShardingSphereYamlConstruct {
    
    /**
     * 创建 {@link YamlNoneShardingStrategyConfiguration} 作为返回值.
     */
    @Override
    public Object construct(final Node node) {
        return new YamlNoneShardingStrategyConfiguration();
    }
    
    @Override
    public void construct2ndStep(final Node node, final Object newInstance) {
    }
    
    /**
     * 此实现的类型标识为 {@code YamlNoneShardingStrategyConfiguration.class}.
     *
     * @see ShardingSphereYamlConstruct#getType
     */
    @Override
    public Class<?> getType() {
        return YamlNoneShardingStrategyConfiguration.class;
    }
}
