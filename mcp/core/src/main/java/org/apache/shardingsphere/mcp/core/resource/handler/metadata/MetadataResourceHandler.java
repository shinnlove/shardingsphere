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

package org.apache.shardingsphere.mcp.core.resource.handler.metadata;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.mcp.api.capability.resource.MCPResourceDescriptor;
import org.apache.shardingsphere.mcp.api.capability.resource.MCPResourceHandler;
import org.apache.shardingsphere.mcp.api.capability.resource.MCPResourceURIVariables;
import org.apache.shardingsphere.mcp.api.payload.MCPSuccessPayload;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;
import org.apache.shardingsphere.mcp.support.descriptor.MCPDescriptorCatalogIndex;
import org.apache.shardingsphere.mcp.support.descriptor.ShardingSphereMCPResourceMetadata;

import java.util.List;
import java.util.function.BiFunction;

/**
 * 由 {@link org.apache.shardingsphere.mcp.core.handler.core.CoreResourceHandlers#createMetadataResourceHandler} 构造。调用方可通过 {@link MCPResourceHandler} 的契约使用该实现。
 * Metadata resource handler backed by one metadata loader function.
 */
@RequiredArgsConstructor
public final class MetadataResourceHandler implements MCPResourceHandler<MCPFeatureRequestContext> {
    
    private final String uriTemplate;
    
    private final BiFunction<MCPFeatureRequestContext, MCPResourceURIVariables, List<?>> metadataLoader;
    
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
     * 资源的 URI 模板为 {@code uriTemplate}.
     *
     * @see MCPResourceHandler#getResourceUriTemplate
     */
    @Override
    public String getResourceUriTemplate() {
        return uriTemplate;
    }
    
    /**
     * 本方法包含 {@link MetadataResourcePayloadMapper}、{@link MetadataResourceResponseFactory} 的构造逻辑.
     *
     * @see MCPResourceHandler#handle
     */
    @Override
    public MCPSuccessPayload handle(final MCPFeatureRequestContext requestContext, final MCPResourceURIVariables uriVariables) {
        List<?> items = metadataLoader.apply(requestContext, uriVariables);
        MCPResourceDescriptor descriptor = MCPDescriptorCatalogIndex.getRequiredResourceDescriptor(uriTemplate);
        ShardingSphereMCPResourceMetadata metadata = MCPDescriptorCatalogIndex.getRequiredShardingSphereResourceMetadata(descriptor.getUriTemplate());
        boolean detailResource = "detail".equals(metadata.getResourceKind());
        List<?> payloadItems = new MetadataResourcePayloadMapper(requestContext.getMetadataQueryFacade(), uriVariables, detailResource).map(metadata, items);
        return new MetadataResourceResponseFactory().create(requestContext, uriVariables, descriptor, metadata, payloadItems);
    }
    
}
