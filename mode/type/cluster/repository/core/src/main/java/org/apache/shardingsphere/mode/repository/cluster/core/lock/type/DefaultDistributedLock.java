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

package org.apache.shardingsphere.mode.repository.cluster.core.lock.type;

import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.mode.repository.cluster.ClusterPersistRepository;
import org.apache.shardingsphere.mode.repository.cluster.core.lock.type.props.DefaultLockPropertyKey;
import org.apache.shardingsphere.mode.repository.cluster.core.lock.type.props.DefaultLockTypedProperties;
import org.apache.shardingsphere.mode.repository.cluster.lock.DistributedLock;
import org.apache.shardingsphere.mode.retry.RetryExecutor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 由 {@link org.apache.shardingsphere.mode.repository.cluster.core.lock.DistributedLockHolder#getDistributedLock} 构造。调用方可通过 {@link DistributedLock} 的契约使用该实现。
 * Default distributed lock.
 */
public final class DefaultDistributedLock implements DistributedLock {
    
    private final String lockKey;
    
    private final ClusterPersistRepository client;
    
    private final String instanceId;
    
    private final Map<Thread, LockData> threadData = new ConcurrentHashMap<>();
    
    /**
     * 由 {@code props.getValue(DefaultLockPropertyKey.INSTANCE_ID)} 初始化 {@code instanceId}.
     *
     * @param lockKey 锁键
     * @param client 客户端
     * @param props 配置属性
     */
    public DefaultDistributedLock(final String lockKey, final ClusterPersistRepository client, final DefaultLockTypedProperties props) {
        this.lockKey = lockKey;
        this.client = client;
        instanceId = props.getValue(DefaultLockPropertyKey.INSTANCE_ID);
    }
    
    /**
     * 对 {@code threadData} 执行写入键值映射操作.
     *
     * @see DistributedLock#tryLock
     */
    @Override
    public boolean tryLock(final long timeoutMillis) {
        Thread currentThread = Thread.currentThread();
        LockData lockData = threadData.get(currentThread);
        if (null != lockData) {
            lockData.increment();
            return true;
        }
        if (!new RetryExecutor(timeoutMillis, 100L).execute(this::persist, instanceId)) {
            return false;
        }
        threadData.put(currentThread, new LockData());
        return true;
    }
    
    /**
     * 取 {@code client.persistExclusiveEphemeral} 的返回值作为本次调用结果.
     *
     * @param value 值
     * @return 条件满足时返回 true
     */
    private boolean persist(final String value) {
        return client.persistExclusiveEphemeral(lockKey, value);
    }
    
    /**
     * 满足 {@code newLockCount > 0}时提前结束本次处理.
     *
     * @see DistributedLock#unlock
     */
    @Override
    public void unlock() {
        Thread currentThread = Thread.currentThread();
        LockData lockData = threadData.get(currentThread);
        ShardingSpherePreconditions.checkNotNull(lockData, () -> new IllegalMonitorStateException(String.format("You do not own the lock: %s.", lockKey)));
        int newLockCount = lockData.lockCount.decrementAndGet();
        if (newLockCount > 0) {
            return;
        }
        try {
            client.delete(lockKey);
        } finally {
            threadData.remove(currentThread);
        }
    }
    
    /**
     * 运行模式与元数据治理中的{@code LockData}，保存{@code lockCount}.
     */
    private static final class LockData {
        
        private final AtomicInteger lockCount = new AtomicInteger(1);
        
        /**
         * 将调用交给 {@code lockCount.incrementAndGet}.
         */
        private void increment() {
            lockCount.incrementAndGet();
        }
    }
}
