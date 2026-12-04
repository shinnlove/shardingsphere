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

package org.apache.shardingsphere.mcp.core.context;

import lombok.AccessLevel;
import lombok.Getter;
import org.apache.shardingsphere.mcp.api.session.MCPSessionIdentity;
import org.apache.shardingsphere.mcp.api.transport.MCPTransportType;
import org.apache.shardingsphere.mcp.core.session.MCPSessionManager;
import org.apache.shardingsphere.mcp.core.tool.handler.execute.MCPSQLExecutionFacade;
import org.apache.shardingsphere.mcp.core.workflow.WorkflowProxyQueryService;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;
import org.apache.shardingsphere.mcp.support.database.capability.MCPDatabaseCapabilityProvider;
import org.apache.shardingsphere.mcp.support.database.metadata.context.RequestScopedMetadataContext;
import org.apache.shardingsphere.mcp.support.database.metadata.jdbc.RuntimeDatabaseConfiguration;
import org.apache.shardingsphere.mcp.support.database.metadata.query.MetadataQueryService;
import org.apache.shardingsphere.mcp.support.database.spi.MCPFeatureCapabilityFacade;
import org.apache.shardingsphere.mcp.support.database.spi.MCPFeatureExecutionFacade;
import org.apache.shardingsphere.mcp.support.database.spi.MCPFeatureQueryFacade;
import org.apache.shardingsphere.mcp.support.database.spi.MCPMetadataQueryFacade;
import org.apache.shardingsphere.mcp.support.workflow.WorkflowSessionContext;

import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.mcp.core.completion.MCPCompletionService#complete} 创建，用于在该次处理过程中传递上下文。
 * MCP feature runtime request context.
 */
@Getter
public final class MCPFeatureRuntimeRequestContext implements MCPFeatureRequestContext {
    
    private final MCPSessionIdentity sessionIdentity;
    
    private final MCPTransportType activeTransport;
    
    @Getter(AccessLevel.NONE)
    private final MCPDatabaseCapabilityProvider databaseCapabilityProvider;
    
    @Getter(AccessLevel.NONE)
    private final Map<String, RuntimeDatabaseConfiguration> runtimeDatabases;
    
    private final WorkflowSessionContext workflowSessionContext;
    
    private final MCPMetadataQueryFacade metadataQueryFacade;
    
    private final MCPFeatureExecutionFacade executionFacade;
    
    private final MCPFeatureQueryFacade queryFacade;
    
    /**
     * 初始化 {@code executionFacade}，由 {@code MCPSQLExecutionFacade} 承担该对象内的相应职责.
     *
     * @param runtimeContext runtime context
     * @param sessionIdentity session identity
     */
    public MCPFeatureRuntimeRequestContext(final MCPRuntimeContext runtimeContext, final MCPSessionIdentity sessionIdentity) {
        this.sessionIdentity = sessionIdentity;
        activeTransport = runtimeContext.getActiveTransport();
        databaseCapabilityProvider = runtimeContext.getDatabaseCapabilityProvider();
        MCPSessionManager sessionManager = runtimeContext.getSessionManager();
        runtimeDatabases = sessionManager.getTransactionResourceManager().getRuntimeDatabases();
        workflowSessionContext = runtimeContext.getWorkflowSessionContext(sessionIdentity.getSessionId());
        metadataQueryFacade = new MetadataQueryService(databaseCapabilityProvider, new RequestScopedMetadataContext(runtimeDatabases, databaseCapabilityProvider));
        executionFacade = new MCPSQLExecutionFacade(databaseCapabilityProvider, sessionManager);
        queryFacade = new WorkflowProxyQueryService(sessionManager, databaseCapabilityProvider);
    }
    
    /**
     * 返回当前保存的 {@code databaseCapabilityProvider}.
     *
     * @see MCPFeatureRequestContext#getCapabilityFacade
     */
    @Override
    public MCPFeatureCapabilityFacade getCapabilityFacade() {
        return databaseCapabilityProvider;
    }
    
    /**
     * 使用 Optional 表示查找结果.底层值为空时返回 Optional.empty().
     *
     * @see MCPFeatureRequestContext#findRuntimeDatabaseConfiguration
     */
    @Override
    public Optional<RuntimeDatabaseConfiguration> findRuntimeDatabaseConfiguration(final String databaseName) {
        return Optional.ofNullable(runtimeDatabases.get(databaseName));
    }
    
}
