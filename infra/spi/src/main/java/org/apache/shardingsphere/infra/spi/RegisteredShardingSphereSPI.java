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

import com.google.common.base.Preconditions;
import lombok.SneakyThrows;
import org.apache.shardingsphere.infra.spi.annotation.SingletonSPI;

import java.util.Collection;
import java.util.LinkedList;
import java.util.ServiceLoader;

/**
 * 封装一个 SPI 接口的发现结果。加载时取得提供者。接口标注 SingletonSPI 时复用单例，其他接口在取服务时重新实例化。
 * Registered ShardingSphere SPI.
 * 
 * @param <T> type of ShardingSphere SPI
 */
class RegisteredShardingSphereSPI<T extends ShardingSphereSPI> {
    
    /** 需要查找的 SPI 接口.  */
    private final Class<T> serviceInterface;
    
    private final Collection<T> services;
    
    /**
     * 由 {@code load()} 初始化 {@code services}.
     *
     * @param serviceInterface 需要查找的 SPI 接口
     */
    RegisteredShardingSphereSPI(final Class<T> serviceInterface) {
        this.serviceInterface = serviceInterface;
        validate();
        services = load();
    }
    
    private void validate() {
        Preconditions.checkNotNull(serviceInterface, "SPI interface is null.");
        Preconditions.checkArgument(serviceInterface.isInterface(), "SPI `%s` is not an interface.", serviceInterface);
    }
    
    /**
     * 遍历 JDK ServiceLoader 发现的提供者并保存，供此接口后续查询.
     *
     * @return 结果
     */
    private Collection<T> load() {
        Collection<T> result = new LinkedList<>();
        for (T each : ServiceLoader.load(serviceInterface)) {
            result.add(each);
        }
        return result;
    }
    
    /**
     * 按接口上的 SingletonSPI 选择复用已加载提供者或调用无参构造器取得新实例.
     *
     * @return 结果集合，元素类型为 {@code T}
     */
    Collection<T> getServiceInstances() {
        return null == serviceInterface.getAnnotation(SingletonSPI.class) ? createNewServiceInstances() : getSingletonServiceInstances();
    }
    
    /**
     * 上层入口见 {@link #getServiceInstances}.
     *
     * @return 结果
     */
    @SneakyThrows(ReflectiveOperationException.class)
    @SuppressWarnings("unchecked")
    private Collection<T> createNewServiceInstances() {
        Collection<T> result = new LinkedList<>();
        for (Object each : services) {
            result.add((T) each.getClass().getDeclaredConstructor().newInstance());
        }
        return result;
    }
    
    /**
     * 返回当前保存的 {@code services}.
     *
     * @return 结果集合，元素类型为 {@code T}
     */
    private Collection<T> getSingletonServiceInstances() {
        return services;
    }
}
