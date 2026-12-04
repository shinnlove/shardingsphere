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

package org.apache.shardingsphere.mode.repository.cluster.zookeeper.lock;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.recipes.locks.InterProcessLock;
import org.apache.curator.framework.recipes.locks.InterProcessMutex;
import org.apache.shardingsphere.mode.repository.cluster.lock.DistributedLock;
import org.apache.shardingsphere.mode.repository.cluster.zookeeper.exception.ZookeeperExceptionHandler;

import java.util.concurrent.TimeUnit;

/**
 * 由 {@link org.apache.shardingsphere.mode.repository.cluster.zookeeper.ZookeeperRepository#getDistributedLock} 构造。调用方可通过 {@link DistributedLock} 的契约使用该实现。
 * ZooKeeper distributed lock.
 */
public final class ZookeeperDistributedLock implements DistributedLock {
    
    private final InterProcessLock lock;
    
    /**
     * 初始化 {@code lock}，由 {@code InterProcessMutex} 承担该对象内的相应职责.
     *
     * @param lockKey 锁键
     * @param client 客户端
     */
    public ZookeeperDistributedLock(final String lockKey, final CuratorFramework client) {
        lock = new InterProcessMutex(client, lockKey);
    }
    
    /**
     * 此方法实现 {@link DistributedLock#tryLock} 定义的契约.
     */
    @Override
    public boolean tryLock(final long timeoutMillis) {
        try {
            return lock.acquire(timeoutMillis, TimeUnit.MILLISECONDS);
            // CHECKSTYLE:OFF
        } catch (final Exception ex) {
            // CHECKSTYLE:ON
            ZookeeperExceptionHandler.handleException(ex);
        }
        return false;
    }
    
    /**
     * 在此实现中调用 {@code release}.
     *
     * @see DistributedLock#unlock
     */
    @Override
    public void unlock() {
        try {
            lock.release();
            // CHECKSTYLE:OFF
        } catch (final Exception ex) {
            // CHECKSTYLE:ON
            ZookeeperExceptionHandler.handleException(ex);
        }
    }
}
