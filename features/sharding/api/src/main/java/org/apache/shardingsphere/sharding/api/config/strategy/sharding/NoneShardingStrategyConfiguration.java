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

package org.apache.shardingsphere.sharding.api.config.strategy.sharding;

/**
 * 扩展 {@link ShardingStrategyConfiguration}，提供 {@code NoneShardingStrategyConfiguration} 的专用实现。
 * None sharding strategy configuration.
 */
public final class NoneShardingStrategyConfiguration implements ShardingStrategyConfiguration {
    
    /**
     * 返回固定值 {@code ""}.
     *
     * @see ShardingStrategyConfiguration#getShardingAlgorithmName
     */
    @Override
    public String getShardingAlgorithmName() {
        return "";
    }
    
    /**
     * 此实现的类型标识为 {@code ""}.
     *
     * @see ShardingStrategyConfiguration#getType
     */
    @Override
    public String getType() {
        return "";
    }
}
