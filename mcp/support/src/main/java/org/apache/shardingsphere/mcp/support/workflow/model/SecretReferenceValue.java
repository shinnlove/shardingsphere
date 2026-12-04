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

package org.apache.shardingsphere.mcp.support.workflow.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * MCP 服务中的{@code SecretReferenceValue}，保存{@code malformed}。
 * Secret reference value.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public final class SecretReferenceValue {
    
    private static final String PLACEHOLDER_PREFIX = "secret_reference:";
    
    private static final Pattern MANUAL_PLACEHOLDER_SEPARATOR_PATTERN = Pattern.compile("[^A-Z0-9]+");
    
    private final boolean malformed;
    
    /**
     * 创建 {@link SecretReferenceValue} 作为此分支的返回值。
     * Create secret reference value.
     *
     * @return secret reference value
     */
    public static SecretReferenceValue create() {
        return new SecretReferenceValue(false);
    }
    
    /**
     * 创建 {@link SecretReferenceValue} 作为返回值。
     * Create malformed secret reference value.
     *
     * @return malformed secret reference value
     */
    public static SecretReferenceValue malformed() {
        return new SecretReferenceValue(true);
    }
    
    /**
     * Create SQL placeholder.
     *
     * @param algorithmRole algorithm role
     * @param propertyKey property key
     * @return SQL placeholder
     */
    public static String createPlaceholder(final String algorithmRole, final String propertyKey) {
        return PLACEHOLDER_PREFIX + normalize(algorithmRole) + "." + normalize(propertyKey);
    }
    
    /**
     * 取 {@code value.startsWith} 的返回值作为本次调用结果。
     * Judge whether the value is a secret reference placeholder.
     *
     * @param value 值 (value to be judged)
     * @return whether the value is a secret reference placeholder
     */
    public static boolean isPlaceholder(final String value) {
        return value.startsWith(PLACEHOLDER_PREFIX);
    }
    
    /**
     * Create manual placeholder.
     *
     * @param algorithmRole algorithm role
     * @param propertyKey property key
     * @return manual placeholder
     */
    public static String createManualPlaceholder(final String algorithmRole, final String propertyKey) {
        return String.format("<SECRET_VALUE_%s_%s>", normalizeForManualPlaceholder(algorithmRole), normalizeForManualPlaceholder(propertyKey));
    }
    
    /**
     * Convert to safe summary.
     *
     * @param algorithmRole algorithm role
     * @param propertyKey property key
     * @return safe summary
     */
    public Map<String, Object> toSafeSummary(final String algorithmRole, final String propertyKey) {
        Map<String, Object> result = new LinkedHashMap<>(6, 1F);
        result.put("algorithm_role", algorithmRole);
        result.put("property_key", propertyKey);
        result.put("label", String.format("secret_placeholder:%s.%s", normalize(algorithmRole), normalize(propertyKey)));
        result.put("manual_placeholder", createManualPlaceholder(algorithmRole, propertyKey));
        result.put("replacement_required", true);
        result.put("malformed", malformed);
        return result;
    }
    
    /**
     * 由 {@link #createPlaceholder} 和 {@link #toSafeSummary} 复用该处理步骤.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private static String normalize(final String value) {
        return null == value ? "" : value.trim();
    }
    
    /**
     * 上层入口见 {@link #createManualPlaceholder}.
     *
     * @param value 值
     * @return {@code String} 类型的结果
     */
    private static String normalizeForManualPlaceholder(final String value) {
        String result = MANUAL_PLACEHOLDER_SEPARATOR_PATTERN.matcher(normalize(value).toUpperCase(Locale.ENGLISH)).replaceAll("_");
        return result.isEmpty() ? "VALUE" : result;
    }
}
