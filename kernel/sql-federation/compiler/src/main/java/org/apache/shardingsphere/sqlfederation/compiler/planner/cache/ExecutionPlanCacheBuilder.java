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

package org.apache.shardingsphere.sqlfederation.compiler.planner.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.sqlfederation.compiler.SQLFederationExecutionPlan;
import org.apache.shardingsphere.sqlfederation.config.SQLFederationCacheOption;

/**
 * 从 {@link #build} 可进入联邦查询的处理逻辑。
 * Execution plan cache builder.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExecutionPlanCacheBuilder {
    
    /**
     * 在处理过程中构造 {@link ExecutionPlanCacheLoader}。
     * Build execution plan cache.
     *
     * @param executionPlanCache execution plan cache option
     * @return built execution plan cache
     */
    public static LoadingCache<ExecutionPlanCacheKey, SQLFederationExecutionPlan> build(final SQLFederationCacheOption executionPlanCache) {
        return Caffeine.newBuilder().softValues().initialCapacity(executionPlanCache.getInitialCapacity()).maximumSize(executionPlanCache.getMaximumSize()).build(new ExecutionPlanCacheLoader());
    }
}
