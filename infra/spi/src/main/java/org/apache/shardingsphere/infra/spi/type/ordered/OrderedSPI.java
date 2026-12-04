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

import org.apache.shardingsphere.infra.spi.ShardingSphereSPI;

/**
 * 继承 {@link ShardingSphereSPI}，声明更具体的接口契约。
 * Ordered SPI.
 * 
 * @param <T> type
 */
public interface OrderedSPI<T> extends ShardingSphereSPI {
    
    /**
     * 提供该扩展参与有序服务匹配时的顺序。
     * Get order of load.
     *
     * @return load order
     */
    int getOrder();
    
    /**
     * 返回该扩展处理的目标类型，供按类型选择实现。
     * Get type class.
     *
     * @return type class
     */
    Class<T> getTypeClass();
}
