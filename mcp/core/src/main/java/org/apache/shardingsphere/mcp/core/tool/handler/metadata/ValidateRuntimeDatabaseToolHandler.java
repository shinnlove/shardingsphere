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

package org.apache.shardingsphere.mcp.core.tool.handler.metadata;

import org.apache.shardingsphere.mcp.api.capability.tool.MCPToolHandler;
import org.apache.shardingsphere.mcp.api.payload.MCPSuccessPayload;
import org.apache.shardingsphere.mcp.core.tool.payload.RuntimeDatabaseValidationPayload;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;
import org.apache.shardingsphere.mcp.support.database.tool.request.RuntimeDatabaseValidationRequest;
import org.apache.shardingsphere.mcp.support.database.tool.service.RuntimeDatabaseValidationService;
import org.apache.shardingsphere.mcp.support.descriptor.CoreToolNames;

import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.mcp.core.handler.core.CoreHandlerProvider#getToolHandlers} 构造。调用方可通过 {@link MCPToolHandler} 的契约使用该实现。
 * Handler for runtime database validation tool.
 */
public final class ValidateRuntimeDatabaseToolHandler implements MCPToolHandler<MCPFeatureRequestContext> {
    
    private final RuntimeDatabaseValidationService validationService = new RuntimeDatabaseValidationService();
    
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
     * 工具注册名为 {@code CoreToolNames.VALIDATE_RUNTIME_DATABASE}.
     *
     * @see MCPToolHandler#getToolName
     */
    @Override
    public String getToolName() {
        return CoreToolNames.VALIDATE_RUNTIME_DATABASE;
    }
    
    /**
     * 此方法实现 {@link MCPToolHandler#handle} 定义的契约.
     */
    @Override
    public MCPSuccessPayload handle(final MCPFeatureRequestContext requestContext, final Map<String, Object> arguments) {
        return RuntimeDatabaseValidationPayload.from(
                validationService.validate(RuntimeDatabaseValidationRequest.from(arguments), requestContext::findRuntimeDatabaseConfiguration));
    }
}
