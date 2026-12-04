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

package org.apache.shardingsphere.proxy.frontend.firebird.command.query.statement;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Proxy 前端协议中的{@code FirebirdStatementIdGenerator}，保存{@code connectionRegistry}。
 * Statement ID generator for Firebird.
 */
@NoArgsConstructor(access = AccessLevel.NONE)
public final class FirebirdStatementIdGenerator {
    
    private static final FirebirdStatementIdGenerator INSTANCE = new FirebirdStatementIdGenerator();
    
    private final Map<Integer, AtomicInteger> connectionRegistry = new ConcurrentHashMap<>();
    
    /**
     * 返回当前保存的 {@code INSTANCE}。
     * Get prepared statement registry instance.
     *
     * @return prepared statement registry instance
     */
    public static FirebirdStatementIdGenerator getInstance() {
        return INSTANCE;
    }
    
    /**
     * 将调用交给 {@code connectionRegistry.put}。
     * Register connection.
     *
     * @param connectionId 连接标识 (connection ID)
     */
    public void registerConnection(final int connectionId) {
        connectionRegistry.put(connectionId, new AtomicInteger());
    }
    
    /**
     * Generate next statement ID for connection.
     *
     * @param connectionId connection ID
     * @return generated statement ID
     */
    public int nextStatementId(final int connectionId) {
        return getStatementCounter(connectionId).incrementAndGet();
    }
    
    /**
     * 取得语句标识。
     * Get current statement ID for connection.
     *
     * @param connectionId 连接标识 (connection ID)
     * @return statement ID
     */
    public int getStatementId(final int connectionId) {
        return getStatementCounter(connectionId).get();
    }
    
    /**
     * 将调用交给 {@code connectionRegistry.remove}。
     * Unregister connection.
     *
     * @param connectionId 连接标识 (connection ID)
     */
    public void unregisterConnection(final int connectionId) {
        connectionRegistry.remove(connectionId);
    }
    
    /**
     * 校验失败的分支使用 {@code IllegalStateException} 说明失败原因.
     *
     * @param connectionId 连接标识
     * @return 结果
     */
    private AtomicInteger getStatementCounter(final int connectionId) {
        AtomicInteger result = connectionRegistry.get(connectionId);
        ShardingSpherePreconditions.checkNotNull(result, () -> new IllegalStateException("No statement ID generator found for connectionId: " + connectionId));
        return result;
    }
}
