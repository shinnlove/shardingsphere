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

package org.apache.shardingsphere.distsql.handler.executor.lock.impl;

import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.mode.manager.cluster.lock.spi.ClusterLockStrategy;
import org.apache.shardingsphere.mode.state.ShardingSphereState;

/**
 * 通过 {@link ClusterLockStrategy} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "READ_WRITE"}。
 * Cluster read-write lock strategy.
 */
public class ClusterReadWriteLockStrategy implements ClusterLockStrategy {
    
    /**
     * 在此实现中调用 {@code update}.
     *
     * @see ClusterLockStrategy#lock
     */
    @Override
    public void lock(final ContextManager contextManager) {
        contextManager.getPersistServiceFacade().getStateService().update(ShardingSphereState.UNAVAILABLE);
    }
    
    /**
     * 此实现的类型标识为 {@code "READ_WRITE"}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return "READ_WRITE";
    }
}
