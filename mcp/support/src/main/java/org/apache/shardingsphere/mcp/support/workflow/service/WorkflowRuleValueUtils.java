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

import java.util.Map;
import java.util.Objects;

/**
 * 从 {@link #getRuleValue} 可进入MCP 服务的处理逻辑。
 * Workflow rule value utility methods.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WorkflowRuleValueUtils {
    
    /**
     * 取得规则值。
     * Get rule value.
     *
     * @param rule 当前规则 (rule row)
     * @param key 键 (rule key)
     * @return rule value
     */
    public static String getRuleValue(final Map<String, Object> rule, final String key) {
        return Objects.toString(rule.get(key), "").trim();
    }
}
