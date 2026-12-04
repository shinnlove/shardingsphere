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

package org.apache.shardingsphere.mcp.core.resource.handler.capability;

import org.apache.shardingsphere.mcp.api.MCPRequestContext;
import org.apache.shardingsphere.mcp.api.capability.resource.MCPResourceHandler;
import org.apache.shardingsphere.mcp.api.capability.resource.MCPResourceURIVariables;
import org.apache.shardingsphere.mcp.api.payload.MCPSuccessPayload;
import org.apache.shardingsphere.mcp.support.database.capability.SupportedMCPStatement;
import org.apache.shardingsphere.mcp.support.descriptor.MCPDescriptorCatalogIndex;
import org.apache.shardingsphere.mcp.support.protocol.payload.MCPMapPayload;

import java.util.Set;

/**
 * 由 {@link org.apache.shardingsphere.mcp.core.handler.core.CoreResourceHandlers#addTopLevelHandlers} 构造。调用方可通过 {@link MCPResourceHandler} 的契约使用该实现。
 * Handler for server capabilities resource URI.
 */
public final class ServerCapabilitiesHandler implements MCPResourceHandler<MCPRequestContext> {
    
    private static final String URI_PATTERN = "shardingsphere://capabilities";
    
    /**
     * 匹配的上下文类型为 {@code MCPRequestContext.class}.
     *
     * @see MCPResourceHandler#getContextType
     */
    @Override
    public Class<MCPRequestContext> getContextType() {
        return MCPRequestContext.class;
    }
    
    /**
     * 资源的 URI 模板为 {@code URI_PATTERN}.
     *
     * @see MCPResourceHandler#getResourceUriTemplate
     */
    @Override
    public String getResourceUriTemplate() {
        return URI_PATTERN;
    }
    
    /**
     * 创建 {@link MCPMapPayload} 作为返回值.
     *
     * @see MCPResourceHandler#handle
     */
    @Override
    public MCPSuccessPayload handle(final MCPRequestContext handlerContext, final MCPResourceURIVariables uriVariables) {
        return new MCPMapPayload(MCPDescriptorCatalogIndex.createCapabilityPayload(Set.of(SupportedMCPStatement.values())));
    }
}
