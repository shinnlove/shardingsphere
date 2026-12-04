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

package org.apache.shardingsphere.mcp.bootstrap.transport.server.stdio;

import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.server.McpSyncServer;
import org.apache.shardingsphere.mcp.bootstrap.transport.MCPTransportJsonMapperFactory;
import org.apache.shardingsphere.mcp.bootstrap.transport.server.MCPRuntimeServer;
import org.apache.shardingsphere.mcp.bootstrap.transport.server.MCPSyncServerFactory;
import org.apache.shardingsphere.mcp.core.context.MCPRuntimeContext;

/**
 * 由 {@link org.apache.shardingsphere.mcp.bootstrap.MCPRuntimeLauncher#launch} 构造。调用方可通过 {@link MCPRuntimeServer} 的契约使用该实现。
 * SDK-backed STDIO MCP server.
 */
public final class StdioMCPServer implements MCPRuntimeServer {
    
    private final MCPSyncServerFactory syncServerFactory;
    
    private final SessionManagedStdioTransportProvider transportProvider;
    
    private McpSyncServer syncServer;
    
    /**
     * 初始化 {@code syncServerFactory}，由 {@code MCPSyncServerFactory} 承担该对象内的相应职责.
     *
     * @param runtimeContext runtime context
     */
    public StdioMCPServer(final MCPRuntimeContext runtimeContext) {
        McpJsonMapper jsonMapper = MCPTransportJsonMapperFactory.create();
        syncServerFactory = new MCPSyncServerFactory(runtimeContext, jsonMapper);
        transportProvider = new SessionManagedStdioTransportProvider(runtimeContext.getSessionManager(), jsonMapper);
    }
    
    /**
     * 在此实现中调用 {@code create}.
     *
     * @see MCPRuntimeServer#start
     */
    @Override
    public void start() {
        if (null == syncServer) {
            syncServer = syncServerFactory.create(transportProvider);
        }
    }
    
    /**
     * 在此实现中调用 {@code closeGracefully}.
     *
     * @see MCPRuntimeServer#stop
     */
    @Override
    public void stop() {
        if (null != syncServer) {
            syncServer.closeGracefully();
            syncServer = null;
        }
    }
}
