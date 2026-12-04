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

package org.apache.shardingsphere.mcp.core.tool.handler.workflow;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.mcp.api.capability.tool.MCPToolHandler;
import org.apache.shardingsphere.mcp.api.payload.MCPSuccessPayload;
import org.apache.shardingsphere.mcp.core.tool.request.MCPToolArguments;
import org.apache.shardingsphere.mcp.core.workflow.WorkflowRuntimeDefinitionRegistry;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;
import org.apache.shardingsphere.mcp.support.protocol.payload.MCPMapPayload;
import org.apache.shardingsphere.mcp.support.workflow.WorkflowSessionContext;
import org.apache.shardingsphere.mcp.support.workflow.descriptor.WorkflowToolDescriptors;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowContextSnapshot;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowFieldNames;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowValidationSupport;
import org.apache.shardingsphere.mcp.support.workflow.spi.MCPWorkflowRuntimeHandler;

import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.mcp.core.handler.core.CoreHandlerProvider#getToolHandlers} 构造。调用方可通过 {@link MCPToolHandler} 的契约使用该实现。
 * Generic workflow validation tool handler.
 */
@RequiredArgsConstructor
public final class WorkflowValidationToolHandler implements MCPToolHandler<MCPFeatureRequestContext> {
    
    private final WorkflowValidationSupport validationSupport = new WorkflowValidationSupport();
    
    private final WorkflowRuntimeDefinitionRegistry workflowRuntimeDefinitionRegistry;
    
    /**
     * 匹配的上下文类型为 {@code MCPFeatureRequestContext.class}.
     *
     * @see MCPToolHandler#getContextType
     */
    @Override
    public Class<MCPFeatureRequestContext> getContextType() {
        return MCPFeatureRequestContext.class;
    }
    
    /**
     * 工具注册名为 {@code WorkflowToolDescriptors.VALIDATE_TOOL_NAME}.
     *
     * @see MCPToolHandler#getToolName
     */
    @Override
    public String getToolName() {
        return WorkflowToolDescriptors.VALIDATE_TOOL_NAME;
    }
    
    /**
     * 本方法包含 {@link MCPToolArguments}、{@link MCPMapPayload} 的构造逻辑.
     *
     * @see MCPToolHandler#handle
     */
    @Override
    public MCPSuccessPayload handle(final MCPFeatureRequestContext requestContext, final Map<String, Object> arguments) {
        MCPToolArguments toolArguments = new MCPToolArguments(arguments);
        WorkflowSessionContext workflowSessionContext = requestContext.getWorkflowSessionContext();
        WorkflowContextSnapshot snapshot = workflowSessionContext.getRequired(toolArguments.getStringArgument(WorkflowFieldNames.PLAN_ID));
        MCPWorkflowRuntimeHandler runtimeHandler = workflowRuntimeDefinitionRegistry.getRequired(snapshot).getRuntimeHandler();
        return new MCPMapPayload(validationSupport.validateAndFinalize(workflowSessionContext, requestContext.getSessionIdentity().getSessionId(), snapshot,
                () -> runtimeHandler.validate(snapshot, requestContext.getQueryFacade())));
    }
    
}
