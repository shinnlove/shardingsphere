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
import org.apache.shardingsphere.mcp.feature.shadow.tool.model.ShadowAlgorithmCleanupWorkflowRequest;
import org.apache.shardingsphere.mcp.feature.shadow.tool.model.ShadowDefaultAlgorithmWorkflowRequest;
import org.apache.shardingsphere.mcp.feature.shadow.tool.model.ShadowRuleWorkflowRequest;
import org.apache.shardingsphere.mcp.support.database.spi.MCPFeatureQueryFacade;
import org.apache.shardingsphere.mcp.support.workflow.model.ValidationReport;
import org.apache.shardingsphere.mcp.support.workflow.model.ValidationSection;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowContextSnapshot;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowIssueCode;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowLifecycle;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowAlgorithmUtils;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowArtifactBundle.ExecutableWorkflowArtifact;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowLifecycleUtils;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowRuleValueUtils;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowValidationSupport;
import org.apache.shardingsphere.mcp.support.workflow.spi.MCPWorkflowApplyArtifactValidator;
import org.apache.shardingsphere.mcp.support.workflow.spi.MCPWorkflowRuntimeHandler;
import org.apache.shardingsphere.shadow.spi.ShadowAlgorithm;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 由 {@link org.apache.shardingsphere.mcp.feature.shadow.ShadowMCPHandlerProvider#getWorkflowDefinitions} 构造。调用方可通过 {@link MCPWorkflowRuntimeHandler} 的契约使用该实现。
 * Shadow workflow validation service.
 */
public final class ShadowWorkflowValidationService implements MCPWorkflowRuntimeHandler, MCPWorkflowApplyArtifactValidator {
    
    private final WorkflowValidationSupport validationSupport = new WorkflowValidationSupport();
    
    private final ShadowInspectionService inspectionService = new ShadowInspectionService();
    
    /**
     * 处理 {@code validate} 时使用 {@link ValidationReport}.
     *
     * @see MCPWorkflowRuntimeHandler#validate
     */
    @Override
    public ValidationReport validate(final WorkflowContextSnapshot snapshot, final MCPFeatureQueryFacade queryFacade) {
        ValidationReport result = new ValidationReport();
        queryFacade.checkDatabaseCapability(snapshot.getRequest().getDatabase());
        result.setRuleValidation(validateByRequestType(snapshot, queryFacade, result));
        result.setOverallStatus(validationSupport.resolveOverallStatus(result.getRuleValidation()));
        return result;
    }
    
    /**
     * 此方法实现 {@link MCPWorkflowRuntimeHandler#validate} 定义的契约.
     */
    @Override
    public List<Map<String, Object>> validate(final WorkflowContextSnapshot snapshot, final Collection<ExecutableWorkflowArtifact> artifacts) {
        List<Map<String, Object>> result = new LinkedList<>();
        for (ExecutableWorkflowArtifact each : artifacts) {
            addRuleDistSQLIssues(result, snapshot, each.sql(), each.displaySql());
        }
        return result;
    }
    
    /**
     * 满足 {@code !isCreateOrAlterShadowDistSQL(sql)}时提前结束本次处理.
     *
     * @param issues issues
     * @param snapshot 快照
     * @param sql SQL
     * @param displaySql display sql
     */
    private void addRuleDistSQLIssues(final List<Map<String, Object>> issues, final WorkflowContextSnapshot snapshot, final String sql, final String displaySql) {
        if (!isCreateOrAlterShadowDistSQL(sql)) {
            return;
        }
        if (snapshot.getRequest() instanceof ShadowRuleWorkflowRequest request) {
            addShadowAlgorithmIssue(issues, request.getAlgorithmType(), request.getAlgorithmProperties(), displaySql);
        }
        if (snapshot.getRequest() instanceof ShadowDefaultAlgorithmWorkflowRequest request) {
            addShadowAlgorithmIssue(issues, request.getAlgorithmType(), request.getAlgorithmProperties(), displaySql);
        }
    }
    
    /**
     * 上层入口见 {@link #addRuleDistSQLIssues}.
     *
     * @param sql SQL
     * @return 条件满足时返回 true
     */
    private boolean isCreateOrAlterShadowDistSQL(final String sql) {
        String actualSQL = sql.trim().toUpperCase(Locale.ENGLISH);
        return actualSQL.startsWith("CREATE SHADOW RULE") || actualSQL.startsWith("ALTER SHADOW RULE")
                || actualSQL.startsWith("CREATE DEFAULT SHADOW ALGORITHM") || actualSQL.startsWith("ALTER DEFAULT SHADOW ALGORITHM");
    }
    
    /**
     * {@code algorithmType}为空时提前结束本次处理.
     *
     * @param issues issues
     * @param algorithmType 算法类型
     * @param properties 属性集合
     * @param displaySql display sql
     */
    private void addShadowAlgorithmIssue(final List<Map<String, Object>> issues, final String algorithmType, final Map<String, String> properties, final String displaySql) {
        if (algorithmType.isEmpty()) {
            return;
        }
        if (!WorkflowAlgorithmUtils.isAlgorithmServiceAvailable(ShadowAlgorithm.class, algorithmType, properties)) {
            issues.add(validationSupport.createSQLExecutabilityIssue(String.format("Generated shadow DistSQL references algorithm `%s`, but it cannot be loaded or initialized by ShadowAlgorithm SPI.",
                    algorithmType), displaySql));
        }
    }
    
    private ValidationSection validateByRequestType(final WorkflowContextSnapshot snapshot, final MCPFeatureQueryFacade queryFacade,
                                                    final ValidationReport validationReport) {
        if (snapshot.getRequest() instanceof ShadowRuleWorkflowRequest) {
            return validateRule(snapshot, queryFacade, validationReport);
        }
        if (snapshot.getRequest() instanceof ShadowDefaultAlgorithmWorkflowRequest) {
            return validateDefaultAlgorithm(snapshot, queryFacade, validationReport);
        }
        return validateAlgorithmCleanup(snapshot, queryFacade, validationReport);
    }
    
    /**
     * 校验规则.
     *
     * @param snapshot 快照
     * @param queryFacade query facade
     * @param validationReport validation report
     * @return {@code ValidationSection} 类型的结果
     */
    private ValidationSection validateRule(final WorkflowContextSnapshot snapshot, final MCPFeatureQueryFacade queryFacade,
                                           final ValidationReport validationReport) {
        ShadowRuleWorkflowRequest request = (ShadowRuleWorkflowRequest) snapshot.getRequest();
        List<Map<String, Object>> rules = inspectionService.queryRules(queryFacade, request.getDatabase());
        boolean ruleExists = containsRule(rules, queryFacade, request.getDatabase(), request.getRuleName());
        boolean dropWorkflow = WorkflowLifecycleUtils.isDropWorkflow(snapshot);
        if (dropWorkflow == ruleExists) {
            addMismatch(validationReport, "shadow_rule", request.getRuleName(), "Shadow rule state does not match the planned DistSQL artifact.");
            return new ValidationSection(WorkflowLifecycle.STATUS_FAILED, rules, "Shadow rule state does not match the planned DistSQL artifact.");
        }
        if (!dropWorkflow && !validateRuleShape(rules, queryFacade, request, validationReport)) {
            return new ValidationSection(WorkflowLifecycle.STATUS_FAILED, rules, "Shadow rule shape differs from the planned DistSQL artifact.");
        }
        return new ValidationSection(WorkflowLifecycle.STATUS_PASSED, rules, "Shadow rule state matches the planned DistSQL artifact.");
    }
    
    /**
     * 校验默认算法.
     *
     * @param snapshot 快照
     * @param queryFacade query facade
     * @param validationReport validation report
     * @return {@code ValidationSection} 类型的结果
     */
    private ValidationSection validateDefaultAlgorithm(final WorkflowContextSnapshot snapshot, final MCPFeatureQueryFacade queryFacade,
                                                       final ValidationReport validationReport) {
        ShadowDefaultAlgorithmWorkflowRequest request = (ShadowDefaultAlgorithmWorkflowRequest) snapshot.getRequest();
        List<Map<String, Object>> defaultAlgorithm = inspectionService.queryDefaultAlgorithm(queryFacade, request.getDatabase());
        boolean exists = !defaultAlgorithm.isEmpty();
        boolean dropWorkflow = WorkflowLifecycleUtils.isDropWorkflow(snapshot);
        if (dropWorkflow == exists) {
            addMismatch(validationReport, "default_shadow_algorithm", request.getAlgorithmType(), "Default shadow algorithm state does not match the planned DistSQL artifact.");
            return new ValidationSection(WorkflowLifecycle.STATUS_FAILED, defaultAlgorithm, "Default shadow algorithm state does not match the planned DistSQL artifact.");
        }
        if (!dropWorkflow && !matchesDefaultAlgorithm(defaultAlgorithm, request)) {
            addMismatch(validationReport, "default_shadow_algorithm", request.getAlgorithmType(), "Default shadow algorithm type or properties differ from the planned artifact.");
            return new ValidationSection(WorkflowLifecycle.STATUS_FAILED, defaultAlgorithm, "Default shadow algorithm configuration differs from the planned artifact.");
        }
        return new ValidationSection(WorkflowLifecycle.STATUS_PASSED, defaultAlgorithm, "Default shadow algorithm state matches the planned DistSQL artifact.");
    }
    
    /**
     * 处理 {@code validateAlgorithmCleanup} 时使用 {@link ValidationSection}.
     *
     * @param snapshot 快照
     * @param queryFacade query facade
     * @param validationReport validation report
     * @return {@code ValidationSection} 类型的结果
     */
    private ValidationSection validateAlgorithmCleanup(final WorkflowContextSnapshot snapshot, final MCPFeatureQueryFacade queryFacade,
                                                       final ValidationReport validationReport) {
        ShadowAlgorithmCleanupWorkflowRequest request = (ShadowAlgorithmCleanupWorkflowRequest) snapshot.getRequest();
        List<Map<String, Object>> algorithms = inspectionService.queryAlgorithms(queryFacade, request.getDatabase());
        if (containsAlgorithm(algorithms, queryFacade, request.getDatabase(), request.getAlgorithmName())) {
            addMismatch(validationReport, "shadow_algorithm", request.getAlgorithmName(), "Shadow algorithm still exists after cleanup.");
            return new ValidationSection(WorkflowLifecycle.STATUS_FAILED, algorithms, "Shadow algorithm still exists after cleanup.");
        }
        return new ValidationSection(WorkflowLifecycle.STATUS_PASSED, algorithms, "Shadow algorithm cleanup state matches the planned DistSQL artifact.");
    }
    
    /**
     * 检查是否包含规则.
     *
     * @param rules 本次处理的规则集合
     * @param queryFacade query facade
     * @param databaseName 逻辑数据库名称
     * @param ruleName 规则名称
     * @return 条件满足时返回 true
     */
    private boolean containsRule(final List<Map<String, Object>> rules, final MCPFeatureQueryFacade queryFacade, final String databaseName, final String ruleName) {
        return rules.stream().anyMatch(each -> queryFacade.isSameIdentifier(
                databaseName, IdentifierScope.TABLE, ruleName, WorkflowRuleValueUtils.getRuleValue(each, "rule_name")));
    }
    
    /**
     * 上层入口见 {@link #validateRule}.
     *
     * @param rules 本次处理的规则集合
     * @param queryFacade query facade
     * @param request 请求
     * @param validationReport validation report
     * @return 条件满足时返回 true
     */
    private boolean validateRuleShape(final List<Map<String, Object>> rules, final MCPFeatureQueryFacade queryFacade,
                                      final ShadowRuleWorkflowRequest request, final ValidationReport validationReport) {
        List<Map<String, Object>> matchingRules = rules.stream().filter(each -> queryFacade.isSameIdentifier(
                request.getDatabase(), IdentifierScope.TABLE, request.getRuleName(), WorkflowRuleValueUtils.getRuleValue(each, "rule_name"))).toList();
        if (1 != matchingRules.size()) {
            addMismatch(validationReport, "shadow_rule.row_count", "1", String.valueOf(matchingRules.size()),
                    "Shadow rule row count differs from the single table and algorithm planned by this workflow.");
            return false;
        }
        Map<String, Object> rule = matchingRules.getFirst();
        if (!queryFacade.isSameIdentifier(request.getDatabase(), IdentifierScope.TABLE,
                request.getSourceStorageUnit(), WorkflowRuleValueUtils.getRuleValue(rule, "source_name"))) {
            addMismatch(validationReport, "shadow_rule.source_name", request.getSourceStorageUnit(), WorkflowRuleValueUtils.getRuleValue(rule, "source_name"),
                    "Shadow rule source storage unit differs from the planned artifact.");
            return false;
        }
        if (!queryFacade.isSameIdentifier(request.getDatabase(), IdentifierScope.TABLE,
                request.getShadowStorageUnit(), WorkflowRuleValueUtils.getRuleValue(rule, "shadow_name"))) {
            addMismatch(validationReport, "shadow_rule.shadow_name", request.getShadowStorageUnit(), WorkflowRuleValueUtils.getRuleValue(rule, "shadow_name"),
                    "Shadow rule shadow storage unit differs from the planned artifact.");
            return false;
        }
        if (!queryFacade.isSameIdentifier(request.getDatabase(), IdentifierScope.TABLE,
                request.getTableName(), WorkflowRuleValueUtils.getRuleValue(rule, "shadow_table"))) {
            addMismatch(validationReport, "shadow_rule.shadow_table", request.getTableName(), WorkflowRuleValueUtils.getRuleValue(rule, "shadow_table"),
                    "Shadow table differs from the planned artifact.");
            return false;
        }
        String actualAlgorithmType = WorkflowRuleValueUtils.getRuleValue(rule, "algorithm_type");
        if (!actualAlgorithmType.equalsIgnoreCase(request.getAlgorithmType())) {
            addMismatch(validationReport, "shadow_rule.algorithm_type", request.getAlgorithmType(), actualAlgorithmType,
                    "Shadow algorithm type differs from the planned artifact.");
            return false;
        }
        Map<String, String> actualAlgorithmProperties = WorkflowAlgorithmUtils.createPropertyMap(rule.get("algorithm_props"));
        if (!actualAlgorithmProperties.equals(request.getAlgorithmProperties())) {
            addMismatch(validationReport, "shadow_rule.algorithm_properties", request.getAlgorithmProperties().toString(), actualAlgorithmProperties.toString(),
                    "Shadow algorithm properties differ from the planned artifact.");
            return false;
        }
        return true;
    }
    
    private boolean matchesDefaultAlgorithm(final List<Map<String, Object>> rows, final ShadowDefaultAlgorithmWorkflowRequest request) {
        return 1 == rows.size() && WorkflowRuleValueUtils.getRuleValue(rows.getFirst(), "type").equalsIgnoreCase(request.getAlgorithmType())
                && WorkflowAlgorithmUtils.createPropertyMap(rows.getFirst().get("props")).equals(request.getAlgorithmProperties());
    }
    
    /**
     * 检查是否包含算法.
     *
     * @param algorithms 算法集合
     * @param queryFacade query facade
     * @param databaseName 逻辑数据库名称
     * @param algorithmName 配置中引用的算法名
     * @return 条件满足时返回 true
     */
    private boolean containsAlgorithm(final List<Map<String, Object>> algorithms, final MCPFeatureQueryFacade queryFacade,
                                      final String databaseName, final String algorithmName) {
        return algorithms.stream().anyMatch(each -> queryFacade.isSameIdentifier(databaseName, IdentifierScope.TABLE, algorithmName,
                WorkflowRuleValueUtils.getRuleValue(each, "shadow_algorithm_name")));
    }
    
    /**
     * 由 {@link #validateRule} 和 {@link #validateDefaultAlgorithm} 复用该处理步骤.
     *
     * @param validationReport validation report
     * @param field 字段
     * @param expected expected
     * @param impact impact
     */
    private void addMismatch(final ValidationReport validationReport, final String field, final String expected, final String impact) {
        addMismatch(validationReport, field, expected, "", impact);
    }
    
    /**
     * 可从本类的 {@link #validateRuleShape} 跟入此方法.
     *
     * @param validationReport validation report
     * @param field 字段
     * @param expected expected
     * @param actual 实际
     * @param impact impact
     */
    private void addMismatch(final ValidationReport validationReport, final String field, final String expected, final String actual, final String impact) {
        validationReport.getMismatches().add(validationSupport.createMismatch(WorkflowIssueCode.RULE_STATE_MISMATCH, field, expected, actual,
                impact, "Inspect current shadow DistSQL-visible state and re-apply or re-plan the workflow."));
    }
}
