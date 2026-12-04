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

package org.apache.shardingsphere.mcp.feature.readwritesplitting.tool.service;

import org.apache.shardingsphere.mcp.feature.readwritesplitting.tool.model.ReadwriteSplittingRuleWorkflowRequest;
import org.apache.shardingsphere.mcp.support.workflow.model.RuleArtifact;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowLifecycle;
import org.apache.shardingsphere.mcp.support.workflow.service.WorkflowSQLUtils;

import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 从 {@link #planCreateRule} 可进入MCP 服务的处理逻辑。
 * Readwrite-splitting rule DistSQL planning service.
 */
public final class ReadwriteSplittingRuleDistSQLPlanningService {
    
    /**
     * 创建 {@link RuleArtifact} 作为返回值。
     * Plan create rule artifact.
     *
     * @param request 请求 (rule workflow request)
     * @return rule artifact
     */
    public RuleArtifact planCreateRule(final ReadwriteSplittingRuleWorkflowRequest request) {
        return new RuleArtifact(WorkflowLifecycle.OPERATION_CREATE, String.format("CREATE READWRITE_SPLITTING RULE %s", createRuleDefinition(request)));
    }
    
    /**
     * 创建 {@link RuleArtifact} 作为返回值。
     * Plan alter rule artifact.
     *
     * @param request 请求 (rule workflow request)
     * @return rule artifact
     */
    public RuleArtifact planAlterRule(final ReadwriteSplittingRuleWorkflowRequest request) {
        return new RuleArtifact(WorkflowLifecycle.OPERATION_ALTER, String.format("ALTER READWRITE_SPLITTING RULE %s", createRuleDefinition(request)));
    }
    
    /**
     * 创建 {@link RuleArtifact} 作为返回值。
     * Plan drop rule artifact.
     *
     * @param ruleName 规则名称 (rule name)
     * @return rule artifact
     */
    public RuleArtifact planDropRule(final String ruleName) {
        return new RuleArtifact(WorkflowLifecycle.OPERATION_DROP, String.format("DROP READWRITE_SPLITTING RULE %s", WorkflowSQLUtils.formatGeneratedRuleDistSQLIdentifier(ruleName)));
    }
    
    /**
     * 创建规则定义.
     *
     * @param request 请求
     * @return {@code String} 类型的结果
     */
    private String createRuleDefinition(final ReadwriteSplittingRuleWorkflowRequest request) {
        return String.format("%s (WRITE_STORAGE_UNIT=%s, READ_STORAGE_UNITS(%s), TRANSACTIONAL_READ_QUERY_STRATEGY='%s'%s)",
                WorkflowSQLUtils.formatGeneratedRuleDistSQLIdentifier(request.getRuleName()),
                WorkflowSQLUtils.formatGeneratedRuleDistSQLIdentifier(request.getWriteStorageUnit()),
                request.getReadStorageUnits().stream().map(WorkflowSQLUtils::formatGeneratedRuleDistSQLIdentifier).collect(Collectors.joining(", ")),
                WorkflowSQLUtils.escapeLiteral(request.getTransactionalReadQueryStrategy().toUpperCase(Locale.ENGLISH)),
                createLoadBalancerFragment(request));
    }
    
    /**
     * 上层入口见 {@link #createRuleDefinition}.
     *
     * @param request 请求
     * @return {@code String} 类型的结果
     */
    private String createLoadBalancerFragment(final ReadwriteSplittingRuleWorkflowRequest request) {
        String algorithmFragment = WorkflowSQLUtils.createAlgorithmFragment(request.getLoadBalancerType(), request.getLoadBalancerProperties());
        return algorithmFragment.isEmpty() ? "" : ", " + algorithmFragment;
    }
}
