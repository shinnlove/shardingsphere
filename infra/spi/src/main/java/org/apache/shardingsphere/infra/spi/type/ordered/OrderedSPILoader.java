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

package org.apache.shardingsphere.infra.spi.type.ordered;

import com.google.common.base.Preconditions;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.spi.ShardingSphereServiceLoader;
import org.apache.shardingsphere.infra.spi.annotation.SingletonSPI;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 按目标类型和顺序取得规则扩展。路由器、改写装饰器等需要与当前启用的规则相匹配，随后按扩展顺序协作。
 * Ordered SPI loader.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OrderedSPILoader {
    
    /** 按 SPI 接口缓存注册表，单例实现与原型实现使用不同的注册策略. */
    private static final ClassValue<OrderedSPIRegistry<?>> REGISTRY = new ClassValue<OrderedSPIRegistry<?>>() {
        
        @Override
        protected OrderedSPIRegistry<?> computeValue(final Class<?> clazz) {
            // ClassValue 缓存注册表本身，未标注 SingletonSPI 的接口每次查找时重新加载实例。
            return null == clazz.getAnnotation(SingletonSPI.class) ? new NoCachePrototypeOrderedSPIRegistry<>(clazz) : new CachedSingletonOrderedSPIRegistry<>(clazz);
        }
    };
    
    /**
     * 按输入的目标 Class 匹配 OrderedSPI.getTypeClass()。先从注册表取得适用的实现，再按类返回.
     *
     * @param serviceInterface 有序 SPI 接口
     * @param types 需要匹配的目标类型
     * @param <T> 有序 SPI 类型
     * @return 目标类型与匹配实现的映射
     */
    @SuppressWarnings("unchecked")
    public static <T extends OrderedSPI<?>> Map<Class<?>, T> getServicesByClass(final Class<T> serviceInterface, final Collection<Class<?>> types) {
        return ((OrderedSPIRegistry<T>) REGISTRY.get(serviceInterface)).getServicesByClass(types);
    }
    
    /**
     * 用输入对象的实际 Class 选择 SPI。返回的键沿用传入的对象，值为与该 Class 匹配的实现.
     *
     * @param serviceInterface 有序 SPI 接口
     * @param types 需要选择处理器的对象集合
     * @param <K> 输入对象的类型
     * @param <V> 有序 SPI 类型
     * @return 输入对象与匹配实现的映射
     */
    @SuppressWarnings("unchecked")
    public static <K, V extends OrderedSPI<?>> Map<K, V> getServices(final Class<V> serviceInterface, final Collection<K> types) {
        return ((OrderedSPIRegistry<V>) REGISTRY.get(serviceInterface)).getServices(types);
    }
    
    /**
     * 先按输入对象所属的 Class 匹配处理器，再用调用方的比较器对实现的顺序值重排.
     *
     * @param serviceInterface 有序 SPI 接口
     * @param types 需要选择处理器的对象集合
     * @param orderComparator 实现顺序值的比较器
     * @param <K> 输入对象的类型
     * @param <V> 有序 SPI 类型
     * @return 按指定顺序保存的映射
     */
    @SuppressWarnings("unchecked")
    public static <K, V extends OrderedSPI<?>> Map<K, V> getServices(final Class<V> serviceInterface, final Collection<K> types, final Comparator<Integer> orderComparator) {
        List<Entry<K, V>> orderServices = new ArrayList<>(((OrderedSPIRegistry<V>) REGISTRY.get(serviceInterface)).getServices(types).entrySet());
        orderServices.sort((e1, e2) -> orderComparator.compare(e1.getValue().getOrder(), e2.getValue().getOrder()));
        Map<K, V> result = new LinkedHashMap<>(orderServices.size(), 1F);
        for (Entry<K, V> entry : orderServices) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }
    
    /**
     * 从与接口关联的注册表取得有序实现。是否复用实例由接口的 SingletonSPI 注解决定.
     *
     * @param serviceInterface 有序 SPI 接口
     * @param <T> 有序 SPI 类型
     * @return 按 getOrder() 排列的实现集合
     */
    @SuppressWarnings("unchecked")
    public static <T extends OrderedSPI<?>> Collection<T> getServices(final Class<T> serviceInterface) {
        return ((OrderedSPIRegistry<T>) REGISTRY.get(serviceInterface)).getOrderedServices();
    }
    
    /**
     * 定义 {@code OrderedSPIRegistry} 契约.
     * @param <T> 该类型的泛型参数
     */
    private interface OrderedSPIRegistry<T extends OrderedSPI<?>> {
        
        Collection<T> getOrderedServices();
        
        Map<Class<?>, T> getServicesByClass(Collection<Class<?>> types);
        
        <K> Map<K, T> getServices(Collection<K> types);
    }
    
    /**
     * {@code CachedSingletonOrderedSPIRegistry}，保存{@code orderedServices}、{@code singleTypeClassToService}、{@code multiTypeClassToServices}.
     * @param <T> 该类型的泛型参数
     */
    private static final class CachedSingletonOrderedSPIRegistry<T extends OrderedSPI<?>> implements OrderedSPIRegistry<T> {
        
        private final Collection<T> orderedServices;
        
        private final Map<Class<?>, T> singleTypeClassToService;
        
        private final Map<Set<Class<?>>, Map<Class<?>, T>> multiTypeClassToServices = new ConcurrentHashMap<>();
        
        /**
         * 由 {@code orderServices.values()} 初始化 {@code orderedServices}.
         *
         * @param serviceInterface 需要查找的 SPI 接口
         */
        @SuppressWarnings({"rawtypes", "unchecked"})
        CachedSingletonOrderedSPIRegistry(final Class<?> serviceInterface) {
            Map<Integer, T> orderServices = new TreeMap<>(Comparator.naturalOrder());
            for (Object each : ShardingSphereServiceLoader.getServiceInstances((Class) serviceInterface)) {
                Preconditions.checkArgument(!orderServices.containsKey(((T) each).getOrder()),
                        "Found same order `%s` with `%s` and `%s`", ((T) each).getOrder(), orderServices.get(((T) each).getOrder()), each);
                orderServices.put(((T) each).getOrder(), (T) each);
            }
            // 顺序号重复会在前面的校验中失败，TreeMap 的值依照顺序号升序遍历。
            orderedServices = orderServices.values();
            singleTypeClassToService = new HashMap<>(orderedServices.size(), 1F);
            for (T each : orderedServices) {
                singleTypeClassToService.put(each.getTypeClass(), each);
            }
        }
        
        /**
         * 返回当前保存的 {@code orderedServices}.
         */
        @Override
        public Collection<T> getOrderedServices() {
            return orderedServices;
        }
        
        /**
         * 上层入口见 {@link #computeServicesByObject}.
         */
        @Override
        public Map<Class<?>, T> getServicesByClass(final Collection<Class<?>> types) {
            if (1 == types.size()) {
                Class<?> type = types.iterator().next();
                T service = singleTypeClassToService.get(type);
                return null == service ? Collections.emptyMap() : Collections.singletonMap(type, service);
            }
            Set<Class<?>> typeClasses = types instanceof Set ? (Set<Class<?>>) types : new HashSet<>(types);
            Map<Class<?>, T> result = multiTypeClassToServices.get(typeClasses);
            if (null == result) {
                result = multiTypeClassToServices.computeIfAbsent(typeClasses, this::computeServicesByClass);
            }
            return result;
        }
        
        private Map<Class<?>, T> computeServicesByClass(final Set<Class<?>> types) {
            Map<Class<?>, T> result = new LinkedHashMap<>(types.size(), 1F);
            for (T each : orderedServices) {
                if (types.contains(each.getTypeClass())) {
                    result.put(each.getTypeClass(), each);
                }
            }
            return result;
        }
        
        @Override
        public <K> Map<K, T> getServices(final Collection<K> types) {
            if (1 == types.size()) {
                K type = types.iterator().next();
                T service = singleTypeClassToService.get(type.getClass());
                return null == service ? Collections.emptyMap() : Collections.singletonMap(type, service);
            }
            return computeServicesByObject(types);
        }
        
        private <K> Map<K, T> computeServicesByObject(final Collection<K> types) {
            Map<Class<?>, List<K>> classTypeMap = new HashMap<>(types.size(), 1F);
            Set<Class<?>> typeClasses = new HashSet<>(types.size(), 1F);
            for (K each : types) {
                classTypeMap.computeIfAbsent(each.getClass(), clazz -> new LinkedList<>()).add(each);
                typeClasses.add(each.getClass());
            }
            Map<K, T> result = new LinkedHashMap<>(types.size(), 1F);
            for (T each : getServicesByClass(typeClasses).values()) {
                for (K type : classTypeMap.get(each.getTypeClass())) {
                    result.put(type, each);
                }
            }
            return result;
        }
    }
    
    /**
     * {@code NoCachePrototypeOrderedSPIRegistry}，保存需要查找的 SPI 接口.
     * @param <T> 该类型的泛型参数
     */
    private static final class NoCachePrototypeOrderedSPIRegistry<T extends OrderedSPI<?>> implements OrderedSPIRegistry<T> {
        
        private final Class<T> serviceInterface;
        
        @SuppressWarnings("unchecked")
        NoCachePrototypeOrderedSPIRegistry(final Class<?> serviceInterface) {
            this.serviceInterface = (Class<T>) serviceInterface;
        }
        
        /**
         * 取 {@code loadOrderedServices} 的返回值作为本次调用结果.
         */
        @Override
        public Collection<T> getOrderedServices() {
            return loadOrderedServices();
        }
        
        @Override
        public Map<Class<?>, T> getServicesByClass(final Collection<Class<?>> types) {
            Set<Class<?>> typeClasses = types instanceof Set ? (Set<Class<?>>) types : new HashSet<>(types);
            Map<Class<?>, T> result = new LinkedHashMap<>(types.size(), 1F);
            for (T each : loadOrderedServices()) {
                if (typeClasses.contains(each.getTypeClass())) {
                    result.put(each.getTypeClass(), each);
                }
            }
            return result;
        }
        
        @Override
        public <K> Map<K, T> getServices(final Collection<K> types) {
            Map<Class<?>, List<K>> classTypeMap = new HashMap<>(types.size(), 1F);
            Set<Class<?>> typeClasses = new HashSet<>(types.size(), 1F);
            for (K each : types) {
                classTypeMap.computeIfAbsent(each.getClass(), clazz -> new LinkedList<>()).add(each);
                typeClasses.add(each.getClass());
            }
            Map<K, T> result = new LinkedHashMap<>(types.size(), 1F);
            for (T each : loadOrderedServices()) {
                if (typeClasses.contains(each.getTypeClass())) {
                    for (K type : classTypeMap.get(each.getTypeClass())) {
                        result.put(type, each);
                    }
                }
            }
            return result;
        }
        
        /**
         * 由 {@link #getOrderedServices} 和 {@link #getServicesByClass} 复用该处理步骤.
         *
         * @return 结果集合，元素类型为 {@code T}
         */
        private Collection<T> loadOrderedServices() {
            Map<Integer, T> result = new TreeMap<>(Comparator.naturalOrder());
            for (T each : ShardingSphereServiceLoader.getServiceInstances(serviceInterface)) {
                Preconditions.checkArgument(!result.containsKey(each.getOrder()),
                        "Found same order `%s` with `%s` and `%s`", each.getOrder(), result.get(each.getOrder()), each);
                result.put(each.getOrder(), each);
            }
            return result.values();
        }
    }
}
