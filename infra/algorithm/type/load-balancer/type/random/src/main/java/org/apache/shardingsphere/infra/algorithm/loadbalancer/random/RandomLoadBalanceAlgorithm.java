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

package org.apache.shardingsphere.infra.algorithm.loadbalancer.random;

import org.apache.shardingsphere.infra.algorithm.loadbalancer.spi.LoadBalanceAlgorithm;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 通过 {@link LoadBalanceAlgorithm} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "RANDOM"}。
 * Random load balance algorithm.
 */
public final class RandomLoadBalanceAlgorithm implements LoadBalanceAlgorithm {
    
    /**
     * 取得目标名称.
     *
     * @see LoadBalanceAlgorithm#getTargetName
     */
    @HighFrequencyInvocation
    @Override
    public String getTargetName(final String groupName, final List<String> availableTargetNames) {
        return availableTargetNames.get(ThreadLocalRandom.current().nextInt(availableTargetNames.size()));
    }
    
    /**
     * 此实现的类型标识为 {@code "RANDOM"}.
     *
     * @see org.apache.shardingsphere.infra.algorithm.core.ShardingSphereAlgorithm#getType
     */
    @Override
    public String getType() {
        return "RANDOM";
    }
}
