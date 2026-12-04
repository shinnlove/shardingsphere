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

package org.apache.shardingsphere.mcp.core.tool;

import org.apache.shardingsphere.mcp.core.protocol.exception.MCPToolCallLimitExceededException;
import org.apache.shardingsphere.mcp.support.security.MCPRuntimeProtectionPolicy;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * MCP 服务中的{@code MCPToolCallLimiter}，保存{@code maxToolCallsPerSession}、{@code sessionToolCallCounts}。
 * MCP tool call limiter.
 */
public final class MCPToolCallLimiter {
    
    private final int maxToolCallsPerSession = MCPRuntimeProtectionPolicy.getMaxToolCallsPerSession();
    
    private final Map<String, AtomicInteger> sessionToolCallCounts = new ConcurrentHashMap<>();
    
    /**
     * 满足 {@code callCount > maxToolCallsPerSession}时抛出 {@code MCPToolCallLimitExceededException}。
     * Acquire one tool call budget slot.
     *
     * @param sessionId 会话标识 (session identifier)
     * @param toolName 工具名称 (tool name)
     * @throws MCPToolCallLimitExceededException when session tool call quota is exhausted
     */
    public void acquire(final String sessionId, final String toolName) {
        String actualSessionId = normalizeSessionId(sessionId);
        int callCount = sessionToolCallCounts.computeIfAbsent(actualSessionId, ignored -> new AtomicInteger()).incrementAndGet();
        if (callCount > maxToolCallsPerSession) {
            throw new MCPToolCallLimitExceededException(actualSessionId, Objects.toString(toolName, ""), maxToolCallsPerSession);
        }
    }
    
    /**
     * 将调用交给 {@code sessionToolCallCounts.remove}。
     * Release all tracked budget state for one session.
     *
     * @param sessionId 会话标识 (session identifier)
     */
    public void releaseSession(final String sessionId) {
        sessionToolCallCounts.remove(normalizeSessionId(sessionId));
    }
    
    /**
     * 由 {@link #acquire} 和 {@link #releaseSession} 复用该处理步骤.
     *
     * @param sessionId 会话标识
     * @return {@code String} 类型的结果
     */
    private String normalizeSessionId(final String sessionId) {
        String result = Objects.toString(sessionId, "").trim();
        return result.isEmpty() ? "anonymous" : result;
    }
}
