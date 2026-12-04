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

package org.apache.shardingsphere.infra.spi.type.typed;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.spi.ShardingSphereServiceLoader;
import org.apache.shardingsphere.infra.spi.exception.ServiceProviderNotFoundException;

import java.util.Optional;
import java.util.Properties;

/**
 * 把配置中的类型值映射到具体 SPI，例如分片算法 INLINE。同一接口可有默认实现，显式类型和属性在服务查找时参与匹配与初始化。
 * Typed SPI loader.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TypedSPILoader {
    
    /**
     * 用空属性查找给定类型的扩展。显式类型的匹配过程见三参数重载.
     *
     * @param serviceInterface 待查找的 SPI 接口
     * @param type 配置中声明的类型，空值表示查找默认实现
     * @param <T> SPI 接口的实现类型
     * @return 找到的扩展实例，找不到时返回空值
     */
    public static <T extends TypedSPI> Optional<T> findService(final Class<T> serviceInterface, final Object type) {
        return findService(serviceInterface, type, new Properties());
    }
    
    /**
     * 按主类型或别名取得扩展，对匹配到的实例调用 init 后返回.
     * 当 type 为空，交给 {@link #findDefaultService} 挑选默认实现.
     *
     * @param serviceInterface 待查找的 SPI 接口
     * @param type 配置中声明的类型，空值表示查找默认实现
     * @param props 传给显式匹配实现的初始化属性
     * @param <T> SPI 接口的实现类型
     * @return 第一个匹配项，显式类型未命中时返回 Optional.empty()
     */
    public static <T extends TypedSPI> Optional<T> findService(final Class<T> serviceInterface, final Object type, final Properties props) {
        // 省略 type 时采用默认扩展，默认分支自行创建初始化属性。
        if (null == type) {
            return findDefaultService(serviceInterface);
        }
        for (T each : ShardingSphereServiceLoader.getServiceInstances(serviceInterface)) {
            // 显式配置可写主类型或别名，只有命中的实现才接收当前配置。
            if (matchesType(type, each)) {
                each.init(null == props ? new Properties() : convertToStringTypedProperties(props));
                return Optional.of(each);
            }
        }
        return Optional.empty();
    }
    
    /**
     * 按服务枚举顺序选择第一个 isDefault() 为真的扩展，用新的空属性初始化.
     *
     * @param serviceInterface 待查找的 SPI 接口
     * @param <T> SPI 接口的实现类型
     * @return 默认扩展，接口没有声明默认实现时返回 Optional.empty()
     */
    private static <T extends TypedSPI> Optional<T> findDefaultService(final Class<T> serviceInterface) {
        for (T each : ShardingSphereServiceLoader.getServiceInstances(serviceInterface)) {
            if (!each.isDefault()) {
                continue;
            }
            // 默认实现使用独立的空属性，显式类型查找时传入的属性不会流入这里。
            each.init(new Properties());
            return Optional.of(each);
        }
        return Optional.empty();
    }
    
    /**
     * 将配置项的键和值转换为字符串，再交给 SPI 实现读取。空属性直接复用.
     *
     * @param props 调用方传入的初始化属性
     * @return 使用字符串键值的属性
     */
    private static Properties convertToStringTypedProperties(final Properties props) {
        if (props.isEmpty()) {
            return props;
        }
        Properties result = new Properties();
        props.forEach((key, value) -> result.setProperty(key.toString(), null == value ? null : value.toString()));
        return result;
    }
    
    /**
     * 用空属性取得可用实现。显式类型未命中时，三参数重载还会尝试默认提供者.
     *
     * @param serviceInterface 待查找的 SPI 接口
     * @param type 配置中声明的类型，空值表示查找默认实现
     * @param <T> SPI 接口的实现类型
     * @return 匹配的扩展或该接口的默认扩展
     */
    public static <T extends TypedSPI> T getService(final Class<T> serviceInterface, final Object type) {
        return getService(serviceInterface, type, new Properties());
    }
    
    /**
     * 先按显式类型查找，未命中时再次按默认类型查找。两条路径都为空才抛出 ServiceProviderNotFoundException.
     *
     * @param serviceInterface 待查找的 SPI 接口
     * @param type 配置中声明的类型，空值表示查找默认实现
     * @param props 传给显式匹配实现的初始化属性
     * @param <T> SPI 接口的实现类型
     * @return 已完成初始化的扩展
     */
    public static <T extends TypedSPI> T getService(final Class<T> serviceInterface, final Object type, final Properties props) {
        return findService(serviceInterface, type, props).orElseGet(() -> findService(serviceInterface, null, props).orElseThrow(() -> new ServiceProviderNotFoundException(serviceInterface, type)));
    }
    
    /**
     * 只检查注册项是否匹配。传入空类型时检查 isDefault()，此方法不会调用 init.
     *
     * @param serviceInterface 待查找的 SPI 接口
     * @param type 配置中声明的类型，空值表示查找默认实现
     * @param <T> SPI 接口的实现类型
     * @return 有任一匹配项时返回 true
     */
    public static <T extends TypedSPI> boolean containsService(final Class<T> serviceInterface, final Object type) {
        for (T each : ShardingSphereServiceLoader.getServiceInstances(serviceInterface)) {
            if (null == type ? each.isDefault() : matchesType(type, each)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 校验失败的分支使用 {@code ServiceProviderNotFoundException} 说明失败原因。
     * Check service.
     *
     * @param serviceInterface 需要查找的 SPI 接口 (typed SPI service interface)
     * @param type 类型 (type)
     * @param props 配置属性 (properties)
     * @param <T> SPI class type
     * @throws ServiceProviderNotFoundException service provider not found server exception
     */
    public static <T extends TypedSPI> void checkService(final Class<T> serviceInterface, final Object type, final Properties props) {
        for (T each : ShardingSphereServiceLoader.getServiceInstances(serviceInterface)) {
            if (matchesType(type, each)) {
                each.init(null == props ? new Properties() : convertToStringTypedProperties(props));
                return;
            }
        }
        throw new ServiceProviderNotFoundException(serviceInterface, type);
    }
    
    /**
     * 字符串主类型忽略大小写比较，其他主类型使用 equals。别名直接按实现返回的集合执行 contains.
     *
     * @param type 调用方传入的类型值
     * @param instance 当前遍历到的提供者
     * @return 主类型或别名匹配时返回 true
     */
    private static boolean matchesType(final Object type, final TypedSPI instance) {
        Object instanceType = instance.getType();
        if (null == instanceType) {
            return false;
        }
        if (instanceType instanceof String && type instanceof String) {
            return instanceType.toString().equalsIgnoreCase(type.toString()) || instance.getTypeAliases().contains(type);
        }
        return instanceType.equals(type) || instance.getTypeAliases().contains(type);
    }
}
