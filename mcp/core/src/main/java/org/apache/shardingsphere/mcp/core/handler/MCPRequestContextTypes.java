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

package org.apache.shardingsphere.mcp.core.handler;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.mcp.api.MCPRequestContext;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;

/**
 * 从 {@link #validateContextType} 可进入MCP 服务的处理逻辑。
 * MCP request context type utilities.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MCPRequestContextTypes {
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}。
     * Validate request context type.
     *
     * @param contextType 上下文类型 (context type)
     * @param handlerType 处理器类型 (handler type)
     */
    public static void validateContextType(final Class<?> contextType, final Class<?> handlerType) {
        ShardingSpherePreconditions.checkState(isSupportedContextType(contextType),
                () -> new IllegalArgumentException(String.format("Unsupported request context type `%s` for `%s`.", contextType.getName(), handlerType.getName())));
    }
    
    private static boolean isSupportedContextType(final Class<?> contextType) {
        return MCPRequestContext.class == contextType || MCPFeatureRequestContext.class == contextType;
    }
}
