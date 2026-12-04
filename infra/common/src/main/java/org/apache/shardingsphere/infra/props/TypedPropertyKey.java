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

/**
 * 定义 扩展契约。可从实现 {@link org.apache.shardingsphere.infra.hint.SQLHintPropertiesKey} 进入具体处理。
 * Typed property key.
 */
public interface TypedPropertyKey {
    
    /**
     * 取得键。
     * Get property key.
     *
     * @return property key
     */
    String getKey();
    
    /**
     * 取得默认值。
     * Get default property value.
     *
     * @return default property value
     */
    String getDefaultValue();
    
    /**
     * 取得类型。
     * Get property type.
     *
     * @return property type
     */
    Class<?> getType();
}
