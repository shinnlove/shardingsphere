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

package org.apache.shardingsphere.sql.parser.statement.core.segment.generic;

import java.util.Optional;

/**
 * 定义 SQL 解析中的扩展契约。可从实现 {@link org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.type.TypeSegment} 进入具体处理。
 * Owner available.
 *
 */
public interface OwnerAvailable {
    
    /**
     * 取得归属对象。
     * Get owner.
     *
     * @return owner
     */
    Optional<OwnerSegment> getOwner();
    
    /**
     * 设置归属对象。
     * Set owner.
     *
     * @param owner 限定该名称的对象 (owner)
     */
    void setOwner(OwnerSegment owner);
}
