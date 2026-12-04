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

package org.apache.shardingsphere.sharding.spi;

import org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm;

import java.util.Optional;

/**
 * 定义 数据分片中的扩展契约。本模块的子类型见 {@link org.apache.shardingsphere.sharding.api.sharding.ShardingAutoTableAlgorithm}。
 * Sharding algorithm.
 */
public interface ShardingAlgorithm extends ShardingSphereAlgorithm {
    
    /**
     * 取 {@code Optional.empty} 的返回值作为本次调用结果。
     * Get algorithm structure.
     *
     * @param dataNodePrefix 实际数据节点前缀 (data node prefix)
     * @param shardingColumn 分片列 (sharding column)
     * @return algorithm structure
     */
    default Optional<String> getAlgorithmStructure(final String dataNodePrefix, final String shardingColumn) {
        return Optional.empty();
    }
}
