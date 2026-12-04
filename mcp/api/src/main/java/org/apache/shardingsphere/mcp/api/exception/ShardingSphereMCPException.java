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

package org.apache.shardingsphere.mcp.api.exception;

import org.apache.shardingsphere.infra.exception.external.ShardingSphereExternalException;

/**
 * 在 MCP 服务 路径上报告 {@code ShardingSphereMCP} 错误。
 * ShardingSphere MCP exception.
 */
public abstract class ShardingSphereMCPException extends ShardingSphereExternalException {
    
    private static final long serialVersionUID = -4717990456012914364L;
    
    /**
     * 把错误信息传给 {@code ShardingSphereExternalException}，使捕获方可读取这次失败的信息.
     *
     * @param message 消息
     */
    protected ShardingSphereMCPException(final String message) {
        super(message);
    }
    
    /**
     * 把错误信息传给 {@code ShardingSphereExternalException}，使捕获方可读取这次失败的信息.
     *
     * @param message 消息
     * @param cause cause
     */
    protected ShardingSphereMCPException(final String message, final Exception cause) {
        super(message, cause);
    }
}
