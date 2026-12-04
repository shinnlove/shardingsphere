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

package org.apache.shardingsphere.mcp.bootstrap.transport.server.http;

import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.server.transport.HttpServletStreamableServerTransportProvider;
import io.modelcontextprotocol.server.transport.ServerTransportSecurityException;
import io.modelcontextprotocol.server.transport.ServerTransportSecurityValidator;
import io.modelcontextprotocol.spec.HttpHeaders;
import io.modelcontextprotocol.spec.McpError;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpStreamableServerSession;
import io.modelcontextprotocol.spec.McpStreamableServerTransportProvider;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.util.json.JsonEngine;
import org.apache.shardingsphere.mcp.api.session.MCPSessionIdentity;
import org.apache.shardingsphere.mcp.bootstrap.config.HttpTransportConfiguration;
import org.apache.shardingsphere.mcp.bootstrap.transport.HttpTransportHostUtils;
import org.apache.shardingsphere.mcp.bootstrap.transport.MCPTransportConstants;
import org.apache.shardingsphere.mcp.bootstrap.transport.MCPTransportErrorFactory;
import org.apache.shardingsphere.mcp.bootstrap.transport.server.http.validator.MCPTransportSecurityException;
import org.apache.shardingsphere.mcp.bootstrap.transport.server.http.validator.ShardingSphereServerTransportSecurityValidator;
import org.apache.shardingsphere.mcp.bootstrap.transport.server.http.validator.constraint.OriginHeaderConstraint;
import org.apache.shardingsphere.mcp.bootstrap.transport.server.http.validator.constraint.ProtocolVersionHeaderConstraint;
import org.apache.shardingsphere.mcp.core.session.MCPSessionExecutionCoordinator;
import org.apache.shardingsphere.mcp.core.session.MCPSessionManager;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.StampedLock;

/**
 * MCP 服务中的{@code StreamableHttpMCPServlet}，保存{@code delegate}、{@code securityValidator}、{@code sessionManager}.
 */
@Slf4j
final class StreamableHttpMCPServlet extends HttpServlet implements McpStreamableServerTransportProvider {
    
    private static final long serialVersionUID = -2320345528569140021L;
    
    private static final String SESSION_HEADER = HttpHeaders.MCP_SESSION_ID;
    
    private static final String PROTOCOL_HEADER = HttpHeaders.PROTOCOL_VERSION;
    
    private static final String JSON_CONTENT_TYPE = "application/json";
    
    private static final String EVENT_STREAM_CONTENT_TYPE = "text/event-stream";
    
    private final HttpServletStreamableServerTransportProvider delegate;
    
    private final ServerTransportSecurityValidator securityValidator;
    
    private final MCPSessionManager sessionManager;
    
    private final MCPSessionExecutionCoordinator sessionExecutionCoordinator;
    
    private final SessionAttributionResolver sessionAttributionResolver;
    
    private final AtomicBoolean closed;
    
    private final StampedLock lifecycleLock;
    
    /**
     * 初始化 {@code sessionAttributionResolver}，由 {@code SessionAttributionResolver} 承担该对象内的相应职责.
     *
     * @param sessionManager session manager
     * @param jsonMapper json mapper
     * @param config 配置对象
     */
    StreamableHttpMCPServlet(final MCPSessionManager sessionManager, final McpJsonMapper jsonMapper, final HttpTransportConfiguration config) {
        sessionAttributionResolver = new SessionAttributionResolver(config.getSessionAttributionSource());
        securityValidator = new ShardingSphereServerTransportSecurityValidator(sessionManager,
                new OriginHeaderConstraint(HttpTransportHostUtils.isLoopbackHost(config.getBindHost())),
                new ProtocolVersionHeaderConstraint(), sessionAttributionResolver);
        delegate = createDelegate(jsonMapper, config.getEndpointPath());
        this.sessionManager = sessionManager;
        sessionExecutionCoordinator = new MCPSessionExecutionCoordinator(sessionManager);
        closed = new AtomicBoolean();
        lifecycleLock = new StampedLock();
    }
    
    private static HttpServletStreamableServerTransportProvider createDelegate(final McpJsonMapper jsonMapper, final String endpointPath) {
        return HttpServletStreamableServerTransportProvider.builder().jsonMapper(jsonMapper).mcpEndpoint(endpointPath).build();
    }
    
    @Override
    public List<String> protocolVersions() {
        return MCPTransportConstants.SUPPORTED_PROTOCOL_VERSIONS;
    }
    
    /**
     * 将调用交给 {@code delegate.setSessionFactory}.
     */
    @Override
    public void setSessionFactory(final McpStreamableServerSession.Factory sessionFactory) {
        delegate.setSessionFactory(initializeRequest -> {
            McpSchema.InitializeRequest actualInitializeRequest = negotiateInitializeRequest(initializeRequest);
            return sessionFactory.startSession(actualInitializeRequest);
        });
    }
    
    /**
     * 校验失败的分支使用 {@code IllegalArgumentException} 说明失败原因.
     *
     * @param initializeRequest initialize request
     * @return {@code McpSchema.InitializeRequest} 类型的结果
     */
    private McpSchema.InitializeRequest negotiateInitializeRequest(final McpSchema.InitializeRequest initializeRequest) {
        String requestedProtocolVersion = Objects.toString(initializeRequest.protocolVersion(), "").trim();
        ShardingSpherePreconditions.checkNotEmpty(requestedProtocolVersion, () -> new IllegalArgumentException("protocolVersion is required."));
        String negotiatedProtocolVersion = protocolVersions().contains(requestedProtocolVersion) ? requestedProtocolVersion : MCPTransportConstants.PROTOCOL_VERSION;
        return negotiatedProtocolVersion.equals(initializeRequest.protocolVersion())
                ? initializeRequest
                : new McpSchema.InitializeRequest(negotiatedProtocolVersion, initializeRequest.capabilities(), initializeRequest.clientInfo(), initializeRequest.meta());
    }
    
    /**
     * 取 {@code delegate.notifyClients} 的返回值作为本次调用结果.
     */
    @Override
    public Mono<Void> notifyClients(final String method, final Object params) {
        return delegate.notifyClients(method, params);
    }
    
    /**
     * 取 {@code delegate.notifyClient} 的返回值作为本次调用结果.
     */
    @Override
    public Mono<Void> notifyClient(final String sessionId, final String method, final Object params) {
        return delegate.notifyClient(sessionId, method, params);
    }
    
    /**
     * 满足 {@code 0L == lifecycleStamp}时提前结束本次处理.
     */
    @Override
    protected void service(final HttpServletRequest request, final HttpServletResponse response) throws ServletException, IOException {
        long lifecycleStamp = enterRequest(response);
        if (0L == lifecycleStamp) {
            return;
        }
        try {
            super.service(request, response);
        } catch (final IOException | ServletException ex) {
            if (response.isCommitted()) {
                throw ex;
            }
            log.error("Unexpected MCP HTTP request failure.", ex);
            response.reset();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            lifecycleLock.unlockRead(lifecycleStamp);
        }
    }
    
    /**
     * 满足 {@code !validateTransportSecurity(request, response)}时提前结束本次处理.
     */
    @Override
    protected void doGet(final HttpServletRequest request, final HttpServletResponse response) throws IOException {
        setUtf8Encoding(request, response);
        if (!validateTransportSecurity(request, response)) {
            return;
        }
        String sessionId = Objects.toString(request.getHeader(SESSION_HEADER), "");
        if (!sessionId.isBlank() && !sessionManager.hasSession(sessionId)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (!isEventStreamAccepted(request)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Accept must include text/event-stream.");
            return;
        }
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "HTTP GET event streams are not supported.");
    }
    
    /**
     * 上层入口见 {@link #doGet}.
     *
     * @param request 请求
     * @return 条件满足时返回 true
     */
    private boolean isEventStreamAccepted(final HttpServletRequest request) {
        String acceptHeader = Objects.toString(request.getHeader(HttpHeaders.ACCEPT), "");
        for (String each : acceptHeader.split(",")) {
            if (EVENT_STREAM_CONTENT_TYPE.equalsIgnoreCase(each.split(";", 2)[0].trim())) {
                return true;
            }
        }
        return false;
    }
    
    private void serviceWithApplicationClassLoader(final HttpServletRequest request, final HttpServletResponse response) throws IOException, ServletException {
        ClassLoader originalClassLoader = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
            delegate.service(request, response);
        } finally {
            Thread.currentThread().setContextClassLoader(originalClassLoader);
        }
    }
    
    /**
     * 满足 {@code !validateTransportSecurity(request, response)}时提前结束本次处理.
     */
    @Override
    protected void doPost(final HttpServletRequest request, final HttpServletResponse response) throws IOException, ServletException {
        setUtf8Encoding(request, response);
        if (!validateTransportSecurity(request, response)) {
            return;
        }
        if (!isJsonContentType(request)) {
            response.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Content-Type must be application/json.");
            return;
        }
        SessionAwareHttpServletResponse actualResponse = withInitializeSessionHeaders(request, response);
        boolean completed = false;
        try {
            serviceWithApplicationClassLoader(request, actualResponse);
            completed = true;
        } finally {
            if (!actualResponse.getSessionId().isEmpty() && (!completed || HttpServletResponse.SC_OK != response.getStatus())) {
                sessionExecutionCoordinator.closeSession(actualResponse.getSessionId());
            }
        }
    }
    
    /**
     * 上层入口见 {@link #doPost}.
     *
     * @param request 请求
     * @return 条件满足时返回 true
     */
    private boolean isJsonContentType(final HttpServletRequest request) {
        String contentType = Objects.toString(request.getContentType(), "").trim();
        return contentType.isEmpty() || JSON_CONTENT_TYPE.equalsIgnoreCase(contentType.split(";", 2)[0].trim());
    }
    
    /**
     * 由 {@link #doGet} 和 {@link #doPost} 复用该处理步骤.
     *
     * @param request 请求
     * @param response 响应
     * @return 条件满足时返回 true
     * @throws IOException 处理过程中抛出此异常
     */
    private boolean validateTransportSecurity(final HttpServletRequest request, final HttpServletResponse response) throws IOException {
        try {
            securityValidator.validateHeaders(extractHeaders(request));
            return true;
        } catch (final MCPTransportSecurityException ex) {
            writeTransportSecurityError(response, ex);
            return false;
        } catch (final ServerTransportSecurityException ex) {
            response.sendError(ex.getStatusCode(), ex.getMessage());
            return false;
        }
    }
    
    /**
     * 上层入口见 {@link #validateTransportSecurity}.
     *
     * @param response 响应
     * @param cause cause
     * @throws IOException 处理过程中抛出此异常
     */
    private void writeTransportSecurityError(final HttpServletResponse response, final MCPTransportSecurityException cause) throws IOException {
        McpError error = MCPTransportErrorFactory.createError(cause);
        response.setStatus(cause.getStatusCode());
        response.setContentType(JSON_CONTENT_TYPE);
        response.getWriter().write(JsonEngine.marshal(Map.of("jsonrpc", McpSchema.JSONRPC_VERSION, "error", error.getJsonRpcError())));
    }
    
    /**
     * 上层入口见 {@link #validateTransportSecurity}.
     *
     * @param request 请求
     * @return 结果
     */
    private Map<String, List<String>> extractHeaders(final HttpServletRequest request) {
        Enumeration<String> headerNames = request.getHeaderNames();
        if (null == headerNames) {
            return Map.of();
        }
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (String each : Collections.list(headerNames)) {
            Enumeration<String> headerValues = request.getHeaders(each);
            result.put(each, null == headerValues ? List.of() : Collections.list(headerValues));
        }
        return result;
    }
    
    /**
     * 满足 {@code !validateTransportSecurity(request, response)}时提前结束本次处理.
     */
    @Override
    protected void doDelete(final HttpServletRequest request, final HttpServletResponse response) throws IOException, ServletException {
        setUtf8Encoding(request, response);
        if (!validateTransportSecurity(request, response)) {
            return;
        }
        String sessionId = Objects.toString(request.getHeader(SESSION_HEADER), "");
        serviceWithApplicationClassLoader(request, response);
        if (200 == response.getStatus()) {
            sessionExecutionCoordinator.closeSession(sessionId);
        }
    }
    
    /**
     * 由 {@link #doGet} 和 {@link #doPost} 复用该处理步骤.
     *
     * @param request 请求
     * @param response 响应
     * @throws IOException 处理过程中抛出此异常
     */
    private void setUtf8Encoding(final HttpServletRequest request, final HttpServletResponse response) throws IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    }
    
    /**
     * 实现中调用 {@code compareAndSet}.
     */
    @Override
    public Mono<Void> closeGracefully() {
        return closed.compareAndSet(false, true)
                ? Mono.using(lifecycleLock::writeLock, ignored -> delegate.closeGracefully(), lifecycleStamp -> {
                    try {
                        sessionExecutionCoordinator.closeAllSessions();
                    } finally {
                        lifecycleLock.unlockWrite(lifecycleStamp);
                    }
                })
                : Mono.empty();
    }
    
    /**
     * 实现中调用 {@code block}.
     */
    @Override
    public void destroy() {
        try {
            closeGracefully().block();
        } finally {
            super.destroy();
        }
    }
    
    /**
     * 满足 {@code !closed.get()}时返回 {@code result}.
     *
     * @param response 响应
     * @return {@code long} 类型的结果
     * @throws IOException 处理过程中抛出此异常
     */
    private long enterRequest(final HttpServletResponse response) throws IOException {
        long result = lifecycleLock.readLock();
        if (!closed.get()) {
            return result;
        }
        lifecycleLock.unlockRead(result);
        response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Server is shutting down");
        return 0L;
    }
    
    private SessionAwareHttpServletResponse withInitializeSessionHeaders(final HttpServletRequest request, final HttpServletResponse response) {
        return new SessionAwareHttpServletResponse(response) {
            
            @Override
            public void setHeader(final String name, final String value) {
                registerSession(request, this, name, value);
                super.setHeader(name, value);
                addNegotiatedProtocolHeader(this, name);
            }
            
            @Override
            public void addHeader(final String name, final String value) {
                registerSession(request, this, name, value);
                super.addHeader(name, value);
                addNegotiatedProtocolHeader(this, name);
            }
        };
    }
    
    /**
     * 满足 {@code !SESSION_HEADER.equalsIgnoreCase(name)}时提前结束本次处理.
     *
     * @param request 请求
     * @param response 响应
     * @param name 名称
     * @param sessionId 会话标识
     */
    private void registerSession(final HttpServletRequest request, final SessionAwareHttpServletResponse response, final String name, final String sessionId) {
        if (!SESSION_HEADER.equalsIgnoreCase(name)) {
            return;
        }
        ShardingSpherePreconditions.checkState(!response.isCommitted(), () -> new IllegalStateException("Cannot register an MCP session after the response is committed."));
        String existingSessionId = response.getSessionId();
        if (!existingSessionId.isEmpty()) {
            ShardingSpherePreconditions.checkState(existingSessionId.equals(sessionId), () -> new IllegalStateException("MCP session response header changed during initialization."));
            return;
        }
        MCPSessionIdentity sessionIdentity = sessionAttributionResolver.resolve(request, sessionId);
        sessionManager.createSession(sessionIdentity);
        response.setSessionId(sessionId);
    }
    
    private void addNegotiatedProtocolHeader(final SessionAwareHttpServletResponse response, final String name) {
        if (SESSION_HEADER.equalsIgnoreCase(name)) {
            response.setHeader(PROTOCOL_HEADER, MCPTransportConstants.PROTOCOL_VERSION);
        }
    }
    
    /**
     * MCP 服务中的{@code SessionAwareHttpServletResponse}，保存{@code sessionId}.
     */
    private abstract static class SessionAwareHttpServletResponse extends HttpServletResponseWrapper {
        
        private String sessionId = "";
        
        SessionAwareHttpServletResponse(final HttpServletResponse response) {
            super(response);
        }
        
        /**
         * 返回会话标识.
         *
         * @return 会话标识
         */
        protected final String getSessionId() {
            return sessionId;
        }
        
        /**
         * 设置会话标识.
         *
         * @param sessionId 会话标识
         */
        protected final void setSessionId(final String sessionId) {
            this.sessionId = Objects.toString(sessionId, "");
        }
    }
}
