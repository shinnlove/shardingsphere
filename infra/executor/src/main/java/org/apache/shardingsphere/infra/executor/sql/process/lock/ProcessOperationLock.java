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

package org.apache.shardingsphere.infra.executor.sql.process.lock;

import lombok.SneakyThrows;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 由 {@link ProcessOperationLockRegistry#waitUntilReleaseReady} 构造。
 * Process operation lock.
 */
public final class ProcessOperationLock {
    
    private static final long TIMEOUT_MILLIS = 5000L;
    
    private final CountDownLatch latch;
    
    /**
     * 初始化 {@code latch}，由 {@code CountDownLatch} 承担该对象内的相应职责.
     *
     * @param latchCount latch count
     */
    public ProcessOperationLock(final int latchCount) {
        latch = new CountDownLatch(latchCount);
    }
    
    /**
     * 满足 {@code releaseStrategy.isReadyToRelease()}时返回 {@code true}。
     * Await default time.
     *
     * @param releaseStrategy 释放策略 (release strategy)
     * @return boolean
     */
    @SneakyThrows(InterruptedException.class)
    public boolean awaitDefaultTime(final ProcessOperationLockReleaseStrategy releaseStrategy) {
        if (releaseStrategy.isReadyToRelease()) {
            return true;
        }
        return latch.await(TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
    }
    
    /**
     * 将调用交给 {@code latch.countDown}。
     * Notify.
     */
    public void doNotify() {
        latch.countDown();
    }
}
