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

package org.apache.shardingsphere.mcp.feature.readwritesplitting.completion;

import org.apache.shardingsphere.mcp.api.capability.completion.MCPCompletionCandidate;
import org.apache.shardingsphere.mcp.api.capability.completion.MCPCompletionHandler;
import org.apache.shardingsphere.mcp.api.capability.completion.MCPCompletionHandlerResult;
import org.apache.shardingsphere.mcp.api.capability.completion.MCPCompletionRequest;
import org.apache.shardingsphere.mcp.feature.readwritesplitting.ReadwriteSplittingFeatureDefinition;
import org.apache.shardingsphere.mcp.feature.readwritesplitting.tool.service.ReadwriteSplittingInspectionService;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;

import java.util.Map;
import java.util.Objects;

/**
 * 由 {@link org.apache.shardingsphere.mcp.feature.readwritesplitting.ReadwriteSplittingMCPHandlerProvider#getCompletionHandlers} 构造。调用方可通过 {@link MCPCompletionHandler} 的契约使用该实现。
 * Readwrite-splitting load-balance algorithm completion handler.
 */
public final class ReadwriteSplittingLoadBalanceAlgorithmCompletionHandler implements MCPCompletionHandler<MCPFeatureRequestContext> {
    
    private final ReadwriteSplittingInspectionService inspectionService = new ReadwriteSplittingInspectionService();
    
    /**
     * 匹配的上下文类型为 {@code MCPFeatureRequestContext.class}.
     *
     * @see MCPCompletionHandler#getContextType
     */
    @Override
    public Class<MCPFeatureRequestContext> getContextType() {
        return MCPFeatureRequestContext.class;
    }
    
    /**
     * 此方法实现 {@link MCPCompletionHandler#supports} 定义的契约.
     */
    @Override
    public boolean supports(final MCPCompletionRequest request) {
        return ReadwriteSplittingFeatureDefinition.LOAD_BALANCER_TYPE_FIELD.equals(request.getArgumentName()) && isReadwriteSplittingReference(request);
    }
    
    /**
     * 上层入口见 {@link #supports}.
     *
     * @param request 请求
     * @return 条件满足时返回 true
     */
    private boolean isReadwriteSplittingReference(final MCPCompletionRequest request) {
        String reference = request.getDescriptor().getReference();
        return ReadwriteSplittingFeatureDefinition.PLAN_RULE_PROMPT_NAME.equals(reference)
                || ReadwriteSplittingFeatureDefinition.LOAD_BALANCE_ALGORITHM_PLUGINS_RESOURCE_URI.equals(reference);
    }
    
    /**
     * 此方法实现 {@link MCPCompletionHandler#complete} 定义的契约.
     */
    @Override
    public MCPCompletionHandlerResult complete(final MCPFeatureRequestContext handlerContext, final MCPCompletionRequest request) {
        return new MCPCompletionHandlerResult(inspectionService.queryLoadBalanceAlgorithmPlugins(handlerContext.getQueryFacade()).stream()
                .map(this::createAlgorithmCandidate).filter(each -> !each.getValue().isEmpty()).toList());
    }
    
    /**
     * 处理 {@code createAlgorithmCandidate} 时使用 {@link MCPCompletionCandidate}.
     *
     * @param row 数据行
     * @return {@code MCPCompletionCandidate} 类型的结果
     */
    private MCPCompletionCandidate createAlgorithmCandidate(final Map<String, Object> row) {
        String value = Objects.toString(row.getOrDefault("type", row.getOrDefault("name", "")), "").trim();
        String label = Objects.toString(row.getOrDefault("description", "load-balance algorithm"), "load-balance algorithm");
        return new MCPCompletionCandidate(value, label, "readwrite-splitting-load-balance-algorithm");
    }
}
