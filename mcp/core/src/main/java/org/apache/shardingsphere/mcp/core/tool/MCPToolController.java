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

package org.apache.shardingsphere.mcp.core.tool;

import org.apache.shardingsphere.mcp.api.payload.MCPSuccessPayload;
import org.apache.shardingsphere.mcp.core.context.MCPFeatureRuntimeRequestContext;
import org.apache.shardingsphere.mcp.core.context.MCPRuntimeContext;
import org.apache.shardingsphere.mcp.core.protocol.exception.UnsupportedToolException;
import org.apache.shardingsphere.mcp.core.session.MCPSessionExecutionCoordinator;
import org.apache.shardingsphere.mcp.core.tool.handler.MCPToolDefinition;
import org.apache.shardingsphere.mcp.core.tool.handler.ToolDefinitionRegistry;

import java.util.Map;

/**
 * MCP 服务中的{@code MCPToolController}，保存{@code runtimeContext}、{@code toolCallLimiter}、{@code sessionExecutionCoordinator}。
 * MCP tool controller.
 */
public final class MCPToolController {
    
    private final MCPRuntimeContext runtimeContext;
    
    private final MCPToolCallLimiter toolCallLimiter;
    
    private final MCPSessionExecutionCoordinator sessionExecutionCoordinator;
    
    /**
     * 初始化 {@code toolCallLimiter}，由 {@code MCPToolCallLimiter} 承担该对象内的相应职责.
     *
     * @param runtimeContext runtime context
     */
    public MCPToolController(final MCPRuntimeContext runtimeContext) {
        this.runtimeContext = runtimeContext;
        toolCallLimiter = new MCPToolCallLimiter();
        runtimeContext.getSessionManager().addSessionCloseListener(toolCallLimiter::releaseSession);
        sessionExecutionCoordinator = new MCPSessionExecutionCoordinator(runtimeContext.getSessionManager());
    }
    
    /**
     * Handle tool call.
     *
     * @param sessionId session identifier
     * @param toolName tool name
     * @param arguments tool arguments
     * @return successful tool payload
     * @throws UnsupportedToolException unsupported tool exception
     */
    public MCPSuccessPayload handle(final String sessionId, final String toolName, final Map<String, Object> arguments) {
        return handle(sessionId, ToolDefinitionRegistry.getToolDefinition(toolName), arguments);
    }
    
    /**
     * 可在本方法内定位到 {@link MCPFeatureRuntimeRequestContext} 的构造表达式.
     * Handle tool call.
     *
     * @param sessionId 会话标识 (session identifier)
     * @param toolDefinition 工具定义 (tool definition)
     * @param arguments 参数列表 (tool arguments)
     * @return successful tool payload
     */
    public MCPSuccessPayload handle(final String sessionId, final MCPToolDefinition toolDefinition, final Map<String, Object> arguments) {
        return sessionExecutionCoordinator.executeWithSessionLock(sessionId, () -> {
            toolCallLimiter.acquire(sessionId, toolDefinition.getDescriptor().getName());
            return ToolDefinitionRegistry.dispatch(new MCPFeatureRuntimeRequestContext(runtimeContext,
                    runtimeContext.getSessionManager().getRequiredSessionIdentity(sessionId)), toolDefinition, arguments);
        });
    }
}
