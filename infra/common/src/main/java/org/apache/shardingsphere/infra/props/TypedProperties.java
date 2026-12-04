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

package org.apache.shardingsphere.infra.props;

import lombok.Getter;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.props.exception.TypedPropertiesServerException;
import org.apache.shardingsphere.infra.props.exception.TypedPropertyValueException;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Properties;

/**
 * {@code TypedProperties}，保存配置属性、{@code cache}。
 * Typed properties with a specified enum.
 * 
 * @param <E> type of enum
 */
public abstract class TypedProperties<E extends Enum<?> & TypedPropertyKey> {
    
    /** 配置属性.  */
    @Getter
    private final Properties props;
    
    private final Map<E, TypedPropertyValue> cache;
    
    /**
     * 由 {@code preload(keyClass)} 初始化 {@code cache}.
     *
     * @param keyClass 键类型
     * @param props 配置属性
     */
    protected TypedProperties(final Class<E> keyClass, final Properties props) {
        this.props = null == props ? new Properties() : props;
        cache = preload(keyClass);
    }
    
    /**
     * 本方法的异常处理涉及 {@code TypedPropertiesServerException}，可从抛出位置向上查看原始失败原因.
     *
     * @param keyClass 键类型
     * @return 结果
     */
    private Map<E, TypedPropertyValue> preload(final Class<E> keyClass) {
        E[] enumConstants = keyClass.getEnumConstants();
        Map<E, TypedPropertyValue> result = new HashMap<>(enumConstants.length, 1F);
        Collection<String> errorMessages = new LinkedList<>();
        for (E each : enumConstants) {
            TypedPropertyValue value = null;
            try {
                Object propsValue = props.getOrDefault(each.getKey(), each.getDefaultValue());
                value = new TypedPropertyValue(each, null == propsValue ? "" : propsValue.toString());
            } catch (final TypedPropertyValueException ex) {
                errorMessages.add(ex.getMessage());
            }
            result.put(each, value);
        }
        ShardingSpherePreconditions.checkState(errorMessages.isEmpty(), () -> new TypedPropertiesServerException(errorMessages));
        return result;
    }
    
    /**
     * 取得值。
     * Get property value.
     *
     * @param key 键 (property key)
     * @param <T> class type of return value
     * @return property value
     */
    @SuppressWarnings("unchecked")
    public final <T> T getValue(final E key) {
        return (T) cache.get(key).getValue();
    }
}
