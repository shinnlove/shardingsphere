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

package org.apache.shardingsphere.mcp.core.tool.handler.execute;

import org.apache.shardingsphere.mcp.api.capability.tool.MCPToolHandler;
import org.apache.shardingsphere.mcp.api.payload.MCPSuccessPayload;
import org.apache.shardingsphere.mcp.core.protocol.exception.MCPExecutionModeRequiredException;
import org.apache.shardingsphere.mcp.core.protocol.exception.MCPInvalidExecutionModeException;
import org.apache.shardingsphere.mcp.core.tool.payload.SQLExecutionPayload;
import org.apache.shardingsphere.mcp.core.tool.request.MCPToolArguments;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;
import org.apache.shardingsphere.mcp.support.descriptor.CoreToolNames;
import org.apache.shardingsphere.mcp.support.protocol.MCPNextActionUtils;
import org.apache.shardingsphere.mcp.support.protocol.MCPPayloadFieldNames;
import org.apache.shardingsphere.mcp.support.protocol.MCPResourceHintUtils;
import org.apache.shardingsphere.mcp.support.protocol.MCPResponseMode;
import org.apache.shardingsphere.mcp.support.protocol.payload.MCPMapPayload;
import org.apache.shardingsphere.mcp.support.resource.MCPUriPathSegmentUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.mcp.core.handler.core.CoreHandlerProvider#getToolHandlers} 构造。调用方可通过 {@link MCPToolHandler} 的契约使用该实现。
 * Execute side-effecting SQL tool handler.
 */
public final class ExecuteUpdateToolHandler implements MCPToolHandler<MCPFeatureRequestContext> {
    
    private static final String EXECUTION_MODE_EXECUTE = "execute";
    
    private static final String EXECUTION_MODE_PREVIEW = "preview";
    
    private static final List<String> EXECUTION_MODES = List.of(EXECUTION_MODE_EXECUTE, EXECUTION_MODE_PREVIEW);
    
    private static final String RESULT_KIND_PREVIEW = "preview";
    
    private static final String PREVIEW_REVIEW_GUIDANCE = "Review normalized_sql and side_effect_scope before execution. "
            + "This preview performs database-aware validation and classification; it does not guarantee rule validation, algorithm initialization, affected rows, or runtime success.";
    
    private static final String RULE_DIST_SQL_PREVIEW_REVIEW_GUIDANCE = PREVIEW_REVIEW_GUIDANCE
            + " For natural-language rule changes, prefer the matching database_gateway_plan_* workflow tool before raw execution.";
    
    private static final String PREVIEW_CONFIRMATION_REASON = "Confirm that normalized_sql and side_effect_scope still match the intended side effect before execution.";
    
    private static final String PREVIEW_EXECUTION_REASON = "Execute only after reviewing normalized_sql and side_effect_scope; preview did not validate runtime executability.";
    
    /**
     * 匹配的上下文类型为 {@code MCPFeatureRequestContext.class}.
     *
     * @see MCPToolHandler#getContextType
     */
    @Override
    public Class<MCPFeatureRequestContext> getContextType() {
        return MCPFeatureRequestContext.class;
    }
    
    /**
     * 工具注册名为 {@code CoreToolNames.EXECUTE_UPDATE}.
     *
     * @see MCPToolHandler#getToolName
     */
    @Override
    public String getToolName() {
        return CoreToolNames.EXECUTE_UPDATE;
    }
    
    /**
     * 可在本方法内定位到 {@link MCPToolArguments} 的构造表达式.
     *
     * @see MCPToolHandler#handle
     */
    @Override
    public MCPSuccessPayload handle(final MCPFeatureRequestContext requestContext, final Map<String, Object> arguments) {
        MCPToolArguments toolArguments = new MCPToolArguments(arguments);
        String executionMode = resolveExecutionMode(toolArguments);
        SQLExecutionToolHandlerSupport.checkExecutionArguments(toolArguments, CoreToolNames.EXECUTE_UPDATE);
        String sql = toolArguments.getStringArgument("sql");
        ClassificationResult classificationResult = checkUpdateStatement(requestContext, toolArguments, sql);
        if (EXECUTION_MODE_PREVIEW.equals(executionMode)) {
            return createPreviewResponse(toolArguments, classificationResult);
        }
        return SQLExecutionPayload.executed(requestContext.getExecutionFacade().execute(
                SQLExecutionToolHandlerSupport.createExecutionRequest(requestContext.getSessionIdentity().getSessionId(), toolArguments, sql, CoreToolNames.EXECUTE_UPDATE)));
    }
    
    /**
     * 检查更新语句.
     *
     * @param requestContext 请求上下文
     * @param toolArguments 工具参数列表
     * @param sql SQL
     * @return {@code ClassificationResult} 类型的结果
     * @throws SQLToolMismatchException 命中方法体中的异常分支
     */
    private ClassificationResult checkUpdateStatement(final MCPFeatureRequestContext requestContext, final MCPToolArguments toolArguments, final String sql) {
        ClassificationResult classificationResult = SQLExecutionToolHandlerSupport.analyze(requestContext, toolArguments, sql);
        if (SQLExecutionToolHandlerSupport.isQueryStatement(classificationResult)) {
            throw new SQLToolMismatchException("database_gateway_execute_update does not accept read-only SQL. Use database_gateway_execute_query for read-only SQL.",
                    CoreToolNames.EXECUTE_UPDATE, CoreToolNames.EXECUTE_QUERY, classificationResult,
                    createQuerySuggestedArguments(toolArguments, classificationResult));
        }
        return classificationResult;
    }
    
    /**
     * 结果为空时抛出 {@code MCPExecutionModeRequiredException}.
     *
     * @param toolArguments 工具参数列表
     * @return {@code String} 类型的结果
     * @throws MCPExecutionModeRequiredException 命中方法体中的异常分支
     * @throws MCPInvalidExecutionModeException 命中方法体中的异常分支
     */
    private String resolveExecutionMode(final MCPToolArguments toolArguments) {
        String result = toolArguments.getStringArgument(MCPPayloadFieldNames.EXECUTION_MODE);
        if (result.isEmpty()) {
            throw new MCPExecutionModeRequiredException(CoreToolNames.EXECUTE_UPDATE, EXECUTION_MODES, createPreviewSuggestedArguments(toolArguments));
        }
        if (EXECUTION_MODE_EXECUTE.equals(result) || EXECUTION_MODE_PREVIEW.equals(result)) {
            return result;
        }
        throw new MCPInvalidExecutionModeException(CoreToolNames.EXECUTE_UPDATE, EXECUTION_MODES, createPreviewSuggestedArguments(toolArguments));
    }
    
    /**
     * 处理 {@code createPreviewResponse} 时使用 {@link MCPMapPayload}.
     *
     * @param toolArguments 工具参数列表
     * @param classificationResult classification result
     * @return {@code MCPSuccessPayload} 类型的结果
     */
    private MCPSuccessPayload createPreviewResponse(final MCPToolArguments toolArguments, final ClassificationResult classificationResult) {
        Map<String, Object> result = new LinkedHashMap<>(17, 1F);
        result.put("response_mode", MCPResponseMode.PREVIEW);
        result.put("result_kind", RESULT_KIND_PREVIEW);
        result.put(MCPPayloadFieldNames.EXECUTION_MODE, EXECUTION_MODE_PREVIEW);
        result.put("preview_semantics", "classification_only");
        result.put("affected_rows_estimated", false);
        result.put("status", "PREVIEWED");
        result.put("would_execute", false);
        result.put("statement_class", classificationResult.getStatementClass().name().toLowerCase(Locale.ENGLISH));
        result.put("statement_type", classificationResult.getStatementType());
        result.put("normalized_sql", classificationResult.getNormalizedSql());
        result.put("side_effect_scope", createSideEffectScope(classificationResult));
        classificationResult.getTargetObjectName().ifPresent(optional -> result.put("target_object", optional));
        classificationResult.getSavepointName().ifPresent(optional -> result.put("savepoint", optional));
        result.put("review_guidance", createReviewGuidance(classificationResult));
        String reviewSummary = createReviewSummary(classificationResult);
        result.put(MCPPayloadFieldNames.SUMMARY, reviewSummary);
        Map<String, Object> suggestedArguments = createSuggestedArguments(toolArguments, classificationResult);
        result.put("suggested_arguments", suggestedArguments);
        result.put(MCPPayloadFieldNames.RESOURCES_TO_READ, createResourcesToRead(toolArguments));
        result.put("argument_provenance", createArgumentProvenance(suggestedArguments));
        result.put(MCPPayloadFieldNames.NEXT_ACTIONS, createPreviewNextActions(suggestedArguments));
        return new MCPMapPayload(result);
    }
    
    private List<Map<String, Object>> createPreviewNextActions(final Map<String, Object> suggestedArguments) {
        return MCPNextActionUtils.ordered(
                MCPNextActionUtils.askUser(PREVIEW_CONFIRMATION_REASON, List.of("execution_approved")),
                MCPNextActionUtils.dependsOn(MCPNextActionUtils.callTool(CoreToolNames.EXECUTE_UPDATE, PREVIEW_EXECUTION_REASON, suggestedArguments), 1));
    }
    
    private String createReviewSummary(final ClassificationResult classificationResult) {
        return String.format("Previewed %s statement with side-effect scope %s. It has not been executed.", classificationResult.getStatementType(),
                String.join(", ", createSideEffectScope(classificationResult)));
    }
    
    private String createReviewGuidance(final ClassificationResult classificationResult) {
        return classificationResult.isRuleDistSQL() ? RULE_DIST_SQL_PREVIEW_REVIEW_GUIDANCE : PREVIEW_REVIEW_GUIDANCE;
    }
    
    /**
     * 由 {@link #createPreviewResponse} 和 {@link #createReviewSummary} 复用该处理步骤.
     *
     * @param classificationResult classification result
     * @return 结果集合，元素类型为 {@code String}
     */
    private List<String> createSideEffectScope(final ClassificationResult classificationResult) {
        return List.of(classificationResult.getSideEffectScope());
    }
    
    /**
     * 为 {@link #createPreviewResponse} 计算所需结果，返回路径使用 {@code arguments}.
     *
     * @param toolArguments 工具参数列表
     * @param classificationResult classification result
     * @return 按键组织的结果映射
     */
    private Map<String, Object> createSuggestedArguments(final MCPToolArguments toolArguments, final ClassificationResult classificationResult) {
        Map<String, Object> arguments = new LinkedHashMap<>(6, 1F);
        arguments.put("database", toolArguments.getStringArgument("database"));
        String schema = toolArguments.getStringArgument("schema");
        if (!schema.isEmpty()) {
            arguments.put("schema", schema);
        }
        arguments.put("sql", classificationResult.getNormalizedSql());
        arguments.put(MCPPayloadFieldNames.EXECUTION_MODE, EXECUTION_MODE_EXECUTE);
        return arguments;
    }
    
    /**
     * 上层入口见 {@link #resolveExecutionMode}.
     *
     * @param toolArguments 工具参数列表
     * @return 结果
     */
    private Map<String, Object> createPreviewSuggestedArguments(final MCPToolArguments toolArguments) {
        Map<String, Object> result = new LinkedHashMap<>(4, 1F);
        SQLExecutionToolHandlerSupport.putIfNotEmpty(result, "database", toolArguments.getStringArgument("database"));
        SQLExecutionToolHandlerSupport.putIfNotEmpty(result, "schema", toolArguments.getStringArgument("schema"));
        SQLExecutionToolHandlerSupport.putIfNotEmpty(result, "sql", toolArguments.getStringArgument("sql"));
        result.put(MCPPayloadFieldNames.EXECUTION_MODE, EXECUTION_MODE_PREVIEW);
        return result;
    }
    
    /**
     * 上层入口见 {@link #createPreviewResponse}.
     *
     * @param suggestedArguments suggested arguments
     * @return 结果
     */
    private Map<String, Object> createArgumentProvenance(final Map<String, Object> suggestedArguments) {
        Map<String, Object> result = new LinkedHashMap<>(suggestedArguments.size(), 1F);
        if (suggestedArguments.containsKey("database")) {
            result.put("database", "user_provided");
        }
        if (suggestedArguments.containsKey("schema")) {
            result.put("schema", "user_provided");
        }
        result.put("sql", "server_generated");
        result.put(MCPPayloadFieldNames.EXECUTION_MODE, "server_defaulted");
        return result;
    }
    
    /**
     * 上层入口见 {@link #checkUpdateStatement}.
     *
     * @param toolArguments 工具参数列表
     * @param classificationResult classification result
     * @return 结果
     */
    private Map<String, Object> createQuerySuggestedArguments(final MCPToolArguments toolArguments, final ClassificationResult classificationResult) {
        Map<String, Object> result = new LinkedHashMap<>(3, 1F);
        SQLExecutionToolHandlerSupport.putIfNotEmpty(result, "database", toolArguments.getStringArgument("database"));
        SQLExecutionToolHandlerSupport.putIfNotEmpty(result, "schema", toolArguments.getStringArgument("schema"));
        result.put("sql", classificationResult.getNormalizedSql());
        return result;
    }
    
    /**
     * 上层入口见 {@link #createPreviewResponse}.
     *
     * @param toolArguments 工具参数列表
     * @return 结果集合，元素类型为 {@code Map<String,Object>}
     */
    private List<Map<String, Object>> createResourcesToRead(final MCPToolArguments toolArguments) {
        String database = toolArguments.getStringArgument("database");
        if (database.isEmpty()) {
            return List.of(MCPResourceHintUtils.create("shardingsphere://databases", "logical-database", "read_first", "Read logical databases before execution.",
                    MCPPayloadFieldNames.RESOURCES_TO_READ));
        }
        return List.of(MCPResourceHintUtils.create(String.format("shardingsphere://databases/%s/capabilities", MCPUriPathSegmentUtils.encodePathSegment(database)), "logical-database-capability",
                "read_first", "Read logical database capabilities before execution.", MCPPayloadFieldNames.RESOURCES_TO_READ));
    }
    
}
