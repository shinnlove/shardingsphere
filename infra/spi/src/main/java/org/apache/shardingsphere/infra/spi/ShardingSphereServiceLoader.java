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

package org.apache.shardingsphere.infra.spi;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 框架 SPI 的发现入口。按接口缓存注册信息，具体提供者由 {@link RegisteredShardingSphereSPI} 使用 JDK ServiceLoader 发现。
 * ShardingSphere service loader.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ShardingSphereServiceLoader {
    
    /** 服务接口到已发现实现信息的缓存.  */
    private static final Map<Class<?>, RegisteredShardingSphereSPI<?>> REGISTERED_SERVICES = new ConcurrentHashMap<>();
    
    /** 首次建立服务注册项时使用的互斥锁.  */
    private static final Object LOAD_LOCK = new Object();
    
    /**
     * 根据服务接口取得可用实现。返回实例是否复用由注册项按接口的 SingletonSPI 标记决定。
     * Get service instances.
     *
     * @param serviceInterface 需要查找的 SPI 接口 (service interface)
     * @param <T> type of ShardingSphere SPI
     * @return service instances
     */
    @SuppressWarnings("unchecked")
    public static <T extends ShardingSphereSPI> Collection<T> getServiceInstances(final Class<T> serviceInterface) {
        return (Collection<T>) getRegisteredSPI(serviceInterface).getServiceInstances();
    }
    
    /*
     * @see <a href="https://bugs.openjdk.java.net/browse/JDK-8161372">JDK-8161372</a>
     */
    /**
     * 先读注册表，缺失时在锁内再次检查并加载.同一接口的注册信息可被后续查找复用.
     *
     * @param serviceInterface 需要查找的 SPI 接口
     * @param <T> 此调用使用的类型参数
     * @return 已注册SPI
     */
    private static <T extends ShardingSphereSPI> RegisteredShardingSphereSPI<?> getRegisteredSPI(final Class<T> serviceInterface) {
        RegisteredShardingSphereSPI<?> result = REGISTERED_SERVICES.get(serviceInterface);
        if (null != result) {
            return result;
        }
        synchronized (LOAD_LOCK) {
            if (!REGISTERED_SERVICES.containsKey(serviceInterface)) {
                REGISTERED_SERVICES.put(serviceInterface, new RegisteredShardingSphereSPI<>(serviceInterface));
            }
        }
        return REGISTERED_SERVICES.get(serviceInterface);
    }
}
