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

package org.apache.shardingsphere.mcp.feature.readwritesplitting.resource.handler;

import org.apache.shardingsphere.mcp.api.capability.resource.MCPResourceHandler;
import org.apache.shardingsphere.mcp.api.capability.resource.MCPResourceURIVariables;
import org.apache.shardingsphere.mcp.api.payload.MCPSuccessPayload;
import org.apache.shardingsphere.mcp.feature.readwritesplitting.ReadwriteSplittingFeatureDefinition;
import org.apache.shardingsphere.mcp.feature.readwritesplitting.tool.service.ReadwriteSplittingInspectionService;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;
import org.apache.shardingsphere.mcp.support.descriptor.MCPDescriptorCatalogIndex;
import org.apache.shardingsphere.mcp.support.descriptor.MCPResourceNavigationPayloadBuilder;
import org.apache.shardingsphere.mcp.support.protocol.payload.MCPItemsPayload;

/**
 * 由 {@link org.apache.shardingsphere.mcp.feature.readwritesplitting.ReadwriteSplittingMCPHandlerProvider#getResourceHandlers} 构造。调用方可通过 {@link MCPResourceHandler} 的契约使用该实现。
 * Readwrite-splitting single rule status handler.
 */
public final class ReadwriteSplittingRuleStatusHandler implements MCPResourceHandler<MCPFeatureRequestContext> {
    
    private final ReadwriteSplittingInspectionService inspectionService = new ReadwriteSplittingInspectionService();
    
    /**
     * 匹配的上下文类型为 {@code MCPFeatureRequestContext.class}.
     *
     * @see MCPResourceHandler#getContextType
     */
    @Override
    public Class<MCPFeatureRequestContext> getContextType() {
        return MCPFeatureRequestContext.class;
    }
    
    /**
     * 资源的 URI 模板为 {@code ReadwriteSplittingFeatureDefinition.RULE_STATUS_RESOURCE_URI}.
     *
     * @see MCPResourceHandler#getResourceUriTemplate
     */
    @Override
    public String getResourceUriTemplate() {
        return ReadwriteSplittingFeatureDefinition.RULE_STATUS_RESOURCE_URI;
    }
    
    /**
     * 在处理过程中构造 {@link MCPItemsPayload}.
     *
     * @see MCPResourceHandler#handle
     */
    @Override
    public MCPSuccessPayload handle(final MCPFeatureRequestContext requestContext, final MCPResourceURIVariables uriVariables) {
        return new MCPItemsPayload(inspectionService.queryRuleStatus(requestContext.getQueryFacade(), uriVariables.getValue("database"), uriVariables.getValue("rule")),
                MCPResourceNavigationPayloadBuilder.create(
                        MCPDescriptorCatalogIndex.getRequiredResourceDescriptor(getResourceUriTemplate()), uriVariables, ReadwriteSplittingFeatureDefinition.STATUS_RESOURCE_URI));
    }
}
