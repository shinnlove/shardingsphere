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

import com.google.common.base.Strings;
import lombok.Getter;
import org.apache.shardingsphere.infra.props.exception.TypedPropertyValueException;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPI;
import org.apache.shardingsphere.infra.spi.type.typed.TypedSPILoader;

/**
 * 由 {@link TypedProperties#preload} 构造。
 * Typed property value.
 */
@Getter
public final class TypedPropertyValue {
    
    private final Object value;
    
    /**
     * 由 {@code createTypedValue(key, value)} 初始化 {@code value}.
     *
     * @param key 键
     * @param value 值
     * @throws TypedPropertyValueException 处理过程中抛出此异常
     */
    public TypedPropertyValue(final TypedPropertyKey key, final String value) throws TypedPropertyValueException {
        this.value = createTypedValue(key, value);
    }
    
    /**
     * 本方法的异常处理涉及 {@code TypedPropertyValueException}，可从抛出位置向上查看原始失败原因.
     *
     * @param key 键
     * @param value 值
     * @return 值
     * @throws TypedPropertyValueException 处理过程中抛出此异常
     */
    private Object createTypedValue(final TypedPropertyKey key, final String value) throws TypedPropertyValueException {
        if (boolean.class == key.getType() || Boolean.class == key.getType()) {
            return Boolean.valueOf(value);
        }
        try {
            if (int.class == key.getType() || Integer.class == key.getType()) {
                return Integer.valueOf(value);
            }
            if (long.class == key.getType() || Long.class == key.getType()) {
                return Long.valueOf(value);
            }
            if (float.class == key.getType() || Float.class == key.getType()) {
                return Float.valueOf(value);
            }
            if (double.class == key.getType() || Double.class == key.getType()) {
                return Double.valueOf(value);
            }
        } catch (final NumberFormatException ignored) {
            throw new TypedPropertyValueException(key, value);
        }
        if (Enum.class.isAssignableFrom(key.getType())) {
            return getEnumValue(key, value);
        }
        if (TypedSPI.class.isAssignableFrom(key.getType())) {
            return getTypedSPI(key, value);
        }
        return value;
    }
    
    /**
     * 异常分支抛出 {@code TypedPropertyValueException}.
     *
     * @param key 键
     * @param value 值
     * @return {@code Enum<?>} 类型的结果
     * @throws TypedPropertyValueException 处理过程中抛出此异常
     */
    private Enum<?> getEnumValue(final TypedPropertyKey key, final String value) throws TypedPropertyValueException {
        try {
            return (Enum<?>) key.getType().getMethod("valueOf", String.class).invoke(null, value.toUpperCase());
        } catch (final ReflectiveOperationException | IllegalArgumentException ignored) {
            throw new TypedPropertyValueException(key, value);
        }
    }
    
    /**
     * 取得按类型标识选择的扩展.
     *
     * @param key 键
     * @param value 值
     * @return 按类型标识选择的扩展
     */
    @SuppressWarnings("unchecked")
    private TypedSPI getTypedSPI(final TypedPropertyKey key, final String value) {
        return Strings.isNullOrEmpty(value) ? null : TypedSPILoader.getService((Class<? extends TypedSPI>) key.getType(), value);
    }
}
