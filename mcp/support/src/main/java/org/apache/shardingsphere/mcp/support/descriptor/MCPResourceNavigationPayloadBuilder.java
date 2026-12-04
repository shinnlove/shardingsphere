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

package org.apache.shardingsphere.mcp.support.descriptor;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.mcp.api.capability.resource.MCPResourceDescriptor;
import org.apache.shardingsphere.mcp.api.capability.resource.MCPResourceURIVariables;
import org.apache.shardingsphere.mcp.support.protocol.MCPPayloadFieldNames;
import org.apache.shardingsphere.mcp.support.protocol.MCPResourceHintUtils;
import org.apache.shardingsphere.mcp.support.resource.MCPUriTemplate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 从 {@link #createParentResourceHint} 可进入MCP 服务的处理逻辑。
 * MCP resource navigation payload builder.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MCPResourceNavigationPayloadBuilder {
    
    /**
     * 取 {@code create} 的返回值作为本次调用结果。
     * Create navigation payload from a resource descriptor.
     *
     * @param descriptor 描述符 (resource descriptor)
     * @param uriVariables URI variables
     * @return navigation payload
     */
    public static Map<String, Object> create(final MCPResourceDescriptor descriptor, final MCPResourceURIVariables uriVariables) {
        return create(descriptor, uriVariables, "");
    }
    
    /**
     * 可在本方法内定位到 {@link MCPUriTemplate} 的构造表达式.
     * Create navigation payload from a resource descriptor and an explicit public parent URI template.
     *
     * @param descriptor 描述符 (resource descriptor)
     * @param uriVariables URI variables
     * @param parentUriTemplate public parent URI template
     * @return navigation payload
     */
    public static Map<String, Object> create(final MCPResourceDescriptor descriptor, final MCPResourceURIVariables uriVariables, final String parentUriTemplate) {
        Map<String, Object> result = new LinkedHashMap<>(2, 1F);
        new MCPUriTemplate(descriptor.getUriTemplate()).expandIfComplete(uriVariables)
                .ifPresent(optional -> result.put(MCPPayloadFieldNames.SELF_RESOURCE, MCPResourceHintUtils.create(optional, MCPDescriptorCatalogIndex.resolveResourceKind(optional), "inspect_self",
                        "Read this resource.", MCPPayloadFieldNames.SELF_RESOURCE)));
        if (!parentUriTemplate.isEmpty()) {
            Optional<String> parentUri = new MCPUriTemplate(parentUriTemplate).expandIfComplete(uriVariables);
            parentUri.ifPresent(optional -> result.put(MCPPayloadFieldNames.PARENT_RESOURCE, createParentResourceHint(optional)));
        }
        return result;
    }
    
    /**
     * 创建父级资源Hint.
     *
     * @param uri uri
     * @return 按键组织的结果映射
     */
    private static Map<String, Object> createParentResourceHint(final String uri) {
        return MCPResourceHintUtils.create(uri, MCPDescriptorCatalogIndex.resolveResourceKind(uri), "inspect_parent", "Read the parent resource.", MCPPayloadFieldNames.PARENT_RESOURCE);
    }
}
