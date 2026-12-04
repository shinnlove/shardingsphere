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

package org.apache.shardingsphere.mcp.api.capability.completion;

import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * MCP 服务中的{@code MCPCompletionRequest}，保存{@code descriptor}、{@code argumentName}、{@code contextArguments}。
 * MCP completion request.
 */
@Getter
public final class MCPCompletionRequest {
    
    private final MCPCompletionTargetDescriptor descriptor;
    
    private final String argumentName;
    
    private final Map<String, String> contextArguments;
    
    /**
     * 初始化 {@code contextArguments}，由 {@code LinkedHashMap<>} 承担该对象内的相应职责。
     * Create an MCP completion request with a snapshot of the supplied context arguments.
     *
     * @param descriptor 描述符 (completion target descriptor)
     * @param argumentName 参数名称 (argument name)
     * @param contextArguments 上下文参数列表 (completion context arguments)
     */
    public MCPCompletionRequest(final MCPCompletionTargetDescriptor descriptor, final String argumentName, final Map<String, String> contextArguments) {
        this.descriptor = descriptor;
        this.argumentName = argumentName;
        this.contextArguments = new LinkedHashMap<>(contextArguments);
    }
}
