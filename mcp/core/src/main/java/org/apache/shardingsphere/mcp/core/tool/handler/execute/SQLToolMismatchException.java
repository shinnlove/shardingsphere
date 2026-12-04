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

import lombok.Getter;
import org.apache.shardingsphere.mcp.api.exception.MCPUnsupportedException;

import java.util.Map;

/**
 * 在 MCP 服务 路径上报告 {@code SQLToolMismatch} 错误。可从 {@link ExecuteQueryToolHandler#checkReadOnlyQuery} 的构造位置查看触发条件。
 * Exception for SQL sent to the wrong MCP execution tool.
 */
@Getter
public final class SQLToolMismatchException extends MCPUnsupportedException {
    
    private static final long serialVersionUID = 4446140739545147946L;
    
    private final String sourceTool;
    
    private final String targetTool;
    
    private final ClassificationResult classificationResult;
    
    private final Map<String, Object> suggestedArguments;
    
    /**
     * 把错误信息传给 {@code MCPUnsupportedException}，使捕获方可读取这次失败的信息.
     *
     * @param message 消息
     * @param sourceTool 来源工具
     * @param targetTool 目标工具
     * @param classificationResult classification result
     * @param suggestedArguments suggested arguments
     */
    public SQLToolMismatchException(final String message, final String sourceTool, final String targetTool,
                                    final ClassificationResult classificationResult, final Map<String, Object> suggestedArguments) {
        super(message);
        this.sourceTool = sourceTool;
        this.targetTool = targetTool;
        this.classificationResult = classificationResult;
        this.suggestedArguments = suggestedArguments;
    }
}
