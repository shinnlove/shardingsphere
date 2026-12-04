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

import lombok.Getter;

import java.util.List;
import java.util.Map;

/**
 * 在 MCP 服务 路径上报告 {@code WorkflowSynchronization} 错误。可从 {@link WorkflowSynchronizationSupport#createSynchronizationException} 的构造位置查看触发条件。
 * Workflow synchronization exception.
 */
@Getter
public final class WorkflowSynchronizationException extends RuntimeException {
    
    private final String issueCode;
    
    private final List<Map<String, Object>> mismatches;
    
    /**
     * 把错误信息传给 {@code RuntimeException}，使捕获方可读取这次失败的信息.
     *
     * @param issueCode issue code
     * @param message 消息
     * @param mismatches mismatches
     */
    public WorkflowSynchronizationException(final String issueCode, final String message, final List<Map<String, Object>> mismatches) {
        super(message);
        this.issueCode = issueCode;
        this.mismatches = mismatches;
    }
}
