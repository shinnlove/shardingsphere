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

package org.apache.shardingsphere.mcp.bootstrap.transport;

import io.modelcontextprotocol.spec.McpError;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.mcp.api.exception.MCPInvalidRequestException;
import org.apache.shardingsphere.mcp.api.exception.MCPNotFoundException;
import org.apache.shardingsphere.mcp.api.exception.MCPUnsupportedException;
import org.apache.shardingsphere.mcp.api.exception.ShardingSphereMCPException;
import org.apache.shardingsphere.mcp.bootstrap.transport.server.http.validator.MCPTransportSecurityException;
import org.apache.shardingsphere.mcp.core.protocol.error.MCPErrorConverter;
import org.apache.shardingsphere.mcp.core.protocol.error.MCPErrorPayload;
import org.apache.shardingsphere.mcp.support.database.metadata.jdbc.RuntimeDatabaseConnectionException;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 从 {@link #createError} 可进入MCP 服务的处理逻辑。
 * MCP transport error factory.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public final class MCPTransportErrorFactory {
    
    /**
     * 创建错误。构造过程使用 {@link MCPErrorPayload}。
     * Create MCP transport error.
     *
     * @param cause error cause
     * @return MCP transport error
     */
    public static McpError createError(final Throwable cause) {
        if (cause instanceof MCPTransportSecurityException ex) {
            return createProtocolError(new MCPErrorPayload(cause.getMessage(), createTransportSecurityRecovery(ex)), getProtocolErrorCode(cause));
        }
        if (!isApplicationError(cause)) {
            return createInternalError(cause);
        }
        return createProtocolError(MCPErrorConverter.convert(cause), getProtocolErrorCode(cause));
    }
    
    /**
     * 创建资源错误。
     * Create MCP resource error.
     *
     * @param cause error cause
     * @return MCP resource error
     */
    public static McpError createResourceError(final Throwable cause) {
        if (!isApplicationError(cause)) {
            return createInternalError(cause);
        }
        return createProtocolError(MCPErrorConverter.convert(cause), getResourceProtocolErrorCode(cause));
    }
    
    /**
     * 处理 {@code createInternalError} 时使用 {@link MCPErrorPayload}.
     *
     * @param cause cause
     * @return {@code McpError} 类型的结果
     */
    private static McpError createInternalError(final Throwable cause) {
        MCPErrorPayload errorPayload = new MCPErrorPayload("Service is temporarily unavailable.");
        Map<String, Object> payload = errorPayload.toPayload();
        log.error("Unexpected MCP request failure, error ID: {}.", payload.get("error_id"), cause);
        return createProtocolError(errorPayload, payload, McpSchema.ErrorCodes.INTERNAL_ERROR);
    }
    
    /**
     * 上层入口见 {@link #createError}.
     *
     * @param cause cause
     * @return 结果
     */
    private static Map<String, Object> createTransportSecurityRecovery(final MCPTransportSecurityException cause) {
        Map<String, Object> result = new LinkedHashMap<>(5, 1F);
        result.put("response_mode", "recovery");
        result.put("recovery_category", "transport_security");
        result.put("recoverable", false);
        result.put("category", cause.getCategory());
        result.put("model_action", createTransportSecurityModelAction(cause.getCategory()));
        result.put("next_actions", List.of(Map.of("order", 1, "type", "terminal", "title", "Stop", "reason", "Transport security policy rejected the request.")));
        return result;
    }
    
    /**
     * 上层入口见 {@link #createTransportSecurityRecovery}.
     *
     * @param category category
     * @return {@code String} 类型的结果
     */
    private static String createTransportSecurityModelAction(final String category) {
        if (MCPTransportSecurityException.CATEGORY_ORIGIN_NOT_ALLOWED.equals(category)) {
            return "Use an allowed loopback Origin or omit Origin for trusted local MCP HTTP requests.";
        }
        return "Start a new MCP session or align trusted session attribution headers before retrying.";
    }
    
    /**
     * 取得协议错误编码.
     *
     * @param cause cause
     * @return 协议错误编码
     */
    private static int getProtocolErrorCode(final Throwable cause) {
        if (cause instanceof MCPTransportSecurityException || cause instanceof MCPInvalidRequestException || cause instanceof MCPUnsupportedException) {
            return McpSchema.ErrorCodes.INVALID_PARAMS;
        }
        return McpSchema.ErrorCodes.INTERNAL_ERROR;
    }
    
    /**
     * {@code cause} 属于 {@code MCPNotFoundException}时返回 {@code McpSchema.ErrorCodes.RESOURCE_NOT_FOUND}.
     *
     * @param cause cause
     * @return 资源协议错误编码
     */
    private static int getResourceProtocolErrorCode(final Throwable cause) {
        if (cause instanceof MCPNotFoundException) {
            return McpSchema.ErrorCodes.RESOURCE_NOT_FOUND;
        }
        if (cause instanceof MCPInvalidRequestException || cause instanceof MCPUnsupportedException) {
            return McpSchema.ErrorCodes.INVALID_PARAMS;
        }
        return McpSchema.ErrorCodes.INTERNAL_ERROR;
    }
    
    /**
     * 由 {@link #createError} 和 {@link #createResourceError} 复用该处理步骤.
     *
     * @param cause cause
     * @return 条件满足时返回 true
     */
    private static boolean isApplicationError(final Throwable cause) {
        return cause instanceof ShardingSphereMCPException || cause instanceof RuntimeDatabaseConnectionException || cause instanceof SQLException;
    }
    
    /**
     * 创建协议错误.
     *
     * @param errorPayload 错误协议负载
     * @param code 编码
     * @return {@code McpError} 类型的结果
     */
    private static McpError createProtocolError(final MCPErrorPayload errorPayload, final int code) {
        return createProtocolError(errorPayload, errorPayload.toPayload(), code);
    }
    
    /**
     * 创建协议错误.
     *
     * @param errorPayload 错误协议负载
     * @param payload 以键值形式传入的消息内容
     * @param code 编码
     * @return {@code McpError} 类型的结果
     */
    private static McpError createProtocolError(final MCPErrorPayload errorPayload, final Map<String, Object> payload, final int code) {
        return McpError.builder(code).message(errorPayload.getMessage()).data(payload).build();
    }
}
