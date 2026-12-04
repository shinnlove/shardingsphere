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
import org.apache.shardingsphere.mcp.core.tool.payload.SQLExecutionPayload;
import org.apache.shardingsphere.mcp.core.tool.request.MCPToolArguments;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;
import org.apache.shardingsphere.mcp.support.descriptor.CoreToolNames;
import org.apache.shardingsphere.mcp.support.protocol.MCPPayloadFieldNames;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.mcp.core.handler.core.CoreHandlerProvider#getToolHandlers} 构造。调用方可通过 {@link MCPToolHandler} 的契约使用该实现。
 * Execute read-only SQL query tool handler.
 */
public final class ExecuteQueryToolHandler implements MCPToolHandler<MCPFeatureRequestContext> {
    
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
     * 工具注册名为 {@code CoreToolNames.EXECUTE_QUERY}.
     *
     * @see MCPToolHandler#getToolName
     */
    @Override
    public String getToolName() {
        return CoreToolNames.EXECUTE_QUERY;
    }
    
    /**
     * 在处理过程中构造 {@link MCPToolArguments}.
     *
     * @see MCPToolHandler#handle
     */
    @Override
    public MCPSuccessPayload handle(final MCPFeatureRequestContext requestContext, final Map<String, Object> arguments) {
        MCPToolArguments toolArguments = new MCPToolArguments(arguments);
        String sql = toolArguments.getStringArgument("sql");
        checkReadOnlyQuery(requestContext, toolArguments, sql);
        SQLExecutionToolHandlerSupport.checkExecutionArguments(toolArguments, CoreToolNames.EXECUTE_QUERY);
        return SQLExecutionPayload.query(requestContext.getExecutionFacade().execute(SQLExecutionToolHandlerSupport.createReadOnlyExecutionRequest(
                requestContext.getSessionIdentity().getSessionId(), toolArguments,
                SQLExecutionToolHandlerSupport.resolveSchema(requestContext, toolArguments), sql, CoreToolNames.EXECUTE_QUERY)));
    }
    
    /**
     * 校验失败的分支使用 {@code SQLToolMismatchException} 说明失败原因.
     *
     * @param requestContext 请求上下文
     * @param toolArguments 工具参数列表
     * @param sql SQL
     * @throws SQLToolMismatchException 命中方法体中的异常分支
     */
    private void checkReadOnlyQuery(final MCPFeatureRequestContext requestContext, final MCPToolArguments toolArguments, final String sql) {
        ClassificationResult classificationResult = SQLExecutionToolHandlerSupport.analyze(requestContext, toolArguments, sql);
        if (!SQLExecutionToolHandlerSupport.isQueryStatement(classificationResult)) {
            throw new SQLToolMismatchException(
                    "database_gateway_execute_query only supports parser-approved QUERY statements. "
                            + "Use database_gateway_execute_explain_query for EXPLAIN diagnostics or database_gateway_execute_update for side-effecting SQL.",
                    CoreToolNames.EXECUTE_QUERY, CoreToolNames.EXECUTE_UPDATE, classificationResult,
                    createSuggestedArguments(toolArguments, classificationResult));
        }
    }
    
    /**
     * 上层入口见 {@link #checkReadOnlyQuery}.
     *
     * @param toolArguments 工具参数列表
     * @param classificationResult classification result
     * @return 结果
     */
    private Map<String, Object> createSuggestedArguments(final MCPToolArguments toolArguments, final ClassificationResult classificationResult) {
        Map<String, Object> result = new LinkedHashMap<>(4, 1F);
        SQLExecutionToolHandlerSupport.putIfNotEmpty(result, "database", toolArguments.getStringArgument("database"));
        SQLExecutionToolHandlerSupport.putIfNotEmpty(result, "schema", toolArguments.getStringArgument("schema"));
        result.put("sql", classificationResult.getNormalizedSql());
        result.put(MCPPayloadFieldNames.EXECUTION_MODE, "preview");
        return result;
    }
}
