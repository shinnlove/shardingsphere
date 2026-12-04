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

package org.apache.shardingsphere.mcp.support.workflow.service;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowFieldNames;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowRequest;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * 从 {@link #bindCommonPlanningFields} 可进入MCP 服务的处理逻辑。
 * Workflow request binder.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WorkflowRequestBinder {
    
    /**
     * 处理 {@code bindPlanningRequest} 时使用 {@link WorkflowPlanningArguments}。
     * Bind workflow planning request from MCP arguments.
     *
     * @param requestSupplier request supplier
     * @param arguments 参数列表 (raw MCP arguments)
     * @param featureArgumentBinder feature-specific argument binder
     * @param <T> request type
     * @return bound workflow request
     */
    public static <T extends WorkflowRequest> T bindPlanningRequest(final Supplier<T> requestSupplier, final Map<String, Object> arguments,
                                                                    final BiConsumer<T, WorkflowPlanningArguments> featureArgumentBinder) {
        WorkflowPlanningArguments workflowPlanningArguments = new WorkflowPlanningArguments(arguments);
        T result = requestSupplier.get();
        bindCommonPlanningFields(result, workflowPlanningArguments);
        featureArgumentBinder.accept(result, workflowPlanningArguments);
        return result;
    }
    
    /**
     * 取 {@code bindPlanningRequest} 的返回值作为本次调用结果。
     * Bind workflow planning request from MCP arguments.
     *
     * @param arguments 参数列表 (raw MCP arguments)
     * @param featureArgumentBinder feature-specific argument binder
     * @return bound workflow request
     */
    public static WorkflowRequest bindPlanningRequest(final Map<String, Object> arguments,
                                                      final BiConsumer<WorkflowRequest, WorkflowPlanningArguments> featureArgumentBinder) {
        return bindPlanningRequest(WorkflowRequest::new, arguments, featureArgumentBinder);
    }
    
    private static void bindCommonPlanningFields(final WorkflowRequest request, final WorkflowPlanningArguments workflowPlanningArguments) {
        request.setPlanId(workflowPlanningArguments.getStringArgument(WorkflowFieldNames.PLAN_ID));
        request.setDatabase(workflowPlanningArguments.getStringArgument(WorkflowFieldNames.DATABASE));
        request.setSchema(workflowPlanningArguments.getStringArgument(WorkflowFieldNames.SCHEMA));
        request.setTable(workflowPlanningArguments.getStringArgument(WorkflowFieldNames.TABLE));
        request.setColumn(workflowPlanningArguments.getStringArgument(WorkflowFieldNames.COLUMN));
        request.setOperationType(workflowPlanningArguments.getStringArgument(WorkflowFieldNames.OPERATION_TYPE));
        request.setNaturalLanguageIntent(workflowPlanningArguments.getStringArgument(WorkflowFieldNames.NATURAL_LANGUAGE_INTENT));
        request.setDeliveryMode(workflowPlanningArguments.getStringArgument(WorkflowFieldNames.DELIVERY_MODE));
        request.setExecutionMode(workflowPlanningArguments.getStringArgument(WorkflowFieldNames.EXECUTION_MODE));
    }
    
}
