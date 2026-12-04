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

package org.apache.shardingsphere.mcp.core.completion.handler;

import org.apache.shardingsphere.mcp.api.capability.completion.MCPCompletionCandidate;
import org.apache.shardingsphere.mcp.api.capability.completion.MCPCompletionHandler;
import org.apache.shardingsphere.mcp.api.capability.completion.MCPCompletionHandlerResult;
import org.apache.shardingsphere.mcp.api.capability.completion.MCPCompletionRequest;
import org.apache.shardingsphere.mcp.support.MCPFeatureRequestContext;
import org.apache.shardingsphere.mcp.support.descriptor.MCPDescriptorCatalogIndex;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowContextSnapshot;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowFieldNames;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowLifecycle;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 由 {@link org.apache.shardingsphere.mcp.core.handler.core.CoreHandlerProvider#getCompletionHandlers} 构造。调用方可通过 {@link MCPCompletionHandler} 的契约使用该实现。
 * Workflow plan id completion handler.
 */
public final class WorkflowPlanIdCompletionHandler implements MCPCompletionHandler<MCPFeatureRequestContext> {
    
    private static final Set<String> COMPLETION_ELIGIBLE_WORKFLOW_STATUSES = Set.of(WorkflowLifecycle.STATUS_AWAITING_MANUAL_EXECUTION,
            WorkflowLifecycle.STATUS_EXECUTED, WorkflowLifecycle.STATUS_FAILED, WorkflowLifecycle.STATUS_PLANNED, WorkflowLifecycle.STATUS_PREVIEWED, WorkflowLifecycle.STATUS_VALIDATED);
    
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
        return WorkflowFieldNames.PLAN_ID.equals(request.getArgumentName());
    }
    
    /**
     * 创建 {@link MCPCompletionHandlerResult} 作为返回值.
     *
     * @see MCPCompletionHandler#complete
     */
    @Override
    public MCPCompletionHandlerResult complete(final MCPFeatureRequestContext handlerContext, final MCPCompletionRequest request) {
        return new MCPCompletionHandlerResult(completePlanIds(handlerContext, request));
    }
    
    /**
     * 处理 {@code completePlanIds} 时使用 {@link MCPCompletionCandidate}.
     *
     * @param handlerContext 处理器上下文
     * @param request 请求
     * @return 结果集合，元素类型为 {@code MCPCompletionCandidate}
     */
    private List<MCPCompletionCandidate> completePlanIds(final MCPFeatureRequestContext handlerContext, final MCPCompletionRequest request) {
        Collection<String> workflowKinds = MCPDescriptorCatalogIndex.findWorkflowKindsByCompletionTarget(request.getDescriptor());
        return handlerContext.getWorkflowSessionContext().list().stream()
                .filter(this::isCompletionEligiblePlan)
                .filter(each -> isAllowedWorkflowKind(each, workflowKinds))
                .map(each -> new MCPCompletionCandidate(each.getPlanId(), String.format("%s %s", each.getWorkflowKind(), each.getStatus()), "workflow-session", each.getUpdateTime(),
                        "recent-plan-first-for-plan_id"))
                .toList();
    }
    
    private boolean isCompletionEligiblePlan(final WorkflowContextSnapshot snapshot) {
        return COMPLETION_ELIGIBLE_WORKFLOW_STATUSES.contains(Objects.toString(snapshot.getStatus(), ""));
    }
    
    private boolean isAllowedWorkflowKind(final WorkflowContextSnapshot snapshot, final Collection<String> workflowKinds) {
        return workflowKinds.isEmpty() || workflowKinds.contains(Objects.toString(snapshot.getWorkflowKind(), ""));
    }
}
