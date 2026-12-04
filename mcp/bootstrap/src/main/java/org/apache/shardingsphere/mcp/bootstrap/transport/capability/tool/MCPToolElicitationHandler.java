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

package org.apache.shardingsphere.mcp.bootstrap.transport.capability.tool;

import io.modelcontextprotocol.server.McpSyncServerExchange;
import io.modelcontextprotocol.spec.McpError;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.mcp.api.capability.tool.MCPToolDescriptor;
import org.apache.shardingsphere.mcp.api.payload.MCPSuccessPayload;
import org.apache.shardingsphere.mcp.api.transport.MCPTransportType;
import org.apache.shardingsphere.mcp.core.tool.MCPToolController;
import org.apache.shardingsphere.mcp.core.tool.handler.MCPToolDefinition;
import org.apache.shardingsphere.mcp.support.descriptor.MCPShardingSphereMetadataKeys;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowFieldNames;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * MCP 服务中的{@code MCPToolElicitationHandler}，保存{@code toolController}、{@code activeTransport}、{@code clock}。
 * MCP tool elicitation handler.
 */
@RequiredArgsConstructor
final class MCPToolElicitationHandler {
    
    private static final Duration FORM_CONTINUATION_TTL = Duration.ofMinutes(10L);
    
    private final MCPToolController toolController;
    
    private final MCPTransportType activeTransport;
    
    private final Clock clock;
    
    private final MCPToolClarificationPolicy clarificationPolicy = new MCPToolClarificationPolicy();
    
    private final MCPToolElicitationFallbackResponseFactory fallbackResponseFactory = new MCPToolElicitationFallbackResponseFactory();
    
    /**
     * 取 {@code clarificationPolicy.requiresPlanningClarification} 的返回值作为本次调用结果.
     *
     * @param descriptor 描述符
     * @param payload 以键值形式传入的消息内容
     * @return 条件满足时返回 true
     */
    boolean shouldHandle(final MCPToolDescriptor descriptor, final Map<String, Object> payload) {
        return clarificationPolicy.requiresPlanningClarification(descriptor, payload);
    }
    
    /**
     * 处理 {@code handle}，将结果作为 {@code Optional<MCPSuccessPayload>} 交还调用方.
     *
     * @param exchange exchange
     * @param definition 定义
     * @param arguments 参数列表
     * @param payload 以键值形式传入的消息内容
     * @return 本次调用返回的 {@code Optional<MCPSuccessPayload>}
     */
    Optional<MCPSuccessPayload> handle(final McpSyncServerExchange exchange, final MCPToolDefinition definition, final Map<String, Object> arguments, final Map<String, Object> payload) {
        MCPClientElicitationCapabilities clientCapabilities = MCPClientElicitationCapabilities.from(exchange);
        Optional<MCPToolClarificationPolicy.ClarificationForm> clarificationForm = clarificationPolicy.createClarificationForm(payload, definition.getDescriptor());
        if (clarificationForm.isEmpty()) {
            return Optional.of(fallbackResponseFactory.create(payload, getUnavailableFormFallbackReason(payload, clientCapabilities), clientCapabilities));
        }
        if (!clientCapabilities.isFormModeSupported()) {
            return Optional.of(fallbackResponseFactory.create(payload, MCPToolElicitationFallbackReason.CLIENT_UNSUPPORTED, clientCapabilities));
        }
        if (MCPTransportType.STDIO != activeTransport) {
            return Optional.of(fallbackResponseFactory.create(payload, MCPToolElicitationFallbackReason.REMOTE_IDENTITY_REQUIRED, clientCapabilities));
        }
        FormContinuationContext continuationContext = new FormContinuationContext(
                definition.getDescriptor().getName(), exchange.sessionId(), clarificationForm.get().planId(), arguments.hashCode(), clock.instant().plus(FORM_CONTINUATION_TTL),
                UUID.randomUUID().toString());
        McpSchema.ElicitResult elicitedResult;
        try {
            elicitedResult = exchange.createElicitation(createElicitRequest(definition.getDescriptor().getName(), clarificationForm.get(), continuationContext.formRequestId()));
        } catch (final McpError | IllegalStateException | UnsupportedOperationException ignored) {
            return Optional.of(fallbackResponseFactory.create(payload, MCPToolElicitationFallbackReason.ELICITATION_FAILED, clientCapabilities));
        }
        return continueOrFallback(exchange, definition, arguments, payload, clarificationForm.get(), continuationContext, elicitedResult, clientCapabilities);
    }
    
    /**
     * 上层入口见 {@link #handle}.
     *
     * @param payload 以键值形式传入的消息内容
     * @param clientCapabilities client capabilities
     * @return {@code MCPToolElicitationFallbackReason} 类型的结果
     */
    private MCPToolElicitationFallbackReason getUnavailableFormFallbackReason(final Map<String, Object> payload, final MCPClientElicitationCapabilities clientCapabilities) {
        if (Objects.toString(payload.get(WorkflowFieldNames.PLAN_ID), "").trim().isEmpty()) {
            return MCPToolElicitationFallbackReason.MISSING_PLAN_ID;
        }
        return clarificationPolicy.hasSensitiveClarificationQuestions(payload)
                ? MCPToolElicitationFallbackReason.SENSITIVE_FORM_BLOCKED.withClientCapabilities(clientCapabilities)
                : MCPToolElicitationFallbackReason.AMBIGUOUS_FIELD_BINDING;
    }
    
    private McpSchema.ElicitRequest createElicitRequest(final String toolName, final MCPToolClarificationPolicy.ClarificationForm clarificationForm, final String formRequestId) {
        return McpSchema.ElicitRequest.builder()
                .message(String.format("Provide missing ShardingSphere workflow inputs for `%s`.", toolName))
                .requestedSchema(clarificationForm.requestedSchema())
                .meta(createElicitMeta(toolName, clarificationForm, formRequestId))
                .build();
    }
    
    private Map<String, Object> createElicitMeta(final String toolName, final MCPToolClarificationPolicy.ClarificationForm clarificationForm, final String formRequestId) {
        return Map.of(
                MCPShardingSphereMetadataKeys.TOOL, toolName,
                MCPShardingSphereMetadataKeys.PLAN_ID, clarificationForm.planId(),
                MCPShardingSphereMetadataKeys.FORM_REQUEST_ID, formRequestId);
    }
    
    /**
     * 满足 {@code McpSchema.ElicitResult.Action.ACCEPT != elicitedResult.action()}时返回 {@code Optional.empty()}.
     *
     * @param exchange exchange
     * @param toolDefinition 工具定义
     * @param arguments 参数列表
     * @param payload 以键值形式传入的消息内容
     * @param clarificationForm clarification form
     * @param continuationContext continuation context
     * @param elicitedResult elicited result
     * @param clientCapabilities client capabilities
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<MCPSuccessPayload> continueOrFallback(final McpSyncServerExchange exchange, final MCPToolDefinition toolDefinition, final Map<String, Object> arguments,
                                                           final Map<String, Object> payload, final MCPToolClarificationPolicy.ClarificationForm clarificationForm,
                                                           final FormContinuationContext continuationContext, final McpSchema.ElicitResult elicitedResult,
                                                           final MCPClientElicitationCapabilities clientCapabilities) {
        if (null == elicitedResult || null == elicitedResult.action()) {
            return Optional.of(fallbackResponseFactory.create(payload, MCPToolElicitationFallbackReason.MALFORMED_ELICITATION_RESULT, clientCapabilities));
        }
        if (McpSchema.ElicitResult.Action.ACCEPT != elicitedResult.action()) {
            return Optional.empty();
        }
        if (null == elicitedResult.content()) {
            return Optional.of(fallbackResponseFactory.create(payload, MCPToolElicitationFallbackReason.MALFORMED_ELICITATION_RESULT, clientCapabilities));
        }
        if (!continuationContext.isActive(activeTransport, clock, exchange, toolDefinition.getDescriptor(), arguments, clarificationForm)) {
            return Optional.of(fallbackResponseFactory.create(payload, MCPToolElicitationFallbackReason.STALE_ELICITATION, clientCapabilities));
        }
        if (!clarificationPolicy.isValidElicitedContent(clarificationForm, elicitedResult.content())) {
            return Optional.of(fallbackResponseFactory.create(payload, MCPToolElicitationFallbackReason.INVALID_ELICITED_CONTENT, clientCapabilities));
        }
        return Optional.of(toolController.handle(exchange.sessionId(), toolDefinition, clarificationPolicy.mergeArguments(arguments, clarificationForm, elicitedResult.content())));
    }
    
    /**
     * 从 {@link #isActive} 可进入MCP 服务的处理逻辑.
     * @param argumentsHashCode 记录组件 argumentsHashCode
     * @param expiresAt 记录组件 expiresAt
     * @param formRequestId 记录组件 formRequestId
     * @param planId 记录组件 planId
     * @param sessionId 记录组件 sessionId
     * @param toolName 记录组件 toolName
     */
    private record FormContinuationContext(String toolName, String sessionId, String planId, int argumentsHashCode, Instant expiresAt, String formRequestId) {

        private boolean isActive(final MCPTransportType activeTransport, final Clock clock, final McpSyncServerExchange exchange, final MCPToolDescriptor toolDescriptor,
                                 final Map<String, Object> arguments, final MCPToolClarificationPolicy.ClarificationForm clarificationForm) {
            return MCPTransportType.STDIO == activeTransport && sessionId.equals(exchange.sessionId())
                    && toolName.equals(toolDescriptor.getName()) && planId.equals(clarificationForm.planId())
                    && argumentsHashCode == arguments.hashCode() && clock.instant().isBefore(expiresAt);
        }
    }
}
