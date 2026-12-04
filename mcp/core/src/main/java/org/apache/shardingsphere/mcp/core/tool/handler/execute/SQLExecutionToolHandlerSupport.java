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

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.infra.metadata.database.schema.model.ShardingSphereSchema;
import org.apache.shardingsphere.mcp.api.exception.MCPInvalidRequestException;
import org.apache.shardingsphere.mcp.core.protocol.exception.MCPInvalidToolArgumentException;
import org.apache.shardingsphere.mcp.core.tool.request.MCPToolArguments;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;
import org.apache.shardingsphere.mcp.support.database.capability.MCPDatabaseCapability;
import org.apache.shardingsphere.mcp.support.database.capability.SupportedMCPStatement;
import org.apache.shardingsphere.mcp.support.database.exception.DatabaseCapabilityNotFoundException;
import org.apache.shardingsphere.mcp.support.database.tool.request.SQLExecutionRequest;
import org.apache.shardingsphere.mcp.support.security.MCPRuntimeProtectionPolicy;

import java.util.List;
import java.util.Map;

/**
 * 从 {@link #isQueryStatement} 可进入MCP 服务的处理逻辑.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SQLExecutionToolHandlerSupport {
    
    private static final MCPStatementAnalyzer STATEMENT_ANALYZER = new MCPStatementAnalyzer();
    
    /**
     * 最终按 {@code SupportedMCPStatement.QUERY == classificationResult.getStatementClass()} 判断.
     *
     * @param classificationResult classification result
     * @return 条件满足时返回 true
     */
    static boolean isQueryStatement(final ClassificationResult classificationResult) {
        return SupportedMCPStatement.QUERY == classificationResult.getStatementClass();
    }
    
    static ClassificationResult analyze(final MCPFeatureRequestContext requestContext, final MCPToolArguments toolArguments, final String sql) {
        String database = toolArguments.getStringArgument("database");
        MCPDatabaseCapability databaseCapability = requestContext.getCapabilityFacade().provide(database).orElseThrow(DatabaseCapabilityNotFoundException::new);
        return STATEMENT_ANALYZER.analyze(sql, databaseCapability);
    }
    
    /**
     * 检查执行参数列表.
     *
     * @param toolArguments 工具参数列表
     * @param sourceTool 来源工具
     */
    static void checkExecutionArguments(final MCPToolArguments toolArguments, final String sourceTool) {
        resolveMaxRows(toolArguments, sourceTool);
        getIntegerArgument(toolArguments, sourceTool, "timeout_ms", MCPRuntimeProtectionPolicy.DEFAULT_TIMEOUT_MILLISECONDS, MCPRuntimeProtectionPolicy.DEFAULT_TIMEOUT_MILLISECONDS,
                MCPRuntimeProtectionPolicy.MAX_TIMEOUT_MILLISECONDS, MCPRuntimeProtectionPolicy.DEFAULT_TIMEOUT_MILLISECONDS);
    }
    
    /**
     * 创建执行请求.
     *
     * @param sessionId 会话标识
     * @param toolArguments 工具参数列表
     * @param sql SQL
     * @param sourceTool 来源工具
     * @return {@code SQLExecutionRequest} 类型的结果
     */
    static SQLExecutionRequest createExecutionRequest(final String sessionId, final MCPToolArguments toolArguments, final String sql, final String sourceTool) {
        return createExecutionRequest(sessionId, toolArguments, toolArguments.getStringArgument("schema"), sql, sourceTool);
    }
    
    /**
     * 取 {@code createExecutionRequest} 的返回值作为本次调用结果.
     *
     * @param sessionId 会话标识
     * @param toolArguments 工具参数列表
     * @param schema Schema
     * @param sql SQL
     * @param sourceTool 来源工具
     * @return {@code SQLExecutionRequest} 类型的结果
     */
    static SQLExecutionRequest createExecutionRequest(final String sessionId, final MCPToolArguments toolArguments, final String schema, final String sql, final String sourceTool) {
        return createExecutionRequest(sessionId, toolArguments, schema, sql, sourceTool, false);
    }
    
    /**
     * 创建执行请求.构造过程使用 {@link SQLExecutionRequest}.
     *
     * @param sessionId 会话标识
     * @param toolArguments 工具参数列表
     * @param schema Schema
     * @param sql SQL
     * @param sourceTool 来源工具
     * @param readOnlyExecution read only execution
     * @return {@code SQLExecutionRequest} 类型的结果
     */
    private static SQLExecutionRequest createExecutionRequest(final String sessionId, final MCPToolArguments toolArguments, final String schema, final String sql, final String sourceTool,
                                                              final boolean readOnlyExecution) {
        return new SQLExecutionRequest(sessionId, toolArguments.getStringArgument("database"), schema, sql,
                resolveMaxRows(toolArguments, sourceTool), getIntegerArgument(toolArguments, sourceTool, "timeout_ms", MCPRuntimeProtectionPolicy.DEFAULT_TIMEOUT_MILLISECONDS,
                        MCPRuntimeProtectionPolicy.DEFAULT_TIMEOUT_MILLISECONDS, MCPRuntimeProtectionPolicy.MAX_TIMEOUT_MILLISECONDS,
                        MCPRuntimeProtectionPolicy.DEFAULT_TIMEOUT_MILLISECONDS),
                readOnlyExecution);
    }
    
    /**
     * 取 {@code createExecutionRequest} 的返回值作为本次调用结果.
     *
     * @param sessionId 会话标识
     * @param toolArguments 工具参数列表
     * @param schema Schema
     * @param sql SQL
     * @param sourceTool 来源工具
     * @return {@code SQLExecutionRequest} 类型的结果
     */
    static SQLExecutionRequest createReadOnlyExecutionRequest(final String sessionId, final MCPToolArguments toolArguments, final String schema, final String sql, final String sourceTool) {
        return createExecutionRequest(sessionId, toolArguments, schema, sql, sourceTool, true);
    }
    
    /**
     * 结果非空时返回 {@code result}.
     *
     * @param requestContext 请求上下文
     * @param toolArguments 工具参数列表
     * @return {@code String} 类型的结果
     */
    static String resolveSchema(final MCPFeatureRequestContext requestContext, final MCPToolArguments toolArguments) {
        String result = toolArguments.getStringArgument("schema");
        if (!result.isEmpty()) {
            return result;
        }
        String database = toolArguments.getStringArgument("database");
        if (database.isEmpty()) {
            return "";
        }
        List<ShardingSphereSchema> schemas = requestContext.getMetadataQueryFacade().querySchemas(database);
        return 1 == schemas.size() ? schemas.iterator().next().getName() : "";
    }
    
    /**
     * 上层入口见 {@link #checkExecutionArguments}.
     *
     * @param toolArguments 工具参数列表
     * @param sourceTool 来源工具
     * @return {@code int} 类型的结果
     */
    private static int resolveMaxRows(final MCPToolArguments toolArguments, final String sourceTool) {
        int result = getIntegerArgument(toolArguments, sourceTool, "max_rows", MCPRuntimeProtectionPolicy.DEFAULT_MAX_ROWS, 0, MCPRuntimeProtectionPolicy.MAX_ROWS_LIMIT,
                MCPRuntimeProtectionPolicy.DEFAULT_MAX_ROWS);
        return 0 == result ? MCPRuntimeProtectionPolicy.DEFAULT_MAX_ROWS : result;
    }
    
    /**
     * 取得整数参数.
     *
     * @param toolArguments 工具参数列表
     * @param sourceTool 来源工具
     * @param argumentPath 参数路径
     * @param defaultValue 默认值
     * @param minimumValue minimum value
     * @param maximumValue maximum value
     * @param suggestedValue suggested value
     * @return 整数参数
     * @throws MCPInvalidToolArgumentException 命中方法体中的异常分支
     */
    private static int getIntegerArgument(final MCPToolArguments toolArguments, final String sourceTool, final String argumentPath, final int defaultValue, final int minimumValue,
                                          final int maximumValue, final int suggestedValue) {
        try {
            return toolArguments.getIntegerArgument(argumentPath, defaultValue, minimumValue, maximumValue);
        } catch (final MCPInvalidRequestException ex) {
            throw new MCPInvalidToolArgumentException(sourceTool, sourceTool, argumentPath, minimumValue, maximumValue, suggestedValue, ex);
        }
    }
    
    static void putIfNotEmpty(final Map<String, Object> target, final String key, final String value) {
        if (!value.isEmpty()) {
            target.put(key, value);
        }
    }
}
