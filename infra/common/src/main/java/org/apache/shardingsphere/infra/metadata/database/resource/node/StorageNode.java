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

package org.apache.shardingsphere.infra.metadata.database.resource.node;

import com.google.common.base.Objects;
import lombok.Getter;

/**
 * 由 {@link StorageNodeAggregator#aggregateDataSources} 构造。
 * Storage node.
 */
@Getter
public final class StorageNode {
    
    private final String name;
    
    private final boolean instanceStorageNode;
    
    public StorageNode(final String name) {
        this.name = name;
        instanceStorageNode = false;
    }
    
    /**
     * 由 {@code String.format("%s_%s_%s", hostname, port, username)} 初始化 {@code name}.
     *
     * @param hostname hostname
     * @param port 端口号
     * @param username 用户名
     */
    public StorageNode(final String hostname, final int port, final String username) {
        name = String.format("%s_%s_%s", hostname, port, username);
        instanceStorageNode = true;
    }
    
    /**
     * 以 {@code obj instanceof StorageNode && ((StorageNode) obj).name.equalsIgnoreCase(name)} 的结果判断当前条件.
     */
    @Override
    public boolean equals(final Object obj) {
        return obj instanceof StorageNode && ((StorageNode) obj).name.equalsIgnoreCase(name);
    }
    
    @Override
    public int hashCode() {
        return Objects.hashCode(name.toUpperCase());
    }
    
    /**
     * 返回名称.
     */
    @Override
    public String toString() {
        return name;
    }
}
