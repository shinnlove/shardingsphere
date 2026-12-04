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

package org.apache.shardingsphere.mcp.core.tool.handler;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.spi.ShardingSphereServiceLoader;
import org.apache.shardingsphere.mcp.api.MCPHandlerProvider;
import org.apache.shardingsphere.mcp.api.MCPRequestContext;
import org.apache.shardingsphere.mcp.api.capability.tool.MCPToolDescriptor;
import org.apache.shardingsphere.mcp.api.capability.tool.MCPToolHandler;
import org.apache.shardingsphere.mcp.api.payload.MCPSuccessPayload;
import org.apache.shardingsphere.mcp.core.context.MCPFeatureRuntimeRequestContext;
import org.apache.shardingsphere.mcp.core.handler.MCPRequestContextTypes;
import org.apache.shardingsphere.mcp.core.protocol.exception.UnsupportedToolException;
import org.apache.shardingsphere.mcp.support.descriptor.MCPDescriptorCatalogIndex;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 从 {@link #createRegisteredToolDefinitions} 可进入MCP 服务的处理逻辑。
 * Tool definition registry.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ToolDefinitionRegistry {
    
    private static final Map<String, MCPToolDefinition> REGISTERED_TOOL_DEFINITIONS;
    
    static {
        REGISTERED_TOOL_DEFINITIONS = createRegisteredToolDefinitions(
                ShardingSphereServiceLoader.getServiceInstances(MCPHandlerProvider.class).stream().flatMap(each -> each.getToolHandlers().stream()).toList());
        validateRegisteredToolDescriptors();
    }
    
    /**
     * 创建已注册工具定义集合.
     *
     * @param handlers handlers
     * @return 结果
     */
    private static Map<String, MCPToolDefinition> createRegisteredToolDefinitions(final Collection<MCPToolHandler<?>> handlers) {
        ShardingSpherePreconditions.checkNotEmpty(handlers, () -> new IllegalStateException("No tool handlers are registered."));
        Map<String, MCPToolDefinition> result = new LinkedHashMap<>(handlers.size(), 1F);
        for (MCPToolHandler<?> each : handlers) {
            String toolName = each.getToolName();
            ShardingSpherePreconditions.checkNotEmpty(toolName, () -> new IllegalArgumentException(String.format("Tool name is required for `%s`.", each.getClass().getName())));
            MCPRequestContextTypes.validateContextType(each.getContextType(), each.getClass());
            MCPToolDefinition previousDefinition = result.get(toolName);
            ShardingSpherePreconditions.checkState(null == previousDefinition, () -> new IllegalArgumentException(
                    String.format("Duplicate tool name `%s` with `%s` and `%s`.", toolName, previousDefinition.getHandler().getClass().getName(), each.getClass().getName())));
            result.put(toolName, createToolDefinition(toolName, each));
        }
        return result;
    }
    
    /**
     * 创建工具定义.构造过程使用 {@link MCPToolDefinition}.
     *
     * @param toolName 工具名称
     * @param handler 处理器
     * @return {@code MCPToolDefinition} 类型的结果
     */
    private static MCPToolDefinition createToolDefinition(final String toolName, final MCPToolHandler<?> handler) {
        MCPToolDescriptor descriptor = MCPDescriptorCatalogIndex.getRequiredToolDescriptor(toolName);
        return new MCPToolDefinition(descriptor, handler);
    }
    
    /**
     * 校验失败的分支使用 {@code IllegalStateException} 说明失败原因.
     */
    private static void validateRegisteredToolDescriptors() {
        for (MCPToolDescriptor each : MCPDescriptorCatalogIndex.getToolDescriptors()) {
            ShardingSpherePreconditions.checkState(REGISTERED_TOOL_DEFINITIONS.containsKey(each.getName()),
                    () -> new IllegalStateException(String.format("MCP tool descriptor `%s` has no registered handler.", each.getName())));
        }
    }
    
    /**
     * Get supported tool descriptors.
     *
     * @return supported tool descriptors
     */
    public static List<MCPToolDescriptor> getSupportedToolDescriptors() {
        return REGISTERED_TOOL_DEFINITIONS.values().stream().map(MCPToolDefinition::getDescriptor).toList();
    }
    
    /**
     * 取得工具定义。
     * Get tool definition.
     *
     * @param toolName 工具名称 (tool name)
     * @return tool definition
     */
    public static MCPToolDefinition getToolDefinition(final String toolName) {
        return Optional.ofNullable(REGISTERED_TOOL_DEFINITIONS.get(toolName)).orElseThrow(() -> new UnsupportedToolException(toolName));
    }
    
    /**
     * 处理 {@code dispatch} 时使用 {@link MCPToolArgumentContract}。
     * Dispatch tool call to tool definition.
     *
     * @param requestContext 请求上下文 (request context)
     * @param definition 定义 (tool definition)
     * @param arguments 参数列表 (tool arguments)
     * @return successful tool payload
     */
    public static MCPSuccessPayload dispatch(final MCPFeatureRuntimeRequestContext requestContext, final MCPToolDefinition definition, final Map<String, Object> arguments) {
        MCPToolDescriptor descriptor = definition.getDescriptor();
        new MCPToolArgumentContract(descriptor.getName(), descriptor.getInputSchema()).validate(arguments);
        return dispatch(requestContext, definition.getHandler(), arguments);
    }
    
    private static <T extends MCPRequestContext> MCPSuccessPayload dispatch(final MCPFeatureRuntimeRequestContext requestContext, final MCPToolHandler<T> handler,
                                                                            final Map<String, Object> arguments) {
        return handler.handle(handler.getContextType().cast(requestContext), arguments);
    }
}
