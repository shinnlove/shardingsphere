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

import org.apache.shardingsphere.infra.spi.ShardingSphereSPI;

import java.util.Collection;
import java.util.Collections;
import java.util.Properties;

/**
 * 定义 扩展契约。本模块的子类型见 {@link org.apache.shardingsphere.infra.spi.type.typed.plugin.PluginTypeAndClassMapper}。
 * Typed SPI.
 */
public interface TypedSPI extends ShardingSphereSPI {
    
    /**
     * 此初始化钩子为空，不读取传入配置，也不修改当前对象.
     * Initialize SPI.
     *
     * @param props 配置属性 (properties to be initialized)
     */
    default void init(final Properties props) {
    }
    
    /**
     * 取得类型。
     * Get type.
     *
     * @return type
     */
    Object getType();
    
    /**
     * 取 {@code Collections.emptyList} 的返回值作为本次调用结果。
     * Get type aliases.
     *
     * @return type aliases
     */
    default Collection<Object> getTypeAliases() {
        return Collections.emptyList();
    }
    
    /**
     * 此实现对 {@code isDefault} 的判断固定为 {@code false}。
     * Judge whether default service provider.
     *
     * @return is default service provider or not
     */
    default boolean isDefault() {
        return false;
    }
}
