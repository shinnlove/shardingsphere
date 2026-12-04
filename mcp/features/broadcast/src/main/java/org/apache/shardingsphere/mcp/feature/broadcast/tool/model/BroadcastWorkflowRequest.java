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

package org.apache.shardingsphere.mcp.feature.broadcast.tool.model;

import lombok.Getter;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowRequest;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * MCP 服务中的{@code BroadcastWorkflowRequest}，保存{@code tables}。
 * Broadcast workflow request.
 */
@Getter
public final class BroadcastWorkflowRequest extends WorkflowRequest {
    
    private final List<String> tables = new LinkedList<>();
    
    /**
     * 设置表集合。
     * Set target broadcast tables from a comma-separated value.
     *
     * @param tables 请求中的表名称文本 (target broadcast tables)
     */
    public void setTables(final String tables) {
        setTables(Arrays.stream(null == tables ? new String[0] : tables.split(",")).map(String::trim).filter(each -> !each.isEmpty()).toList());
    }
    
    /**
     * 满足 {@code null == tables || tables.isEmpty()}时提前结束本次处理。
     * Set target broadcast tables.
     *
     * @param tables 表集合 (target broadcast tables)
     */
    public void setTables(final Collection<String> tables) {
        if (null == tables || tables.isEmpty()) {
            return;
        }
        this.tables.clear();
        for (String each : tables) {
            String normalizedValue = null == each ? "" : each.trim();
            if (!normalizedValue.isEmpty()) {
                this.tables.add(normalizedValue);
            }
        }
    }
    
    /**
     * 取得目标表集合。
     * Get target broadcast tables from the dedicated list or the common table field.
     *
     * @return target broadcast tables
     */
    public List<String> getTargetTables() {
        return tables.isEmpty() && !getTable().isEmpty() ? List.of(getTable()) : tables;
    }
    
    /**
     * 在处理过程中构造 {@link BroadcastWorkflowRequest}.
     *
     * @see WorkflowRequest#copy
     */
    @Override
    public BroadcastWorkflowRequest copy() {
        BroadcastWorkflowRequest result = copyTo(new BroadcastWorkflowRequest());
        result.tables.addAll(tables);
        return result;
    }
    
    /**
     * 满足 {@code null == previousRequest && null == currentRequest}时返回 {@code null}。
     * Merge the current request with the previous request.
     *
     * @param previousRequest previous workflow request
     * @param currentRequest 当前请求 (current broadcast workflow request)
     * @return merged broadcast workflow request
     */
    public static BroadcastWorkflowRequest merge(final WorkflowRequest previousRequest, final BroadcastWorkflowRequest currentRequest) {
        if (null == previousRequest && null == currentRequest) {
            return null;
        }
        BroadcastWorkflowRequest result = copyPreviousRequest(previousRequest);
        if (null != currentRequest) {
            currentRequest.overlayTo(result);
            if (!currentRequest.tables.isEmpty()) {
                result.tables.clear();
                result.tables.addAll(currentRequest.tables);
                result.setTable(currentRequest.tables.getFirst());
            } else if (!currentRequest.getTable().isEmpty()) {
                result.tables.clear();
            }
        }
        return result;
    }
    
    private static BroadcastWorkflowRequest copyPreviousRequest(final WorkflowRequest previousRequest) {
        if (null == previousRequest) {
            return new BroadcastWorkflowRequest();
        }
        if (previousRequest instanceof BroadcastWorkflowRequest request) {
            return request.copy();
        }
        BroadcastWorkflowRequest result = new BroadcastWorkflowRequest();
        copyFieldsTo(previousRequest, result);
        return result;
    }
}
