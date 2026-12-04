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

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.shardingsphere.mcp.api.session.MCPSessionIdentity;
import org.apache.shardingsphere.mcp.bootstrap.config.SessionAttributionSourceConfiguration;

import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * 由 {@link org.apache.shardingsphere.mcp.bootstrap.MCPRuntimeLauncher#createHttpStartupLogMessage} 构造。
 * Session attribution resolver.
 */
@AllArgsConstructor
@Getter
public final class SessionAttributionResolver {
    
    private final SessionAttributionSourceConfiguration config;
    
    /**
     * 可在本方法内定位到 {@link MCPSessionIdentity} 的构造表达式.
     * Resolve session identity from HTTP request.
     *
     * @param request 请求 (HTTP request)
     * @param sessionId 会话标识 (session identifier)
     * @return session identity
     */
    public MCPSessionIdentity resolve(final HttpServletRequest request, final String sessionId) {
        if (!isEnabled()) {
            return new MCPSessionIdentity(sessionId, "", "", Map.of());
        }
        String subject = getHeaderValue(request, config.getSubjectHeader());
        if (subject.isEmpty()) {
            return new MCPSessionIdentity(sessionId, "", "", Map.of());
        }
        Enumeration<String> headerNames = request.getHeaderNames();
        return new MCPSessionIdentity(sessionId, subject, getHeaderValue(request, config.getSourceHeader()),
                resolveAttributes(null == headerNames ? List.of() : Collections.list(headerNames), name -> getHeaderValue(request, name)));
    }
    
    /**
     * 可在本方法内定位到 {@link MCPSessionIdentity} 的构造表达式.
     * Resolve session identity from header map.
     *
     * @param headers headers
     * @param sessionId 会话标识 (session identifier)
     * @return session identity
     */
    public MCPSessionIdentity resolve(final Map<String, List<String>> headers, final String sessionId) {
        if (!isEnabled()) {
            return new MCPSessionIdentity(sessionId, "", "", Map.of());
        }
        String subject = getHeaderValue(headers, config.getSubjectHeader());
        if (subject.isEmpty()) {
            return new MCPSessionIdentity(sessionId, "", "", Map.of());
        }
        return new MCPSessionIdentity(sessionId, subject, getHeaderValue(headers, config.getSourceHeader()),
                resolveAttributes(headers.keySet(), name -> getHeaderValue(headers, name)));
    }
    
    /**
     * 最终按 {@code null != config} 判断。
     * Determine whether session attribution is enabled.
     *
     * @return true if enabled
     */
    public boolean isEnabled() {
        return null != config;
    }
    
    /**
     * Get summary for diagnostics.
     *
     * @return summary
     */
    public String getSummary() {
        return !isEnabled() ? "disabled" : String.format("trusted-header:%s", config.getSubjectHeader());
    }
    
    /**
     * {@code attributeHeaderPrefix}为空时返回 {@code result}.
     *
     * @param headerNames 头部名称集合
     * @param headerValueReader header value reader
     * @return 结果
     */
    private Map<String, String> resolveAttributes(final Iterable<String> headerNames, final UnaryOperator<String> headerValueReader) {
        Map<String, String> result = new LinkedHashMap<>();
        String attributeHeaderPrefix = config.getAttributeHeaderPrefix();
        if (attributeHeaderPrefix.isEmpty()) {
            return result;
        }
        String normalizedPrefix = attributeHeaderPrefix.toLowerCase(Locale.ENGLISH);
        for (String each : headerNames) {
            String actualHeaderName = Objects.toString(each, "").trim();
            if (actualHeaderName.toLowerCase(Locale.ENGLISH).startsWith(normalizedPrefix)) {
                result.put(actualHeaderName.substring(attributeHeaderPrefix.length()).toLowerCase(Locale.ENGLISH), headerValueReader.apply(actualHeaderName));
            }
        }
        return result;
    }
    
    /**
     * 取得头部值.
     *
     * @param request 请求
     * @param headerName 头部名称
     * @return 头部值
     */
    private String getHeaderValue(final HttpServletRequest request, final String headerName) {
        return Objects.toString(request.getHeader(headerName), "").trim();
    }
    
    /**
     * 取得头部值.
     *
     * @param headers headers
     * @param headerName 头部名称
     * @return 头部值
     */
    private String getHeaderValue(final Map<String, List<String>> headers, final String headerName) {
        for (Entry<String, List<String>> entry : headers.entrySet()) {
            if (headerName.equalsIgnoreCase(entry.getKey()) && !entry.getValue().isEmpty()) {
                return Objects.toString(entry.getValue().get(0), "").trim();
            }
        }
        return "";
    }
    
}
