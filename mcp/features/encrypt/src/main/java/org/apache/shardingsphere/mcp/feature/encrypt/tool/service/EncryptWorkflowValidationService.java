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

package org.apache.shardingsphere.mcp.feature.encrypt.tool.service;

import org.apache.shardingsphere.database.connector.core.metadata.identifier.IdentifierScope;
import org.apache.shardingsphere.mcp.feature.encrypt.EncryptFeatureDefinition;
import org.apache.shardingsphere.mcp.feature.encrypt.tool.model.EncryptWorkflowRequest;
import org.apache.shardingsphere.mcp.support.database.spi.MCPFeatureQueryFacade;
import org.apache.shardingsphere.mcp.support.workflow.model.RuleWorkflowFeatureData;
import org.apache.shardingsphere.mcp.support.workflow.model.ValidationReport;
import org.apache.shardingsphere.mcp.support.workflow.model.ValidationSection;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowContextSnapshot;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowIssueCode;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowLifecycle;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowAlgorithmUtils;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowArtifactMaskUtils;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowLifecycleUtils;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowRuleValueUtils;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowSecretReferenceUtils;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowValidationSupport;
import org.apache.shardingsphere.mcp.support.workflow.spi.MCPWorkflowRuntimeHandler;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.mcp.feature.encrypt.EncryptMCPHandlerProvider#getWorkflowDefinitions} 构造。调用方可通过 {@link MCPWorkflowRuntimeHandler} 的契约使用该实现。
 * Encrypt workflow validation service.
 */
public final class EncryptWorkflowValidationService implements MCPWorkflowRuntimeHandler {
    
    private final WorkflowValidationSupport validationSupport = new WorkflowValidationSupport();
    
    private final EncryptRuleInspectionService ruleInspectionService = new EncryptRuleInspectionService();
    
    /**
     * 处理 {@code validate} 时使用 {@link ValidationReport}.
     *
     * @see MCPWorkflowRuntimeHandler#validate
     */
    @Override
    public ValidationReport validate(final WorkflowContextSnapshot snapshot, final MCPFeatureQueryFacade queryFacade) {
        ValidationReport result = new ValidationReport();
        EncryptWorkflowRequest request = (EncryptWorkflowRequest) snapshot.getRequest();
        List<Map<String, Object>> encryptRules = ruleInspectionService.queryEncryptRules(queryFacade, request.getDatabase(), request.getTable());
        queryFacade.checkDatabaseCapability(request.getDatabase());
        result.setRuleValidation(validateRules(snapshot, request, encryptRules, result, queryFacade));
        result.setOverallStatus(validationSupport.resolveOverallStatus(result.getRuleValidation()));
        return result;
    }
    
    /**
     * 校验规则集合.
     *
     * @param snapshot 快照
     * @param request 请求
     * @param encryptRules 加密规则集合
     * @param validationReport validation report
     * @param queryFacade query facade
     * @return {@code ValidationSection} 类型的结果
     */
    private ValidationSection validateRules(final WorkflowContextSnapshot snapshot,
                                            final EncryptWorkflowRequest request, final List<Map<String, Object>> encryptRules, final ValidationReport validationReport,
                                            final MCPFeatureQueryFacade queryFacade) {
        Optional<List<Map<String, Object>>> expectedRules = getExpectedRules(snapshot);
        if (expectedRules.isPresent()) {
            return validateExpectedRules(snapshot, expectedRules.get(), encryptRules, validationReport, queryFacade);
        }
        Optional<Map<String, Object>> actualRule = findEncryptRule(snapshot, encryptRules, queryFacade);
        if (WorkflowLifecycleUtils.isDropWorkflow(snapshot)) {
            if (actualRule.isEmpty()) {
                return new ValidationSection(WorkflowLifecycle.STATUS_PASSED, List.of(), "Encrypt rule has been removed.");
            }
            Map<String, Object> maskedActualRule = createMaskedRules(snapshot, List.of(actualRule.get())).getFirst();
            validationReport.getMismatches().add(validationSupport.createMismatch(WorkflowIssueCode.RULE_STATE_MISMATCH, "rule", "no encrypt rule",
                    String.valueOf(maskedActualRule),
                    "Encrypt rule still exists after drop.", "Drop the encrypt rule again or investigate the failure."));
            return new ValidationSection(WorkflowLifecycle.STATUS_FAILED, maskedActualRule, "Encrypt rule still exists.");
        }
        if (actualRule.isEmpty()) {
            validationReport.getMismatches().add(validationSupport.createMismatch(WorkflowIssueCode.RULE_STATE_MISMATCH, "rule", snapshot.getRequest().getColumn(), "",
                    "Encrypt rule is missing.", "Generate the encrypt rule artifact again and re-run validation."));
            return new ValidationSection(WorkflowLifecycle.STATUS_FAILED, List.of(), "Encrypt rule is missing.");
        }
        Map<String, Object> actualRuleValue = actualRule.get();
        List<Map<String, Object>> mismatches = new LinkedList<>();
        addIdentifierMismatch(mismatches, queryFacade, request.getDatabase(), "cipher_column", request.getOptions().getCipherColumnName(),
                WorkflowRuleValueUtils.getRuleValue(actualRuleValue, "cipher_column"), "Cipher column mapping does not match.");
        addIdentifierMismatch(mismatches, queryFacade, request.getDatabase(), "assisted_query_column",
                Boolean.TRUE.equals(request.getOptions().getRequiresEqualityFilter()) ? request.getOptions().getAssistedQueryColumnName() : "",
                WorkflowRuleValueUtils.getRuleValue(actualRuleValue, "assisted_query_column"), "Assisted-query column mapping does not match.");
        addIdentifierMismatch(mismatches, queryFacade, request.getDatabase(), "like_query_column",
                Boolean.TRUE.equals(request.getOptions().getRequiresLikeQuery()) ? request.getOptions().getLikeQueryColumnName() : "",
                WorkflowRuleValueUtils.getRuleValue(actualRuleValue, "like_query_column"), "LIKE-query column mapping does not match.");
        addAlgorithmTypeMismatch(mismatches, "encryptor_type", request.getAlgorithmType(),
                WorkflowRuleValueUtils.getRuleValue(actualRuleValue, "encryptor_type"), "Encrypt algorithm type does not match.");
        addAlgorithmTypeMismatch(mismatches, "assisted_query_type",
                Boolean.TRUE.equals(request.getOptions().getRequiresEqualityFilter()) ? request.getOptions().getAssistedQueryAlgorithmType() : "",
                WorkflowRuleValueUtils.getRuleValue(actualRuleValue, "assisted_query_type"), "Assisted-query algorithm type does not match.");
        addAlgorithmTypeMismatch(mismatches, "like_query_type",
                Boolean.TRUE.equals(request.getOptions().getRequiresLikeQuery()) ? request.getOptions().getLikeQueryAlgorithmType() : "",
                WorkflowRuleValueUtils.getRuleValue(actualRuleValue, "like_query_type"), "LIKE-query algorithm type does not match.");
        Map<String, Object> maskedActualRule = createMaskedRules(snapshot, List.of(actualRuleValue)).getFirst();
        if (!mismatches.isEmpty()) {
            validationReport.getMismatches().addAll(mismatches);
            return new ValidationSection(WorkflowLifecycle.STATUS_FAILED, maskedActualRule, "Encrypt rule configuration does not match.");
        }
        return new ValidationSection(WorkflowLifecycle.STATUS_PASSED, maskedActualRule, createPassedRuleMessage(snapshot));
    }
    
    private Optional<List<Map<String, Object>>> getExpectedRules(final WorkflowContextSnapshot snapshot) {
        return Optional.ofNullable(snapshot.getFeatureData()).map(RuleWorkflowFeatureData::getExpectedRules);
    }
    
    /**
     * 处理 {@code validateExpectedRules} 时使用 {@link ValidationSection}.
     *
     * @param snapshot 快照
     * @param expectedRules expected rules
     * @param actualRules 实际规则集合
     * @param validationReport validation report
     * @param queryFacade query facade
     * @return {@code ValidationSection} 类型的结果
     */
    private ValidationSection validateExpectedRules(final WorkflowContextSnapshot snapshot, final List<Map<String, Object>> expectedRules, final List<Map<String, Object>> actualRules,
                                                    final ValidationReport validationReport, final MCPFeatureQueryFacade queryFacade) {
        List<Map<String, Object>> mismatches = createExpectedRuleMismatches(snapshot, expectedRules, actualRules, queryFacade);
        if (!mismatches.isEmpty()) {
            validationReport.getMismatches().addAll(mismatches);
            return new ValidationSection(WorkflowLifecycle.STATUS_FAILED, createMaskedRules(snapshot, actualRules), "Encrypt table rule state does not match the planned state.");
        }
        return new ValidationSection(WorkflowLifecycle.STATUS_PASSED, createMaskedRules(snapshot, actualRules), createPassedRuleStateMessage(snapshot));
    }
    
    private String createPassedRuleMessage(final WorkflowContextSnapshot snapshot) {
        return WorkflowSecretReferenceUtils.hasSecretReferences(snapshot.getRequest())
                ? "Encrypt rule matches the planned non-sensitive columns and algorithms; sensitive properties are present and masked."
                : "Encrypt rule matches the planned columns and algorithms.";
    }
    
    private String createPassedRuleStateMessage(final WorkflowContextSnapshot snapshot) {
        return WorkflowSecretReferenceUtils.hasSecretReferences(snapshot.getRequest())
                ? "Encrypt table rule state matches the planned non-sensitive state; sensitive properties are present and masked."
                : "Encrypt table rule state matches the planned state.";
    }
    
    /**
     * 上层入口见 {@link #validateExpectedRules}.
     *
     * @param snapshot 快照
     * @param expectedRules expected rules
     * @param actualRules 实际规则集合
     * @param queryFacade query facade
     * @return 结果
     */
    private List<Map<String, Object>> createExpectedRuleMismatches(final WorkflowContextSnapshot snapshot, final List<Map<String, Object>> expectedRules,
                                                                   final List<Map<String, Object>> actualRules, final MCPFeatureQueryFacade queryFacade) {
        List<Map<String, Object>> result = new LinkedList<>();
        String databaseName = snapshot.getRequest().getDatabase();
        for (Map<String, Object> each : expectedRules) {
            String expectedColumn = WorkflowRuleValueUtils.getRuleValue(each, "logic_column");
            Optional<Map<String, Object>> actualRule = findRuleByColumn(actualRules, queryFacade, databaseName, expectedColumn);
            if (actualRule.isEmpty()) {
                result.add(validationSupport.createMismatch(WorkflowIssueCode.RULE_STATE_MISMATCH, "rule", formatFieldValue("logic_column", expectedColumn), "",
                        "Expected encrypt rule column is missing.", "Re-apply the intended encrypt rule."));
                continue;
            }
            addExpectedRuleValueMismatches(result, snapshot, each, actualRule.get(), queryFacade);
        }
        for (Map<String, Object> each : actualRules) {
            String actualColumn = WorkflowRuleValueUtils.getRuleValue(each, "logic_column");
            if (findRuleByColumn(expectedRules, queryFacade, databaseName, actualColumn).isEmpty()) {
                result.add(validationSupport.createMismatch(WorkflowIssueCode.RULE_STATE_MISMATCH, "rule", "no extra encrypt rule column",
                        formatFieldValue("logic_column", actualColumn), "Unexpected encrypt rule column exists.", "Inspect concurrent rule changes before retrying validation."));
            }
        }
        return result;
    }
    
    private Optional<Map<String, Object>> findRuleByColumn(final List<Map<String, Object>> rules, final MCPFeatureQueryFacade queryFacade,
                                                           final String databaseName, final String column) {
        return rules.stream()
                .filter(each -> queryFacade.isSameIdentifier(databaseName, IdentifierScope.COLUMN, column, WorkflowRuleValueUtils.getRuleValue(each, "logic_column"))).findFirst();
    }
    
    /**
     * 上层入口见 {@link #createExpectedRuleMismatches}.
     *
     * @param mismatches mismatches
     * @param snapshot 快照
     * @param expectedRule expected rule
     * @param actualRule 实际规则
     * @param queryFacade query facade
     */
    private void addExpectedRuleValueMismatches(final List<Map<String, Object>> mismatches, final WorkflowContextSnapshot snapshot, final Map<String, Object> expectedRule,
                                                final Map<String, Object> actualRule, final MCPFeatureQueryFacade queryFacade) {
        String databaseName = snapshot.getRequest().getDatabase();
        addIdentifierMismatch(mismatches, queryFacade, databaseName, "cipher_column", WorkflowRuleValueUtils.getRuleValue(expectedRule, "cipher_column"),
                WorkflowRuleValueUtils.getRuleValue(actualRule, "cipher_column"), "Cipher column mapping does not match.");
        addIdentifierMismatch(mismatches, queryFacade, databaseName, "assisted_query_column", WorkflowRuleValueUtils.getRuleValue(expectedRule, "assisted_query_column"),
                WorkflowRuleValueUtils.getRuleValue(actualRule, "assisted_query_column"), "Assisted-query column mapping does not match.");
        addIdentifierMismatch(mismatches, queryFacade, databaseName, "like_query_column", WorkflowRuleValueUtils.getRuleValue(expectedRule, "like_query_column"),
                WorkflowRuleValueUtils.getRuleValue(actualRule, "like_query_column"), "LIKE-query column mapping does not match.");
        addAlgorithmTypeMismatch(mismatches, "encryptor_type", WorkflowRuleValueUtils.getRuleValue(expectedRule, "encryptor_type"),
                WorkflowRuleValueUtils.getRuleValue(actualRule, "encryptor_type"), "Encrypt algorithm type does not match.");
        addAlgorithmTypeMismatch(mismatches, "assisted_query_type", WorkflowRuleValueUtils.getRuleValue(expectedRule, "assisted_query_type"),
                WorkflowRuleValueUtils.getRuleValue(actualRule, "assisted_query_type"), "Assisted-query algorithm type does not match.");
        addAlgorithmTypeMismatch(mismatches, "like_query_type", WorkflowRuleValueUtils.getRuleValue(expectedRule, "like_query_type"),
                WorkflowRuleValueUtils.getRuleValue(actualRule, "like_query_type"), "LIKE-query algorithm type does not match.");
        addPropertyMismatch(mismatches, snapshot, "encryptor_props", expectedRule.get("encryptor_props"), actualRule.get("encryptor_props"), "Encrypt algorithm properties do not match.");
        addPropertyMismatch(mismatches, snapshot, "assisted_query_props", expectedRule.get("assisted_query_props"), actualRule.get("assisted_query_props"),
                "Assisted-query algorithm properties do not match.");
        addPropertyMismatch(mismatches, snapshot, "like_query_props", expectedRule.get("like_query_props"), actualRule.get("like_query_props"),
                "LIKE-query algorithm properties do not match.");
    }
    
    /**
     * 由 {@link #validateRules} 和 {@link #addExpectedRuleValueMismatches} 复用该处理步骤.
     *
     * @param mismatches mismatches
     * @param queryFacade query facade
     * @param databaseName 逻辑数据库名称
     * @param fieldName 字段名称
     * @param expected expected
     * @param actual 实际
     * @param impact impact
     */
    private void addIdentifierMismatch(final List<Map<String, Object>> mismatches, final MCPFeatureQueryFacade queryFacade, final String databaseName,
                                       final String fieldName, final String expected, final String actual, final String impact) {
        if (queryFacade.isSameIdentifier(databaseName, IdentifierScope.COLUMN, expected, actual)) {
            return;
        }
        mismatches.add(validationSupport.createMismatch(WorkflowIssueCode.RULE_STATE_MISMATCH, "rule", formatFieldValue(fieldName, expected), formatFieldValue(fieldName, actual), impact,
                "Re-apply the intended encrypt rule."));
    }
    
    /**
     * 上层入口见 {@link #addExpectedRuleValueMismatches}.
     *
     * @param mismatches mismatches
     * @param snapshot 快照
     * @param fieldName 字段名称
     * @param expected expected
     * @param actual 实际
     * @param impact impact
     */
    private void addPropertyMismatch(final List<Map<String, Object>> mismatches, final WorkflowContextSnapshot snapshot, final String fieldName,
                                     final Object expected, final Object actual, final String impact) {
        Map<String, String> expectedProperties = WorkflowAlgorithmUtils.createPropertyMap(expected);
        Map<String, String> actualProperties = WorkflowAlgorithmUtils.createPropertyMap(actual);
        String algorithmRole = getAlgorithmRole(fieldName);
        if (WorkflowSecretReferenceUtils.matchesManualPlaceholderProperties(expectedProperties, actualProperties, snapshot.getRequest(), algorithmRole)) {
            return;
        }
        mismatches.add(validationSupport.createMismatch(WorkflowIssueCode.RULE_STATE_MISMATCH, "rule",
                formatFieldValue(fieldName, WorkflowArtifactMaskUtils.maskPropertyMap(expectedProperties, snapshot.getPropertyRequirements(), snapshot.getRequest(),
                        algorithmRole)),
                formatFieldValue(fieldName, WorkflowArtifactMaskUtils.maskPropertyMap(actualProperties, snapshot.getPropertyRequirements(), snapshot.getRequest(),
                        algorithmRole)),
                impact,
                "Re-apply the intended encrypt rule."));
    }
    
    /**
     * 由 {@link #validateRules} 和 {@link #validateExpectedRules} 复用该处理步骤.
     *
     * @param snapshot 快照
     * @param rules 本次处理的规则集合
     * @return 结果
     */
    private List<Map<String, Object>> createMaskedRules(final WorkflowContextSnapshot snapshot, final List<Map<String, Object>> rules) {
        List<Map<String, Object>> result = new LinkedList<>();
        for (Map<String, Object> each : rules) {
            Map<String, Object> rule = new LinkedHashMap<>(each);
            rule.put("encryptor_props", WorkflowArtifactMaskUtils.maskPropertyMap(WorkflowAlgorithmUtils.createPropertyMap(each.get("encryptor_props")), snapshot.getPropertyRequirements(),
                    snapshot.getRequest(), EncryptFeatureDefinition.ALGORITHM_ROLE_PRIMARY));
            rule.put("assisted_query_props",
                    WorkflowArtifactMaskUtils.maskPropertyMap(WorkflowAlgorithmUtils.createPropertyMap(each.get("assisted_query_props")), snapshot.getPropertyRequirements(),
                            snapshot.getRequest(), EncryptFeatureDefinition.ALGORITHM_ROLE_ASSISTED_QUERY));
            rule.put("like_query_props", WorkflowArtifactMaskUtils.maskPropertyMap(WorkflowAlgorithmUtils.createPropertyMap(each.get("like_query_props")), snapshot.getPropertyRequirements(),
                    snapshot.getRequest(), EncryptFeatureDefinition.ALGORITHM_ROLE_LIKE_QUERY));
            result.add(rule);
        }
        return result;
    }
    
    /**
     * 查找加密规则.
     *
     * @param snapshot 快照
     * @param encryptRules 加密规则集合
     * @param queryFacade query facade
     * @return 本次调用返回的 {@code Optional<Map<String,Object>>}
     */
    private Optional<Map<String, Object>> findEncryptRule(final WorkflowContextSnapshot snapshot, final List<Map<String, Object>> encryptRules,
                                                          final MCPFeatureQueryFacade queryFacade) {
        return encryptRules.stream()
                .filter(each -> queryFacade.isSameIdentifier(snapshot.getRequest().getDatabase(), IdentifierScope.COLUMN, snapshot.getRequest().getColumn(),
                        WorkflowRuleValueUtils.getRuleValue(each, "logic_column")))
                .findFirst();
    }
    
    /**
     * 满足 {@code matchesValue(expected, actual)}时提前结束本次处理.
     *
     * @param mismatches mismatches
     * @param fieldName 字段名称
     * @param expected expected
     * @param actual 实际
     * @param impact impact
     */
    private void addAlgorithmTypeMismatch(final List<Map<String, Object>> mismatches, final String fieldName, final String expected, final String actual, final String impact) {
        if (matchesValue(expected, actual)) {
            return;
        }
        mismatches.add(validationSupport.createMismatch(WorkflowIssueCode.RULE_STATE_MISMATCH, "rule", formatFieldValue(fieldName, expected), formatFieldValue(fieldName, actual), impact,
                "Re-apply the intended encrypt rule."));
    }
    
    /**
     * 取 {@code expected.equalsIgnoreCase} 的返回值作为本次调用结果.
     *
     * @param expected expected
     * @param actual 实际
     * @return 条件满足时返回 true
     */
    private boolean matchesValue(final String expected, final String actual) {
        return expected.equalsIgnoreCase(actual);
    }
    
    /**
     * 满足 {@code "assisted_query_props".equals(fieldName)}时返回 {@code EncryptFeatureDefinition.ALGORITHM_ROLE_ASSISTED_QUERY}.
     *
     * @param fieldName 字段名称
     * @return {@code String} 类型的结果
     */
    private String getAlgorithmRole(final String fieldName) {
        if ("assisted_query_props".equals(fieldName)) {
            return EncryptFeatureDefinition.ALGORITHM_ROLE_ASSISTED_QUERY;
        }
        if ("like_query_props".equals(fieldName)) {
            return EncryptFeatureDefinition.ALGORITHM_ROLE_LIKE_QUERY;
        }
        return EncryptFeatureDefinition.ALGORITHM_ROLE_PRIMARY;
    }
    
    /**
     * 取 {@code String.format} 的返回值作为本次调用结果.
     *
     * @param fieldName 字段名称
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private String formatFieldValue(final String fieldName, final Object value) {
        return String.format("%s=%s", fieldName, value);
    }
    
}
