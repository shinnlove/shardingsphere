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

package org.apache.shardingsphere.mcp.core.tool.handler;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.mcp.api.exception.MCPInvalidRequestException;
import org.apache.shardingsphere.mcp.core.protocol.exception.MCPExecutionModeRequiredException;
import org.apache.shardingsphere.mcp.core.protocol.exception.MCPInvalidApprovedStepsException;
import org.apache.shardingsphere.mcp.core.protocol.exception.MCPInvalidExecutionModeException;
import org.apache.shardingsphere.mcp.core.protocol.exception.MCPInvalidToolArgumentException;
import org.apache.shardingsphere.mcp.core.protocol.exception.MCPMissingToolArgumentException;
import org.apache.shardingsphere.mcp.core.protocol.exception.MCPToolArgumentContractViolationException;
import org.apache.shardingsphere.mcp.support.protocol.MCPPayloadFieldNames;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowFieldNames;

import java.math.BigInteger;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

/**
 * MCP 服务中的{@code MCPToolArgumentContract}，保存{@code toolName}、{@code inputSchema}.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MCPToolArgumentContract {
    
    private static final String TYPE = "type";
    
    private static final String PROPERTIES = "properties";
    
    private static final String REQUIRED = "required";
    
    private static final String ADDITIONAL_PROPERTIES = "additionalProperties";
    
    private static final String ITEMS = "items";
    
    private static final String ENUM = "enum";
    
    private static final String MINIMUM = "minimum";
    
    private static final String MAXIMUM = "maximum";
    
    private static final String DEFAULT_VALUE = "default";
    
    private static final String STRING = "string";
    
    private static final String INTEGER = "integer";
    
    private static final String NUMBER = "number";
    
    private static final String BOOLEAN = "boolean";
    
    private static final String ARRAY = "array";
    
    private static final String OBJECT = "object";
    
    private final String toolName;
    
    private final Map<String, Object> inputSchema;
    
    void validate(final Map<String, Object> arguments) {
        validateObject(arguments, inputSchema, "", arguments);
    }
    
    /**
     * 校验对象.
     *
     * @param arguments 参数列表
     * @param schema Schema
     * @param path 路径
     * @param rootArguments root arguments
     */
    private void validateObject(final Map<?, ?> arguments, final Map<?, ?> schema, final String path, final Map<String, Object> rootArguments) {
        validateRequiredArguments(arguments, schema, path, rootArguments);
        for (Entry<?, ?> entry : arguments.entrySet()) {
            String argumentName = Objects.toString(entry.getKey(), "");
            validatePropertyArgument(entry.getValue(), schema, appendPath(path, argumentName), rootArguments, argumentName);
        }
    }
    
    /**
     * 校验必需参数列表.
     *
     * @param arguments 参数列表
     * @param schema Schema
     * @param path 路径
     * @param rootArguments root arguments
     */
    private void validateRequiredArguments(final Map<?, ?> arguments, final Map<?, ?> schema, final String path, final Map<String, Object> rootArguments) {
        for (String each : getRequiredArgumentNames(schema)) {
            ShardingSpherePreconditions.checkState(arguments.containsKey(each), () -> createMissingArgumentException(rootArguments, appendPath(path, each)));
            if (isStringArgument(schema, each)) {
                checkRequiredTextArgument(arguments, rootArguments, appendPath(path, each), each);
            }
        }
    }
    
    /**
     * 取得必需参数名称集合.
     *
     * @param schema Schema
     * @return 必需参数名称集合
     */
    private Collection<String> getRequiredArgumentNames(final Map<?, ?> schema) {
        Object required = schema.get(REQUIRED);
        return required instanceof Collection<?> ? ((Collection<?>) required).stream().filter(String.class::isInstance).map(String.class::cast).toList() : List.of();
    }
    
    private boolean isStringArgument(final Map<?, ?> schema, final String argumentName) {
        return STRING.equals(findProperty(schema, argumentName).get(TYPE));
    }
    
    /**
     * 检查必需文本参数.
     *
     * @param arguments 参数列表
     * @param rootArguments root arguments
     * @param path 路径
     * @param argumentName 参数名称
     */
    private void checkRequiredTextArgument(final Map<?, ?> arguments, final Map<String, Object> rootArguments, final String path, final String argumentName) {
        String actualValue = Objects.toString(arguments.get(argumentName), "").trim();
        ShardingSpherePreconditions.checkState(!actualValue.isEmpty(), () -> createMissingArgumentException(rootArguments, path));
    }
    
    /**
     * 校验属性参数.
     *
     * @param value 值
     * @param schema Schema
     * @param argumentPath 参数路径
     * @param rootArguments root arguments
     * @param argumentName 参数名称
     */
    private void validatePropertyArgument(final Object value, final Map<?, ?> schema, final String argumentPath, final Map<String, Object> rootArguments, final String argumentName) {
        Map<?, ?> property = findProperty(schema, argumentName);
        if (!property.isEmpty()) {
            validateArgument(value, property, argumentPath, rootArguments);
            return;
        }
        Object additionalProperties = schema.get(ADDITIONAL_PROPERTIES);
        if (Boolean.FALSE.equals(additionalProperties)) {
            throw createContractViolationException(rootArguments, argumentPath, "unknown_argument", "", List.of());
        }
        if (additionalProperties instanceof Map<?, ?>) {
            validateArgument(value, (Map<?, ?>) additionalProperties, argumentPath, rootArguments);
        }
    }
    
    /**
     * 校验参数.
     *
     * @param value 值
     * @param schema Schema
     * @param path 路径
     * @param rootArguments root arguments
     */
    private void validateArgument(final Object value, final Map<?, ?> schema, final String path, final Map<String, Object> rootArguments) {
        String expectedType = Objects.toString(schema.get(TYPE), "");
        if (!expectedType.isEmpty()) {
            ShardingSpherePreconditions.checkState(isValidType(value, expectedType),
                    () -> createContractViolationException(rootArguments, path, "invalid_argument_type", expectedType, List.of()));
        }
        if (INTEGER.equals(expectedType)) {
            validateIntegerRange(value, schema, path);
        }
        validateEnumValue(value, schema, path, rootArguments);
        if (ARRAY.equals(expectedType)) {
            validateArrayArgument((Collection<?>) value, schema, path, rootArguments);
        }
        if (OBJECT.equals(expectedType)) {
            validateObject((Map<?, ?>) value, schema, path, rootArguments);
        }
    }
    
    /**
     * 最终按 {@code !OBJECT.equals(expectedType) || value instanceof Map<?, ?>} 判断.
     *
     * @param value 值
     * @param expectedType expected type
     * @return 条件满足时返回 true
     */
    private boolean isValidType(final Object value, final String expectedType) {
        if (STRING.equals(expectedType)) {
            return value instanceof String;
        }
        if (INTEGER.equals(expectedType)) {
            return value instanceof Byte || value instanceof Short || value instanceof Integer || value instanceof Long || value instanceof BigInteger;
        }
        if (NUMBER.equals(expectedType)) {
            return value instanceof Number;
        }
        if (BOOLEAN.equals(expectedType)) {
            return value instanceof Boolean;
        }
        if (ARRAY.equals(expectedType)) {
            return value instanceof Collection<?>;
        }
        return !OBJECT.equals(expectedType) || value instanceof Map<?, ?>;
    }
    
    /**
     * 校验整数范围.
     *
     * @param value 值
     * @param schema Schema
     * @param path 路径
     */
    private void validateIntegerRange(final Object value, final Map<?, ?> schema, final String path) {
        if (!(schema.get(MINIMUM) instanceof Number) || !(schema.get(MAXIMUM) instanceof Number)) {
            return;
        }
        BigInteger actualValue = toBigInteger(value);
        BigInteger minimumValue = toBigInteger(schema.get(MINIMUM));
        BigInteger maximumValue = toBigInteger(schema.get(MAXIMUM));
        ShardingSpherePreconditions.checkState(isIntegerWithinRange(actualValue, minimumValue, maximumValue), () -> createInvalidIntegerArgumentException(value, schema, path));
    }
    
    /**
     * 为不符合整数参数约束的工具输入构造异常，并附上范围及建议值.
     *
     * @param value 值
     * @param schema Schema
     * @param path 路径
     * @return {@code RuntimeException} 类型的结果
     */
    private RuntimeException createInvalidIntegerArgumentException(final Object value, final Map<?, ?> schema, final String path) {
        int minimum = getIntegerSchemaValue(schema, MINIMUM);
        int maximum = getIntegerSchemaValue(schema, MAXIMUM);
        return new MCPInvalidToolArgumentException(toolName, toolName, path, minimum, maximum, getSuggestedIntegerValue(value, schema, minimum, maximum),
                new MCPInvalidRequestException(String.format("%s is out of range.", path)));
    }
    
    /**
     * 由 {@link #validateIntegerRange} 和 {@link #getSuggestedIntegerValue} 复用该处理步骤.
     *
     * @param value 值
     * @return {@code BigInteger} 类型的结果
     */
    private BigInteger toBigInteger(final Object value) {
        return value instanceof BigInteger bigInteger ? bigInteger : BigInteger.valueOf(((Number) value).longValue());
    }
    
    /**
     * 取得整数Schema值.
     *
     * @param schema Schema
     * @param key 键
     * @return 整数Schema值
     */
    private int getIntegerSchemaValue(final Map<?, ?> schema, final String key) {
        return ((Number) schema.get(key)).intValue();
    }
    
    /**
     * 上层入口见 {@link #createInvalidIntegerArgumentException}.
     *
     * @param value 值
     * @param schema Schema
     * @param minimumValue minimum value
     * @param maximumValue maximum value
     * @return {@code int} 类型的结果
     */
    private int getSuggestedIntegerValue(final Object value, final Map<?, ?> schema, final int minimumValue, final int maximumValue) {
        Object defaultValue = schema.get(DEFAULT_VALUE);
        if (isValidType(defaultValue, INTEGER) && isIntegerWithinRange(defaultValue, minimumValue, maximumValue)) {
            return ((Number) defaultValue).intValue();
        }
        return toBigInteger(value).compareTo(BigInteger.valueOf(minimumValue)) < 0 ? minimumValue : maximumValue;
    }
    
    /**
     * 判断是否满足 {@code isIntegerWithinRange} 的条件，具体匹配项见本方法的分支.
     *
     * @param value 值
     * @param minimumValue minimum value
     * @param maximumValue maximum value
     * @return 条件满足时返回 true
     */
    private boolean isIntegerWithinRange(final Object value, final int minimumValue, final int maximumValue) {
        return isIntegerWithinRange(toBigInteger(value), BigInteger.valueOf(minimumValue), BigInteger.valueOf(maximumValue));
    }
    
    /**
     * 最终按 {@code value.compareTo(minimumValue) >= 0 && value.compareTo(maximumValue) <= 0} 判断.
     *
     * @param value 值
     * @param minimumValue minimum value
     * @param maximumValue maximum value
     * @return 条件满足时返回 true
     */
    private boolean isIntegerWithinRange(final BigInteger value, final BigInteger minimumValue, final BigInteger maximumValue) {
        return value.compareTo(minimumValue) >= 0 && value.compareTo(maximumValue) <= 0;
    }
    
    /**
     * 上层入口见 {@link #validateArgument}.
     *
     * @param value 值
     * @param schema Schema
     * @param path 路径
     * @param rootArguments root arguments
     */
    private void validateEnumValue(final Object value, final Map<?, ?> schema, final String path, final Map<String, Object> rootArguments) {
        Object enumValues = schema.get(ENUM);
        if (enumValues instanceof Collection<?> && !((Collection<?>) enumValues).contains(value)) {
            throw createInvalidEnumException(rootArguments, path, getEnumValues(schema));
        }
    }
    
    /**
     * 满足 {@code !(schema.get(ITEMS) instanceof Map<?, ?>)}时提前结束本次处理.
     *
     * @param values 值集合
     * @param schema Schema
     * @param path 路径
     * @param rootArguments root arguments
     */
    private void validateArrayArgument(final Collection<?> values, final Map<?, ?> schema, final String path, final Map<String, Object> rootArguments) {
        if (!(schema.get(ITEMS) instanceof Map<?, ?>)) {
            return;
        }
        int index = 0;
        for (Object each : values) {
            validateArgument(each, (Map<?, ?>) schema.get(ITEMS), path + "[" + index + "]", rootArguments);
            index++;
        }
    }
    
    /**
     * 由 {@link #validateRequiredArguments} 和 {@link #checkRequiredTextArgument} 复用该处理步骤.
     *
     * @param arguments 参数列表
     * @param argumentName 参数名称
     * @return {@code RuntimeException} 类型的结果
     */
    private RuntimeException createMissingArgumentException(final Map<String, Object> arguments, final String argumentName) {
        if (!MCPPayloadFieldNames.EXECUTION_MODE.equals(argumentName)) {
            return new MCPMissingToolArgumentException(argumentName);
        }
        List<String> allowedValues = getEnumValues(findProperty(inputSchema, MCPPayloadFieldNames.EXECUTION_MODE));
        return new MCPExecutionModeRequiredException(toolName, allowedValues, createExecutionModeSuggestedArguments(arguments, allowedValues));
    }
    
    /**
     * 上层入口见 {@link #validateEnumValue}.
     *
     * @param arguments 参数列表
     * @param argumentName 参数名称
     * @param allowedValues allowed values
     * @return {@code RuntimeException} 类型的结果
     */
    private RuntimeException createInvalidEnumException(final Map<String, Object> arguments, final String argumentName, final List<String> allowedValues) {
        if (MCPPayloadFieldNames.EXECUTION_MODE.equals(argumentName)) {
            return new MCPInvalidExecutionModeException(toolName, allowedValues, createExecutionModeSuggestedArguments(arguments, allowedValues));
        }
        if (argumentName.startsWith(WorkflowFieldNames.APPROVED_STEPS + "[")) {
            return new MCPInvalidApprovedStepsException(allowedValues, createApprovedStepsSuggestedArguments(arguments));
        }
        return createContractViolationException(arguments, argumentName, "invalid_enum_value", "", allowedValues);
    }
    
    /**
     * 创建 {@link MCPToolArgumentContractViolationException} 作为返回值.
     *
     * @param arguments 参数列表
     * @param argumentName 参数名称
     * @param category category
     * @param expectedType expected type
     * @param allowedValues allowed values
     * @return {@code RuntimeException} 类型的结果
     */
    private RuntimeException createContractViolationException(final Map<String, Object> arguments, final String argumentName, final String category, final String expectedType,
                                                              final List<String> allowedValues) {
        return new MCPToolArgumentContractViolationException(toolName, argumentName, category, expectedType, allowedValues, createSuggestedArguments(arguments, argumentName));
    }
    
    /**
     * 由 {@link #validateEnumValue} 和 {@link #createMissingArgumentException} 复用该处理步骤.
     *
     * @param schema Schema
     * @return 结果集合，元素类型为 {@code String}
     */
    private List<String> getEnumValues(final Map<?, ?> schema) {
        Object enumValues = schema.get(ENUM);
        return enumValues instanceof Collection<?> ? ((Collection<?>) enumValues).stream().filter(String.class::isInstance).map(String.class::cast).toList() : List.of();
    }
    
    /**
     * 由 {@link #createMissingArgumentException} 和 {@link #createInvalidEnumException} 复用该处理步骤.
     *
     * @param arguments 参数列表
     * @param allowedValues allowed values
     * @return 结果
     */
    private Map<String, Object> createExecutionModeSuggestedArguments(final Map<String, Object> arguments, final List<String> allowedValues) {
        Map<String, Object> result = new LinkedHashMap<>(arguments);
        result.remove(MCPPayloadFieldNames.EXECUTION_MODE);
        String suggestedExecutionMode = findSafestExecutionMode(allowedValues);
        if (!suggestedExecutionMode.isEmpty()) {
            result.put(MCPPayloadFieldNames.EXECUTION_MODE, suggestedExecutionMode);
        }
        return result;
    }
    
    /**
     * 由 {@link #createExecutionModeSuggestedArguments} 和 {@link #createApprovedStepsSuggestedArguments} 复用该处理步骤.
     *
     * @param allowedValues allowed values
     * @return {@code String} 类型的结果
     */
    private String findSafestExecutionMode(final List<String> allowedValues) {
        if (allowedValues.contains("preview")) {
            return "preview";
        }
        if (allowedValues.contains("manual-only")) {
            return "manual-only";
        }
        return allowedValues.isEmpty() ? "" : allowedValues.get(0);
    }
    
    /**
     * 上层入口见 {@link #createInvalidEnumException}.
     *
     * @param arguments 参数列表
     * @return 结果
     */
    private Map<String, Object> createApprovedStepsSuggestedArguments(final Map<String, Object> arguments) {
        Map<String, Object> result = new LinkedHashMap<>(arguments);
        result.remove(WorkflowFieldNames.APPROVED_STEPS);
        String suggestedExecutionMode = findSafestExecutionMode(getEnumValues(findProperty(inputSchema, MCPPayloadFieldNames.EXECUTION_MODE)));
        if (!suggestedExecutionMode.isEmpty()) {
            result.put(MCPPayloadFieldNames.EXECUTION_MODE, suggestedExecutionMode);
        }
        return result;
    }
    
    /**
     * 上层入口见 {@link #createContractViolationException}.
     *
     * @param arguments 参数列表
     * @param argumentPath 参数路径
     * @return 结果
     */
    private Map<String, Object> createSuggestedArguments(final Map<String, Object> arguments, final String argumentPath) {
        String argumentName = getRootArgumentName(argumentPath);
        if (getRequiredArgumentNames(inputSchema).contains(argumentName)) {
            return Map.of();
        }
        Map<String, Object> result = new LinkedHashMap<>(arguments);
        result.remove(argumentName);
        return result;
    }
    
    /**
     * 上层入口见 {@link #createSuggestedArguments}.
     *
     * @param argumentPath 参数路径
     * @return {@code String} 类型的结果
     */
    private String getRootArgumentName(final String argumentPath) {
        int dotIndex = argumentPath.indexOf('.');
        int arrayIndex = argumentPath.indexOf('[');
        int endIndex = getRootArgumentNameEndIndex(dotIndex, arrayIndex);
        return -1 == endIndex ? argumentPath : argumentPath.substring(0, endIndex);
    }
    
    /**
     * 满足 {@code -1 == dotIndex}时返回 {@code arrayIndex}.
     *
     * @param dotIndex dot index
     * @param arrayIndex array index
     * @return {@code int} 类型的结果
     */
    private int getRootArgumentNameEndIndex(final int dotIndex, final int arrayIndex) {
        if (-1 == dotIndex) {
            return arrayIndex;
        }
        if (-1 == arrayIndex) {
            return dotIndex;
        }
        return Math.min(dotIndex, arrayIndex);
    }
    
    /**
     * 查找属性.
     *
     * @param schema Schema
     * @param argumentName 参数名称
     * @return 按键组织的结果映射
     */
    private Map<?, ?> findProperty(final Map<?, ?> schema, final String argumentName) {
        Object properties = schema.get(PROPERTIES);
        if (!(properties instanceof Map<?, ?>) || !(((Map<?, ?>) properties).get(argumentName) instanceof Map<?, ?>)) {
            return Map.of();
        }
        return (Map<?, ?>) ((Map<?, ?>) properties).get(argumentName);
    }
    
    /**
     * 由 {@link #validateObject} 和 {@link #validateRequiredArguments} 复用该处理步骤.
     *
     * @param path 路径
     * @param argumentName 参数名称
     * @return {@code String} 类型的结果
     */
    private String appendPath(final String path, final String argumentName) {
        return path.isEmpty() ? argumentName : path + "." + argumentName;
    }
}
