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

package org.apache.shardingsphere.globalclock.type.tso.provider.local;

import org.apache.shardingsphere.globalclock.type.tso.provider.TSOProvider;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 通过 {@link org.apache.shardingsphere.globalclock.provider.GlobalClockProvider} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "TSO.local"}。
 * Local TSO provider.
 */
public final class LocalTSOProvider implements TSOProvider {
    
    private final AtomicLong localClock = new AtomicLong();
    
    /**
     * 取 {@code localClock.get} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.globalclock.provider.GlobalClockProvider#getCurrentTimestamp
     */
    @Override
    public long getCurrentTimestamp() {
        return localClock.get();
    }
    
    /**
     * 取 {@code localClock.incrementAndGet} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.globalclock.provider.GlobalClockProvider#getNextTimestamp
     */
    @Override
    public long getNextTimestamp() {
        return localClock.incrementAndGet();
    }
    
    /**
     * 此实现的类型标识为 {@code "TSO.local"}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#getType
     */
    @Override
    public String getType() {
        return "TSO.local";
    }
    
    /**
     * 此实现对 {@code isDefault} 的判断固定为 {@code true}.
     *
     * @see org.apache.shardingsphere.infra.spi.type.typed.TypedSPI#isDefault
     */
    @Override
    public boolean isDefault() {
        return true;
    }
}
