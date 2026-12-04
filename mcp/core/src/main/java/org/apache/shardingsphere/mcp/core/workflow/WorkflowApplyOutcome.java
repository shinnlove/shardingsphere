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

package org.apache.shardingsphere.mcp.core.workflow;

import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowContextSnapshot;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowIssue;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowIssueCode;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowLifecycle;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowArtifactBundle;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowArtifactPayloadUtils;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 由 {@link WorkflowExecutionService#apply} 构造。
 * Mutable outcome collected while applying workflow artifacts.
 */
final class WorkflowApplyOutcome {
    
    private final List<Map<String, Object>> stepResults = new LinkedList<>();
    
    private final List<Map<String, Object>> issues = new LinkedList<>();
    
    /**
     * 将调用交给 {@code stepResults.add}.
     *
     * @param artifact artifact
     */
    void addExecutedArtifact(final WorkflowArtifactBundle.ExecutableWorkflowArtifact artifact) {
        stepResults.add(createStepResult(WorkflowArtifactPayloadUtils.ARTIFACT_TYPE_RULE_DISTSQL, WorkflowLifecycle.STATUS_PASSED, artifact.displaySql()));
    }
    
    /**
     * 对 {@code stepResults} 执行追加条目操作.
     *
     * @param artifactSql artifact sql
     * @param errorMessage 错误消息
     */
    void addFailedArtifact(final String artifactSql, final String errorMessage) {
        stepResults.add(createStepResult(WorkflowArtifactPayloadUtils.ARTIFACT_TYPE_RULE_DISTSQL, WorkflowLifecycle.STATUS_FAILED, artifactSql));
        issues.add(new WorkflowIssue(WorkflowIssueCode.RULE_EXECUTION_FAILED, "error", WorkflowLifecycle.STEP_EXECUTING, errorMessage,
                "Fix the failed artifact and retry execution.", true,
                Map.of("artifact_type", WorkflowArtifactPayloadUtils.ARTIFACT_TYPE_RULE_DISTSQL, "sql", artifactSql)).toMap());
    }
    
    /**
     * 将调用交给 {@code issues.add}.
     *
     * @param issue issue
     */
    void addIssue(final Map<String, Object> issue) {
        issues.add(issue);
    }
    
    /**
     * 将调用交给 {@code issues.add}.
     *
     * @param issueCode issue code
     * @param errorMessage 错误消息
     * @param mismatches mismatches
     */
    void addSynchronizationFailure(final String issueCode, final String errorMessage, final List<Map<String, Object>> mismatches) {
        issues.add(new WorkflowIssue(issueCode, "error", WorkflowLifecycle.STEP_EXECUTED, errorMessage,
                "Inspect mismatches and re-run validation after the Proxy state converges.", true, Map.of("mismatches", mismatches)).toMap());
    }
    
    /**
     * 将调用交给 {@code issues.add}.
     */
    void addSecretReferenceManualExecutionRequired() {
        issues.add(new WorkflowIssue(WorkflowIssueCode.SECRET_REFERENCE_MANUAL_EXECUTION_REQUIRED, "error", WorkflowLifecycle.STEP_REVIEW,
                "Sensitive placeholders require manual execution outside MCP.",
                "Review manual artifacts, replace neutral placeholders outside MCP, and execute them through the normal operational channel.", true, Map.of()).toMap());
    }
    
    /**
     * 从新建的 {@link WorkflowApplyResponseBuilder} 开始计算，返回表达式最终取 {@code build} 的结果，类型为 {@code Map<String,Object>}.
     *
     * @param status 状态
     * @param snapshot 快照
     * @param executionMode 执行模式
     * @param manualArtifactPackage manual artifact package
     * @return 按键组织的结果映射
     */
    Map<String, Object> createResponse(final String status, final WorkflowContextSnapshot snapshot, final String executionMode, final Map<String, Object> manualArtifactPackage) {
        return new WorkflowApplyResponseBuilder().build(snapshot, status, executionMode,
                issues, stepResults, manualArtifactPackage);
    }
    
    /**
     * 由 {@link #addExecutedArtifact} 和 {@link #addFailedArtifact} 复用该处理步骤.
     *
     * @param artifactType artifact type
     * @param status 状态
     * @param sql SQL
     * @return 结果
     */
    private static Map<String, Object> createStepResult(final String artifactType, final String status, final String sql) {
        Map<String, Object> result = new LinkedHashMap<>(4, 1F);
        result.put("artifact_type", artifactType);
        result.put("status", status);
        result.put("sql", sql);
        return result;
    }
}
