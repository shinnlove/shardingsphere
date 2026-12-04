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
import io.modelcontextprotocol.json.TypeRef;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema.JSONRPCMessage;
import io.modelcontextprotocol.spec.McpServerSession;
import io.modelcontextprotocol.spec.McpServerTransport;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.mcp.api.session.MCPSessionIdentity;
import org.apache.shardingsphere.mcp.bootstrap.transport.MCPTransportConstants;
import org.apache.shardingsphere.mcp.core.session.MCPSessionExecutionCoordinator;
import org.apache.shardingsphere.mcp.core.session.MCPSessionManager;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * MCP 服务中的{@code SessionManagedStdioTransportProvider}，保存{@code sessionManager}、{@code sessionExecutionCoordinator}.
 */
final class SessionManagedStdioTransportProvider extends StdioServerTransportProvider {
    
    private final MCPSessionManager sessionManager;
    
    private final MCPSessionExecutionCoordinator sessionExecutionCoordinator;
    
    /**
     * 初始化 {@code sessionExecutionCoordinator}，由 {@code MCPSessionExecutionCoordinator} 承担该对象内的相应职责.
     *
     * @param sessionManager session manager
     * @param jsonMapper json mapper
     */
    SessionManagedStdioTransportProvider(final MCPSessionManager sessionManager, final McpJsonMapper jsonMapper) {
        super(jsonMapper);
        this.sessionManager = sessionManager;
        sessionExecutionCoordinator = new MCPSessionExecutionCoordinator(sessionManager);
    }
    
    @Override
    public List<String> protocolVersions() {
        return MCPTransportConstants.SUPPORTED_PROTOCOL_VERSIONS;
    }
    
    /**
     * 实现中调用 {@code setSessionFactory}.
     */
    @Override
    public void setSessionFactory(final McpServerSession.Factory sessionFactory) {
        super.setSessionFactory(transport -> createManagedSession(sessionFactory, transport));
    }
    
    /**
     * 处理 {@code createManagedSession} 时使用 {@link MCPSessionIdentity}.
     *
     * @param sessionFactory session factory
     * @param transport transport
     * @return {@code McpServerSession} 类型的结果
     */
    private McpServerSession createManagedSession(final McpServerSession.Factory sessionFactory, final McpServerTransport transport) {
        SessionClosingTransport managedTransport = new SessionClosingTransport(transport);
        McpServerSession session = sessionFactory.create(managedTransport);
        String sessionId = session.getId();
        sessionManager.createSession(new MCPSessionIdentity(sessionId, "", "", Map.of()));
        managedTransport.bindSessionId(sessionId);
        return session;
    }
    
    /**
     * MCP 服务中的{@code SessionClosingTransport}，保存{@code delegate}、{@code sessionId}、{@code closed}.
     */
    @RequiredArgsConstructor
    private final class SessionClosingTransport implements McpServerTransport {
        
        private final McpServerTransport delegate;
        
        private final AtomicReference<String> sessionId = new AtomicReference<>();
        
        private final AtomicBoolean closed = new AtomicBoolean();
        
        private void bindSessionId(final String sessionId) {
            this.sessionId.set(sessionId);
        }
        
        /**
         * 取 {@code delegate.sendMessage} 的返回值作为本次调用结果.
         */
        @Override
        public Mono<Void> sendMessage(final JSONRPCMessage message) {
            return delegate.sendMessage(message);
        }
        
        /**
         * 取 {@code delegate.unmarshalFrom} 的返回值作为本次调用结果.
         */
        @Override
        public <T> T unmarshalFrom(final Object data, final TypeRef<T> typeRef) {
            return delegate.unmarshalFrom(data, typeRef);
        }
        
        /**
         * 实现中调用 {@code doFinally}.
         */
        @Override
        public Mono<Void> closeGracefully() {
            return delegate.closeGracefully().doFinally(ignored -> closeManagedSession());
        }
        
        /**
         * 关闭本对象所管理的底层资源.
         */
        @Override
        public void close() {
            try {
                delegate.close();
            } finally {
                closeManagedSession();
            }
        }
        
        private void closeManagedSession() {
            if (closed.compareAndSet(false, true)) {
                sessionExecutionCoordinator.closeSession(sessionId.get());
            }
        }
    }
}
