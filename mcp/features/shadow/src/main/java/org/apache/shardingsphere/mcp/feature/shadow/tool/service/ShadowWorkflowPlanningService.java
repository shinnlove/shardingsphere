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

package org.apache.shardingsphere.mcp.feature.shadow.tool.service;

import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.mcp.feature.shadow.ShadowFeatureDefinition;
import org.apache.shardingsphere.mcp.feature.shadow.tool.model.ShadowAlgorithmCleanupWorkflowRequest;
import org.apache.shardingsphere.mcp.feature.shadow.tool.model.ShadowDefaultAlgorithmWorkflowRequest;
import org.apache.shardingsphere.mcp.feature.shadow.tool.model.ShadowRuleWorkflowRequest;
import org.apache.shardingsphere.mcp.support.database.spi.MCPFeatureQueryFacade;
import org.apache.shardingsphere.mcp.support.workflow.WorkflowSessionContext;
import org.apache.shardingsphere.mcp.support.workflow.model.AlgorithmCandidate;
import org.apache.shardingsphere.mcp.support.workflow.model.AlgorithmPropertyRequirement;
import org.apache.shardingsphere.mcp.support.workflow.model.ClarifiedIntent;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowContextSnapshot;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowIssue;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowIssueCode;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowKind;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowLifecycle;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowRequest;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowPlanningSupport;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowRuleValueUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * MCP 服务中的{@code ShadowWorkflowPlanningService}，保存{@code planningSupport}、{@code inspectionService}、{@code algorithmRecommendationService}。
 * Shadow workflow planning service.
 */
public final class ShadowWorkflowPlanningService {
    
    private static final List<String> SUPPORTED_RULE_OPERATION_TYPES = List.of(
            WorkflowLifecycle.OPERATION_CREATE, WorkflowLifecycle.OPERATION_ALTER, WorkflowLifecycle.OPERATION_DROP);
    
    private static final List<String> SUPPORTED_CLEANUP_OPERATION_TYPES = List.of(WorkflowLifecycle.OPERATION_DROP);
    
    private static final List<String> RULE_INTERACTION_STEPS = List.of(
            "Confirm database, rule name, storage units, table and algorithm",
            "Inspect DistSQL-visible shadow rules, table rules and algorithms",
            "Generate shadow rule DistSQL artifacts",
            "Review artifacts and choose execution mode",
            "Execute or export artifacts",
            "Validate and summarize");
    
    private static final List<String> DEFAULT_ALGORITHM_INTERACTION_STEPS = List.of(
            "Confirm database and default shadow algorithm intent",
            "Inspect configured and default shadow algorithms",
            "Generate default shadow algorithm DistSQL artifacts",
            "Review artifacts and choose execution mode",
            "Execute or export artifacts",
            "Validate and summarize");
    
    private static final List<String> CLEANUP_INTERACTION_STEPS = List.of(
            "Confirm database and shadow algorithm name",
            "Inspect configured algorithms, table-rule references and default algorithm",
            "Generate safe shadow algorithm cleanup DistSQL only when unused",
            "Review artifacts and choose execution mode",
            "Execute or export artifacts",
            "Validate and summarize");
    
    private static final List<String> VALIDATION_LAYERS = List.of("rules", "algorithms");
    
    private static final String ALGORITHM_ARTIFACT_READY_MESSAGE = "Please use a shadow algorithm visible in the current Proxy and provide required properties.";
    
    private final WorkflowPlanningSupport planningSupport = new WorkflowPlanningSupport();
    
    private final ShadowInspectionService inspectionService = new ShadowInspectionService();
    
    private final ShadowAlgorithmRecommendationService algorithmRecommendationService = new ShadowAlgorithmRecommendationService();
    
    private final ShadowAlgorithmPropertyTemplateService algorithmPropertyTemplateService = new ShadowAlgorithmPropertyTemplateService();
    
    private final ShadowDistSQLPlanningService distSQLPlanningService = new ShadowDistSQLPlanningService();
    
    /**
     * Plan shadow rule workflow.
     *
     * @param workflowSessionContext workflow session context
     * @param queryFacade query facade
     * @param request workflow request
     * @return workflow snapshot
     */
    public WorkflowContextSnapshot planRule(final WorkflowSessionContext workflowSessionContext, final MCPFeatureQueryFacade queryFacade,
                                            final ShadowRuleWorkflowRequest request) {
        WorkflowContextSnapshot result = workflowSessionContext.getOrCreate(request.getPlanId());
        ShadowRuleWorkflowRequest mergedRequest = prepareSnapshot(result, request, ShadowFeatureDefinition.RULE_WORKFLOW_KIND,
                WorkflowLifecycle.OPERATION_CREATE, "Shadow rule workflow plan.", RULE_INTERACTION_STEPS);
        result.getResourceUriTemplates().addAll(List.of(ShadowFeatureDefinition.STORAGE_UNITS_RESOURCE_URI,
                ShadowFeatureDefinition.SINGLE_TABLES_RESOURCE_URI, ShadowFeatureDefinition.SINGLE_TABLE_RESOURCE_URI));
        planningSupport.applyResolvedIntent(mergedRequest, result.getClarifiedIntent());
        if (!planningSupport.ensureSupportedOperationType(result.getClarifiedIntent(), SUPPORTED_RULE_OPERATION_TYPES, result)) {
            return planningSupport.persistPlanningInterruption(workflowSessionContext, result);
        }
        planAlgorithmsIfRequired(queryFacade, mergedRequest, result);
        if (!ensureRulePlanningContext(mergedRequest, result.getClarifiedIntent(), result)) {
            return planningSupport.persistPlanningInterruption(workflowSessionContext, result);
        }
        if (!isReadyForAlgorithmArtifactPlanning(mergedRequest, result)) {
            return workflowSessionContext.persist(result, WorkflowLifecycle.STEP_CLARIFYING, WorkflowLifecycle.STATUS_CLARIFYING);
        }
        queryFacade.checkDatabaseCapability(mergedRequest.getDatabase());
        if (!ensureRuleLifecycle(result.getClarifiedIntent(), mergedRequest, inspectionService.queryRules(queryFacade, mergedRequest.getDatabase()), result, queryFacade)) {
            return workflowSessionContext.persist(result, WorkflowLifecycle.STEP_FAILED, WorkflowLifecycle.STATUS_FAILED);
        }
        addRuleArtifact(result, mergedRequest, result.getClarifiedIntent().getOperationType());
        return workflowSessionContext.persist(result, WorkflowLifecycle.STEP_REVIEW, WorkflowLifecycle.STATUS_PLANNED);
    }
    
    /**
     * Plan default shadow algorithm workflow.
     *
     * @param workflowSessionContext workflow session context
     * @param queryFacade query facade
     * @param request workflow request
     * @return workflow snapshot
     */
    public WorkflowContextSnapshot planDefaultAlgorithm(final WorkflowSessionContext workflowSessionContext, final MCPFeatureQueryFacade queryFacade,
                                                        final ShadowDefaultAlgorithmWorkflowRequest request) {
        WorkflowContextSnapshot result = workflowSessionContext.getOrCreate(request.getPlanId());
        ShadowDefaultAlgorithmWorkflowRequest mergedRequest = prepareSnapshot(result, request, ShadowFeatureDefinition.DEFAULT_ALGORITHM_WORKFLOW_KIND,
                WorkflowLifecycle.OPERATION_CREATE, "Default shadow algorithm workflow plan.", DEFAULT_ALGORITHM_INTERACTION_STEPS);
        planningSupport.applyResolvedIntent(mergedRequest, result.getClarifiedIntent());
        if (!planningSupport.ensureSupportedOperationType(result.getClarifiedIntent(), SUPPORTED_RULE_OPERATION_TYPES, result)) {
            return planningSupport.persistPlanningInterruption(workflowSessionContext, result);
        }
        planAlgorithmsIfRequired(queryFacade, mergedRequest, result);
        if (!ensureDefaultAlgorithmPlanningContext(mergedRequest, result.getClarifiedIntent(), result)) {
            return planningSupport.persistPlanningInterruption(workflowSessionContext, result);
        }
        if (!ensureDefaultAlgorithmType(mergedRequest, result)) {
            return workflowSessionContext.persist(result, WorkflowLifecycle.STEP_FAILED, WorkflowLifecycle.STATUS_FAILED);
        }
        boolean exists = !inspectionService.queryDefaultAlgorithm(queryFacade, mergedRequest.getDatabase()).isEmpty();
        if (!planningSupport.ensureLifecycleState("Default shadow algorithm", result.getClarifiedIntent(), exists, result)) {
            return workflowSessionContext.persist(result, WorkflowLifecycle.STEP_FAILED, WorkflowLifecycle.STATUS_FAILED);
        }
        addDefaultAlgorithmArtifact(result, mergedRequest, result.getClarifiedIntent().getOperationType());
        return workflowSessionContext.persist(result, WorkflowLifecycle.STEP_REVIEW, WorkflowLifecycle.STATUS_PLANNED);
    }
    
    /**
     * Plan shadow algorithm cleanup workflow.
     *
     * @param workflowSessionContext workflow session context
     * @param queryFacade query facade
     * @param request workflow request
     * @return workflow snapshot
     */
    public WorkflowContextSnapshot planAlgorithmCleanup(final WorkflowSessionContext workflowSessionContext, final MCPFeatureQueryFacade queryFacade,
                                                        final ShadowAlgorithmCleanupWorkflowRequest request) {
        WorkflowContextSnapshot result = workflowSessionContext.getOrCreate(request.getPlanId());
        ShadowAlgorithmCleanupWorkflowRequest mergedRequest = prepareSnapshot(result, request, ShadowFeatureDefinition.ALGORITHM_CLEANUP_WORKFLOW_KIND,
                WorkflowLifecycle.OPERATION_DROP, "Shadow algorithm cleanup workflow plan.", CLEANUP_INTERACTION_STEPS);
        planningSupport.applyResolvedIntent(mergedRequest, result.getClarifiedIntent());
        if (!planningSupport.ensureSupportedOperationType(result.getClarifiedIntent(), SUPPORTED_CLEANUP_OPERATION_TYPES, result)) {
            return planningSupport.persistPlanningInterruption(workflowSessionContext, result);
        }
        if (!ensureCleanupPlanningContext(mergedRequest, result.getClarifiedIntent(), result)) {
            return planningSupport.persistPlanningInterruption(workflowSessionContext, result);
        }
        List<Map<String, Object>> algorithms = inspectionService.queryAlgorithms(queryFacade, mergedRequest.getDatabase());
        List<Map<String, Object>> tableRules = inspectionService.queryTableRules(queryFacade, mergedRequest.getDatabase());
        List<Map<String, Object>> defaultAlgorithm = inspectionService.queryDefaultAlgorithm(queryFacade, mergedRequest.getDatabase());
        queryFacade.checkDatabaseCapability(mergedRequest.getDatabase());
        if (!ensureAlgorithmCleanupState(mergedRequest, algorithms, tableRules, defaultAlgorithm, result, queryFacade)) {
            return workflowSessionContext.persist(result, WorkflowLifecycle.STEP_FAILED, WorkflowLifecycle.STATUS_FAILED);
        }
        result.getRuleArtifacts().add(distSQLPlanningService.planDropAlgorithm(mergedRequest.getAlgorithmName()));
        return workflowSessionContext.persist(result, WorkflowLifecycle.STEP_REVIEW, WorkflowLifecycle.STATUS_PLANNED);
    }
    
    /**
     * 返回值取自 {@code prepareSnapshot} 的调用结果，类型为 {@code ShadowRuleWorkflowRequest}.
     *
     * @param snapshot 快照
     * @param request 请求
     * @param workflowKind workflow kind
     * @param defaultOperationType default operation type
     * @param summary summary
     * @param interactionSteps interaction steps
     * @return {@code ShadowRuleWorkflowRequest} 类型的结果
     */
    private ShadowRuleWorkflowRequest prepareSnapshot(final WorkflowContextSnapshot snapshot, final ShadowRuleWorkflowRequest request, final WorkflowKind workflowKind,
                                                      final String defaultOperationType, final String summary, final List<String> interactionSteps) {
        ShadowRuleWorkflowRequest result = ShadowRuleWorkflowRequest.merge(snapshot.getRequest(), request);
        return planningSupport.prepareSnapshot(snapshot, workflowKind, result, null,
                planningSupport.createOperationIntent(result, defaultOperationType), summary, interactionSteps, VALIDATION_LAYERS);
    }
    
    /**
     * 返回值取自 {@code prepareSnapshot} 的调用结果，类型为 {@code ShadowDefaultAlgorithmWorkflowRequest}.
     *
     * @param snapshot 快照
     * @param request 请求
     * @param workflowKind workflow kind
     * @param defaultOperationType default operation type
     * @param summary summary
     * @param interactionSteps interaction steps
     * @return {@code ShadowDefaultAlgorithmWorkflowRequest} 类型的结果
     */
    private ShadowDefaultAlgorithmWorkflowRequest prepareSnapshot(final WorkflowContextSnapshot snapshot, final ShadowDefaultAlgorithmWorkflowRequest request,
                                                                  final WorkflowKind workflowKind, final String defaultOperationType, final String summary,
                                                                  final List<String> interactionSteps) {
        ShadowDefaultAlgorithmWorkflowRequest result = ShadowDefaultAlgorithmWorkflowRequest.merge(snapshot.getRequest(), request);
        return planningSupport.prepareSnapshot(snapshot, workflowKind, result, null,
                planningSupport.createOperationIntent(result, defaultOperationType), summary, interactionSteps, VALIDATION_LAYERS);
    }
    
    /**
     * 返回值取自 {@code prepareSnapshot} 的调用结果，类型为 {@code ShadowAlgorithmCleanupWorkflowRequest}.
     *
     * @param snapshot 快照
     * @param request 请求
     * @param workflowKind workflow kind
     * @param defaultOperationType default operation type
     * @param summary summary
     * @param interactionSteps interaction steps
     * @return {@code ShadowAlgorithmCleanupWorkflowRequest} 类型的结果
     */
    private ShadowAlgorithmCleanupWorkflowRequest prepareSnapshot(final WorkflowContextSnapshot snapshot, final ShadowAlgorithmCleanupWorkflowRequest request,
                                                                  final WorkflowKind workflowKind, final String defaultOperationType, final String summary,
                                                                  final List<String> interactionSteps) {
        ShadowAlgorithmCleanupWorkflowRequest result = ShadowAlgorithmCleanupWorkflowRequest.merge(snapshot.getRequest(), request);
        return planningSupport.prepareSnapshot(snapshot, workflowKind, result, null,
                planningSupport.createFixedOperationIntent(result, defaultOperationType), summary, interactionSteps, VALIDATION_LAYERS);
    }
    
    /**
     * 上层入口见 {@link #planRule}.
     *
     * @param request 请求
     * @param clarifiedIntent clarified intent
     * @param snapshot 快照
     * @return 条件满足时返回 true
     */
    private boolean ensureRulePlanningContext(final ShadowRuleWorkflowRequest request, final ClarifiedIntent clarifiedIntent, final WorkflowContextSnapshot snapshot) {
        if (!ensureDatabase(request, clarifiedIntent, snapshot) || !ensureSupportedIdentifiers(snapshot, request.getDatabase(), request.getRuleName(), request.getSourceStorageUnit(),
                request.getShadowStorageUnit(), request.getTableName())) {
            return false;
        }
        List<String> missingInputs = new LinkedList<>();
        addMissingInput(missingInputs, request.getRuleName(), ShadowFeatureDefinition.RULE_FIELD);
        if (!WorkflowLifecycle.OPERATION_DROP.equalsIgnoreCase(request.getOperationType())) {
            addMissingInput(missingInputs, request.getSourceStorageUnit(), ShadowFeatureDefinition.SOURCE_STORAGE_UNIT_FIELD);
            addMissingInput(missingInputs, request.getShadowStorageUnit(), ShadowFeatureDefinition.SHADOW_STORAGE_UNIT_FIELD);
            addMissingInput(missingInputs, request.getTableName(), ShadowFeatureDefinition.TABLE_FIELD);
            addMissingInput(missingInputs, request.getAlgorithmType(), ShadowFeatureDefinition.ALGORITHM_TYPE_FIELD);
        }
        return ensureNoMissingInputs(missingInputs, clarifiedIntent, snapshot, "Shadow rule DistSQL requires explicit rule, storage unit, table and algorithm inputs.");
    }
    
    /**
     * 满足 {@code !ensureDatabase(request, clarifiedIntent, snapshot)}时返回 {@code false}.
     *
     * @param request 请求
     * @param clarifiedIntent clarified intent
     * @param snapshot 快照
     * @return 条件满足时返回 true
     */
    private boolean ensureDefaultAlgorithmPlanningContext(final ShadowDefaultAlgorithmWorkflowRequest request, final ClarifiedIntent clarifiedIntent, final WorkflowContextSnapshot snapshot) {
        if (!ensureDatabase(request, clarifiedIntent, snapshot)) {
            return false;
        }
        List<String> missingInputs = new LinkedList<>();
        if (!WorkflowLifecycle.OPERATION_DROP.equalsIgnoreCase(request.getOperationType())) {
            addMissingInput(missingInputs, request.getAlgorithmType(), ShadowFeatureDefinition.ALGORITHM_TYPE_FIELD);
        }
        return ensureNoMissingInputs(missingInputs, clarifiedIntent, snapshot, "Default shadow algorithm DistSQL requires an explicit algorithm type and properties.");
    }
    
    /**
     * 处理 {@code ensureDefaultAlgorithmType} 时使用 {@link WorkflowIssue}.
     *
     * @param request 请求
     * @param snapshot 快照
     * @return 条件满足时返回 true
     */
    private boolean ensureDefaultAlgorithmType(final ShadowDefaultAlgorithmWorkflowRequest request, final WorkflowContextSnapshot snapshot) {
        if (WorkflowLifecycle.OPERATION_DROP.equalsIgnoreCase(request.getOperationType())
                || ShadowFeatureDefinition.DEFAULT_ALGORITHM_TYPE.equalsIgnoreCase(request.getAlgorithmType())) {
            return true;
        }
        snapshot.getIssues().add(new WorkflowIssue(WorkflowIssueCode.ALGORITHM_CAPABILITY_CONFLICT, "error", WorkflowLifecycle.STEP_SELECTING_ALGORITHM,
                "Default shadow algorithm must implement the hint algorithm contract.",
                "Use algorithm_type=SQL_HINT for the default shadow algorithm.", false, Map.of("algorithm_type", request.getAlgorithmType())));
        snapshot.setStatus(WorkflowLifecycle.STATUS_FAILED);
        return false;
    }
    
    private boolean ensureCleanupPlanningContext(final ShadowAlgorithmCleanupWorkflowRequest request, final ClarifiedIntent clarifiedIntent, final WorkflowContextSnapshot snapshot) {
        return ensureDatabase(request, clarifiedIntent, snapshot) && ensureSupportedIdentifiers(snapshot, request.getDatabase(), request.getAlgorithmName())
                && ensureNoMissingInputs(request.getAlgorithmName().isEmpty() ? List.of(ShadowFeatureDefinition.ALGORITHM_NAME_FIELD) : List.of(), clarifiedIntent, snapshot,
                        "Shadow algorithm cleanup requires the configured algorithm name.");
    }
    
    /**
     * 处理 {@code ensureDatabase} 时使用 {@link WorkflowIssue}.
     *
     * @param request 请求
     * @param clarifiedIntent clarified intent
     * @param snapshot 快照
     * @return 条件满足时返回 true
     */
    private boolean ensureDatabase(final WorkflowRequest request, final ClarifiedIntent clarifiedIntent, final WorkflowContextSnapshot snapshot) {
        if (request.getDatabase().isEmpty()) {
            clarifiedIntent.getClarificationMessages().add("Please provide logical database first.");
            snapshot.getIssues().add(new WorkflowIssue(WorkflowIssueCode.DATABASE_REQUIRED, "error", WorkflowLifecycle.STEP_INTAKING,
                    "Database is required before planning shadow DistSQL.", "Provide the logical database name.", true, Map.of()));
            snapshot.setStatus(WorkflowLifecycle.STATUS_CLARIFYING);
            return false;
        }
        if (!ensureSupportedIdentifiers(snapshot, request.getDatabase())) {
            snapshot.setStatus(WorkflowLifecycle.STATUS_FAILED);
            return false;
        }
        return true;
    }
    
    /**
     * 可从本类的 {@link #ensureDatabase} 跟入此方法.
     *
     * @param snapshot 快照
     * @param identifiers identifiers
     * @return 条件满足时返回 true
     */
    private boolean ensureSupportedIdentifiers(final WorkflowContextSnapshot snapshot, final String... identifiers) {
        if (planningSupport.ensureOptionalSupportedIdentifiers("", List.of(identifiers), snapshot, WorkflowLifecycle.STEP_INTAKING)) {
            return true;
        }
        snapshot.setStatus(WorkflowLifecycle.STATUS_FAILED);
        return false;
    }
    
    private void planAlgorithmsIfRequired(final MCPFeatureQueryFacade queryFacade, final WorkflowRequest request, final WorkflowContextSnapshot snapshot) {
        if (!isDropWorkflow(snapshot.getClarifiedIntent()) && !request.getDatabase().isEmpty()) {
            planAlgorithms(queryFacade, request, snapshot);
        }
    }
    
    private boolean isReadyForAlgorithmArtifactPlanning(final WorkflowRequest request, final WorkflowContextSnapshot snapshot) {
        return isDropWorkflow(snapshot.getClarifiedIntent())
                || planningSupport.isReadyForArtifactPlanning(request, snapshot.getClarifiedIntent(), snapshot, findPropertyRequirements(request), ALGORITHM_ARTIFACT_READY_MESSAGE);
    }
    
    /**
     * 由 {@link #planAlgorithmsIfRequired} 和 {@link #isReadyForAlgorithmArtifactPlanning} 复用该处理步骤.
     *
     * @param clarifiedIntent clarified intent
     * @return 条件满足时返回 true
     */
    private boolean isDropWorkflow(final ClarifiedIntent clarifiedIntent) {
        return WorkflowLifecycle.OPERATION_DROP.equalsIgnoreCase(clarifiedIntent.getOperationType());
    }
    
    /**
     * 由 {@link #ensureRulePlanningContext} 和 {@link #ensureDefaultAlgorithmPlanningContext} 复用该处理步骤.
     *
     * @param missingInputs missing inputs
     * @param value 值
     * @param fieldName 字段名称
     */
    private void addMissingInput(final Collection<String> missingInputs, final String value, final String fieldName) {
        if (value.trim().isEmpty()) {
            missingInputs.add(fieldName);
        }
    }
    
    /**
     * {@code missingInputs}为空时返回 {@code true}.
     *
     * @param missingInputs missing inputs
     * @param clarifiedIntent clarified intent
     * @param snapshot 快照
     * @param message 消息
     * @return 条件满足时返回 true
     */
    private boolean ensureNoMissingInputs(final Collection<String> missingInputs, final ClarifiedIntent clarifiedIntent,
                                          final WorkflowContextSnapshot snapshot, final String message) {
        if (missingInputs.isEmpty()) {
            return true;
        }
        clarifiedIntent.getClarificationMessages().add(message);
        snapshot.getIssues().add(new WorkflowIssue(WorkflowIssueCode.RULE_INPUT_REQUIRED, "error", WorkflowLifecycle.STEP_INTAKING, message,
                "Provide the missing fields instead of guessing storage units, tables or algorithms.", true, Map.of("missing_inputs", missingInputs)));
        snapshot.setStatus(WorkflowLifecycle.STATUS_CLARIFYING);
        return false;
    }
    
    private boolean ensureRuleLifecycle(final ClarifiedIntent clarifiedIntent, final ShadowRuleWorkflowRequest request, final List<Map<String, Object>> rules,
                                        final WorkflowContextSnapshot snapshot, final MCPFeatureQueryFacade queryFacade) {
        return planningSupport.ensureLifecycleState("Shadow rule", clarifiedIntent,
                rules.stream().anyMatch(each -> queryFacade.isSameIdentifier(
                        request.getDatabase(), IdentifierScope.TABLE, request.getRuleName(), WorkflowRuleValueUtils.getRuleValue(each, "rule_name"))),
                snapshot);
    }
    
    /**
     * 处理 {@code ensureAlgorithmCleanupState} 时使用 {@link WorkflowIssue}.
     *
     * @param request 请求
     * @param algorithms 算法集合
     * @param tableRules 表规则集合
     * @param defaultAlgorithm 默认算法
     * @param snapshot 快照
     * @param queryFacade query facade
     * @return 条件满足时返回 true
     */
    private boolean ensureAlgorithmCleanupState(final ShadowAlgorithmCleanupWorkflowRequest request, final List<Map<String, Object>> algorithms,
                                                final List<Map<String, Object>> tableRules, final List<Map<String, Object>> defaultAlgorithm,
                                                final WorkflowContextSnapshot snapshot, final MCPFeatureQueryFacade queryFacade) {
        boolean configured = algorithms.stream().anyMatch(each -> queryFacade.isSameIdentifier(
                request.getDatabase(), IdentifierScope.TABLE, request.getAlgorithmName(), WorkflowRuleValueUtils.getRuleValue(each, "shadow_algorithm_name")));
        if (!configured) {
            snapshot.getIssues().add(new WorkflowIssue(WorkflowIssueCode.RULE_STATE_MISMATCH, "error", WorkflowLifecycle.STEP_DISCOVERING,
                    String.format("Shadow algorithm `%s` is not configured.", request.getAlgorithmName()),
                    "Inspect configured shadow algorithms before cleanup.", false, Map.of("algorithm", request.getAlgorithmName())));
            return false;
        }
        if (isReferencedByTableRule(queryFacade, request.getDatabase(), request.getAlgorithmName(), tableRules)
                || isDefaultAlgorithm(queryFacade, request.getDatabase(), request.getAlgorithmName(), defaultAlgorithm)) {
            snapshot.getIssues().add(new WorkflowIssue(WorkflowIssueCode.RULE_STATE_MISMATCH, "error", WorkflowLifecycle.STEP_DISCOVERING,
                    String.format("Shadow algorithm `%s` is still referenced.", request.getAlgorithmName()),
                    "Remove table-rule or default-algorithm references before cleanup.", false, Map.of("algorithm", request.getAlgorithmName())));
            return false;
        }
        return true;
    }
    
    private boolean isReferencedByTableRule(final MCPFeatureQueryFacade queryFacade, final String databaseName,
                                            final String algorithmName, final List<Map<String, Object>> tableRules) {
        return tableRules.stream().map(each -> WorkflowRuleValueUtils.getRuleValue(each, "shadow_algorithm_name"))
                .flatMap(each -> Arrays.stream(each.split(","))).map(String::trim).filter(each -> !each.isEmpty())
                .anyMatch(each -> queryFacade.isSameIdentifier(databaseName, IdentifierScope.TABLE, algorithmName, each));
    }
    
    /**
     * 判断默认算法条件是否成立.
     *
     * @param queryFacade query facade
     * @param databaseName 逻辑数据库名称
     * @param algorithmName 配置中引用的算法名
     * @param defaultAlgorithm 默认算法
     * @return 条件满足时返回 true
     */
    private boolean isDefaultAlgorithm(final MCPFeatureQueryFacade queryFacade, final String databaseName,
                                       final String algorithmName, final List<Map<String, Object>> defaultAlgorithm) {
        return defaultAlgorithm.stream().anyMatch(each -> queryFacade.isSameIdentifier(databaseName, IdentifierScope.TABLE, algorithmName,
                WorkflowRuleValueUtils.getRuleValue(each, "shadow_algorithm_name")));
    }
    
    private void planAlgorithms(final MCPFeatureQueryFacade queryFacade, final WorkflowRequest request, final WorkflowContextSnapshot snapshot) {
        List<AlgorithmCandidate> algorithmCandidates = algorithmRecommendationService.recommendShadowAlgorithms(
                request, inspectionService.queryAlgorithmPlugins(queryFacade), snapshot.getIssues());
        snapshot.getAlgorithmCandidates().addAll(algorithmCandidates);
        if (!algorithmCandidates.isEmpty()) {
            request.setAlgorithmType(algorithmCandidates.getFirst().getAlgorithmType());
        }
    }
    
    private List<AlgorithmPropertyRequirement> findPropertyRequirements(final WorkflowRequest request) {
        return algorithmPropertyTemplateService.findRequirements(request.getAlgorithmType());
    }
    
    private void addRuleArtifact(final WorkflowContextSnapshot snapshot, final ShadowRuleWorkflowRequest request, final String operationType) {
        if (WorkflowLifecycle.OPERATION_DROP.equalsIgnoreCase(operationType)) {
            snapshot.getRuleArtifacts().add(distSQLPlanningService.planDropRule(request.getRuleName()));
        } else if (WorkflowLifecycle.OPERATION_ALTER.equalsIgnoreCase(operationType)) {
            snapshot.getRuleArtifacts().add(distSQLPlanningService.planAlterRule(request));
        } else {
            snapshot.getRuleArtifacts().add(distSQLPlanningService.planCreateRule(request));
        }
    }
    
    private void addDefaultAlgorithmArtifact(final WorkflowContextSnapshot snapshot, final ShadowDefaultAlgorithmWorkflowRequest request, final String operationType) {
        if (WorkflowLifecycle.OPERATION_DROP.equalsIgnoreCase(operationType)) {
            snapshot.getRuleArtifacts().add(distSQLPlanningService.planDropDefaultAlgorithm());
        } else if (WorkflowLifecycle.OPERATION_ALTER.equalsIgnoreCase(operationType)) {
            snapshot.getRuleArtifacts().add(distSQLPlanningService.planAlterDefaultAlgorithm(request));
        } else {
            snapshot.getRuleArtifacts().add(distSQLPlanningService.planCreateDefaultAlgorithm(request));
        }
    }
}
