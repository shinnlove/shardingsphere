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

package org.apache.shardingsphere.mcp.core.session;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.mcp.api.session.MCPSessionIdentity;
import org.apache.shardingsphere.mcp.core.tool.handler.execute.MCPJdbcTransactionResourceManager;
import org.apache.shardingsphere.mcp.support.database.metadata.jdbc.RuntimeDatabaseConfiguration;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;

/**
 * MCP 服务中的{@code MCPSessionManager}，保存{@code transactionResourceManager}、{@code sessions}、{@code sessionCloseListeners}。
 * MCP session manager.
 */
public final class MCPSessionManager {
    
    @Getter
    private final MCPJdbcTransactionResourceManager transactionResourceManager;
    
    private final Map<String, SessionState> sessions = new ConcurrentHashMap<>();
    
    private final List<Consumer<String>> sessionCloseListeners = new CopyOnWriteArrayList<>();
    
    /**
     * 初始化 {@code transactionResourceManager}，由 {@code MCPJdbcTransactionResourceManager} 承担该对象内的相应职责.
     *
     * @param databases 数据库集合
     */
    public MCPSessionManager(final Map<String, RuntimeDatabaseConfiguration> databases) {
        transactionResourceManager = new MCPJdbcTransactionResourceManager(databases);
    }
    
    /**
     * 将调用交给 {@code ShardingSpherePreconditions.checkState}。
     * Create a new session.
     *
     * @param sessionIdentity session identity
     */
    public void createSession(final MCPSessionIdentity sessionIdentity) {
        ShardingSpherePreconditions.checkState(null == sessions.putIfAbsent(sessionIdentity.getSessionId(), new SessionState(sessionIdentity)),
                () -> new IllegalStateException("Session already exists."));
    }
    
    /**
     * 使用 Optional 表示查找结果。底层值为空时返回 Optional.empty()。
     * Find session identity.
     *
     * @param sessionId 会话标识 (session id)
     * @return session identity
     */
    public Optional<MCPSessionIdentity> findSessionIdentity(final String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId)).map(each -> each.identity);
    }
    
    /**
     * Get required session identity.
     *
     * @param sessionId session id
     * @return session identity
     */
    public MCPSessionIdentity getRequiredSessionIdentity(final String sessionId) {
        return getRequiredSessionState(sessionId).identity;
    }
    
    /**
     * 取 {@code sessions.containsKey} 的返回值作为本次调用结果。
     * Determine whether a session exists.
     *
     * @param sessionId 会话标识 (session id)
     * @return session exists or not
     */
    public boolean hasSession(final String sessionId) {
        return sessions.containsKey(sessionId);
    }
    
    /**
     * 将调用交给 {@code sessionCloseListeners.add}。
     * Add a callback invoked during session close, before the session identifier becomes reusable.
     *
     * @param sessionCloseListener session close listener
     */
    public void addSessionCloseListener(final Consumer<String> sessionCloseListener) {
        sessionCloseListeners.add(sessionCloseListener);
    }
    
    /**
     * {@code sessionState}为空时提前结束本次处理。
     * Close the session and rollback any pending work.
     *
     * @param sessionId 会话标识 (session identifier)
     */
    void closeSession(final String sessionId) {
        SessionState sessionState = sessions.get(sessionId);
        if (null == sessionState) {
            return;
        }
        try {
            transactionResourceManager.closeSession(sessionId);
        } finally {
            if (sessionState == sessions.get(sessionId)) {
                try {
                    notifySessionCloseListeners(sessionId);
                } finally {
                    sessions.remove(sessionId, sessionState);
                }
            }
        }
    }
    
    /**
     * 查找执行锁.
     *
     * @param sessionId 会话标识
     * @return {@code ReentrantLock} 类型的结果
     */
    ReentrantLock findExecutionLock(final String sessionId) {
        SessionState sessionState = sessions.get(sessionId);
        return null == sessionState ? null : sessionState.executionLock;
    }
    
    /**
     * 结果为空时抛出 {@code MCPSessionNotExistedException}.
     *
     * @param sessionId 会话标识
     * @return 必需执行锁
     * @throws MCPSessionNotExistedException 命中方法体中的异常分支
     */
    ReentrantLock getRequiredExecutionLock(final String sessionId) {
        ReentrantLock result = findExecutionLock(sessionId);
        if (null == result) {
            throw new MCPSessionNotExistedException();
        }
        return result;
    }
    
    /**
     * 创建 {@code LinkedHashSet} 作为返回值.
     *
     * @return 结果集合，元素类型为 {@code String}
     */
    Set<String> getSessionIds() {
        return new LinkedHashSet<>(sessions.keySet());
    }
    
    /**
     * 结果为空时抛出 {@code MCPSessionNotExistedException}.
     *
     * @param sessionId 会话标识
     * @return 必需会话状态
     * @throws MCPSessionNotExistedException 命中方法体中的异常分支
     */
    private SessionState getRequiredSessionState(final String sessionId) {
        SessionState result = sessions.get(sessionId);
        if (null == result) {
            throw new MCPSessionNotExistedException();
        }
        return result;
    }
    
    private void notifySessionCloseListeners(final String sessionId) {
        for (Consumer<String> each : sessionCloseListeners) {
            each.accept(sessionId);
        }
    }
    
    /**
     * MCP 服务中的{@code SessionState}，保存{@code executionLock}、{@code identity}.
     */
    @RequiredArgsConstructor
    private static final class SessionState {
        
        private final ReentrantLock executionLock = new ReentrantLock(true);
        
        private final MCPSessionIdentity identity;
    }
}
