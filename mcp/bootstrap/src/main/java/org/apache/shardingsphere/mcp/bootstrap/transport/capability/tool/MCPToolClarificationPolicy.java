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

package org.apache.shardingsphere.mcp.bootstrap.transport.capability.tool;

import org.apache.shardingsphere.mcp.api.capability.tool.MCPToolDescriptor;
import org.apache.shardingsphere.mcp.support.descriptor.MCPDescriptorCatalogIndex;
import org.apache.shardingsphere.mcp.support.protocol.MCPPayloadFieldNames;
import org.apache.shardingsphere.mcp.support.workflow.model.WorkflowFieldNames;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;

/**
 * 从 {@link #requiresPlanningClarification} 可进入MCP 服务的处理逻辑.
 */
final class MCPToolClarificationPolicy {
    
    private static final String PLANNING_WORKFLOW_ROLE = "plan";
    
    private static final String PROPERTIES_FIELD = "properties";
    
    private static final String ADDITIONAL_PROPERTIES_FIELD = "additionalProperties";
    
    private static final String TYPE_FIELD = "type";
    
    private static final String DOT = ".";
    
    private static final String FORM_PROPERTY_PREFIX = "field_";
    
    boolean requiresPlanningClarification(final MCPToolDescriptor descriptor, final Map<String, Object> payload) {
        Object clarificationQuestions = payload.get(MCPPayloadFieldNames.CLARIFICATION_QUESTIONS);
        return MCPDescriptorCatalogIndex.findToolRuntimeDescriptor(descriptor.getName())
                .map(optional -> PLANNING_WORKFLOW_ROLE.equals(optional.getWorkflowRole())).orElse(false)
                && clarificationQuestions instanceof List<?> questions && !questions.isEmpty();
    }
    
    /**
     * {@code planId}为空时返回 {@code Optional.empty()}.
     *
     * @param payload 以键值形式传入的消息内容
     * @param descriptor 描述符
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    Optional<ClarificationForm> createClarificationForm(final Map<String, Object> payload, final MCPToolDescriptor descriptor) {
        String planId = getPlanId(payload).trim();
        if (planId.isEmpty()) {
            return Optional.empty();
        }
        Object clarificationQuestions = payload.get(MCPPayloadFieldNames.CLARIFICATION_QUESTIONS);
        if (!(clarificationQuestions instanceof List<?> questions) || questions.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> properties = new LinkedHashMap<>(questions.size(), 1F);
        List<String> required = new LinkedList<>();
        Map<String, ArgumentBinding> fieldBindings = new LinkedHashMap<>(questions.size(), 1F);
        int questionIndex = 1;
        for (Object each : questions) {
            if (!(each instanceof Map<?, ?> question) || isSensitiveClarificationQuestion(question)) {
                return Optional.empty();
            }
            Optional<ArgumentBinding> binding = createArgumentBinding(question, descriptor, questionIndex);
            if (binding.isEmpty()) {
                return Optional.empty();
            }
            ArgumentBinding argumentBinding = binding.get();
            properties.put(argumentBinding.formPropertyName(), createRequestedPropertySchema(question, argumentBinding));
            required.add(argumentBinding.formPropertyName());
            fieldBindings.put(argumentBinding.formPropertyName(), argumentBinding);
            questionIndex++;
        }
        return Optional.of(new ClarificationForm(createObjectSchema(properties, required), fieldBindings, planId));
    }
    
    /**
     * 满足 {@code !(clarificationQuestions instanceof List<?> questions)}时返回 {@code false}.
     *
     * @param payload 以键值形式传入的消息内容
     * @return 条件满足时返回 true
     */
    boolean hasSensitiveClarificationQuestions(final Map<String, Object> payload) {
        Object clarificationQuestions = payload.get(MCPPayloadFieldNames.CLARIFICATION_QUESTIONS);
        if (!(clarificationQuestions instanceof List<?> questions)) {
            return false;
        }
        for (Object each : questions) {
            if (each instanceof Map<?, ?> question && isSensitiveClarificationQuestion(question)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * {@code field}为空时返回 {@code Optional.empty()}.
     *
     * @param question question
     * @param descriptor 描述符
     * @param questionIndex question index
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<ArgumentBinding> createArgumentBinding(final Map<?, ?> question, final MCPToolDescriptor descriptor, final int questionIndex) {
        String field = getField(question);
        if (field.isEmpty()) {
            return Optional.empty();
        }
        String formPropertyName = FORM_PROPERTY_PREFIX + questionIndex;
        return findArgumentBinding(field, descriptor, formPropertyName, getInputType(question), getAllowedValues(question));
    }
    
    /**
     * 由 {@link #createClarificationForm} 和 {@link #hasSensitiveClarificationQuestions} 复用该处理步骤.
     *
     * @param question question
     * @return 条件满足时返回 true
     */
    private boolean isSensitiveClarificationQuestion(final Map<?, ?> question) {
        Object secret = question.get(MCPPayloadFieldNames.SECRET);
        return !(secret instanceof Boolean) || Boolean.TRUE.equals(secret) || isSecretInputType(question);
    }
    
    private boolean isSecretInputType(final Map<?, ?> question) {
        return "secret".equals(normalizeInputType(question));
    }
    
    private String getPlanId(final Map<String, Object> payload) {
        return Objects.toString(payload.get(WorkflowFieldNames.PLAN_ID), "");
    }
    
    /**
     * 上层入口见 {@link #createClarificationForm}.
     *
     * @param question question
     * @param binding 绑定
     * @return 结果
     */
    private Map<String, Object> createRequestedPropertySchema(final Map<?, ?> question, final ArgumentBinding binding) {
        Map<String, Object> result = new LinkedHashMap<>(binding.allowedValues().isEmpty() ? 2 : 3, 1F);
        result.put(TYPE_FIELD, binding.inputType());
        result.put("description", Objects.toString(question.get(MCPPayloadFieldNames.DISPLAY_MESSAGE), ""));
        if (!binding.allowedValues().isEmpty()) {
            result.put("enum", binding.allowedValues());
        }
        return result;
    }
    
    /**
     * 创建对象Schema.
     *
     * @param properties 属性集合
     * @param required 必需
     * @return 结果
     */
    private Map<String, Object> createObjectSchema(final Map<String, Object> properties, final List<String> required) {
        Map<String, Object> result = new LinkedHashMap<>(4, 1F);
        result.put(TYPE_FIELD, "object");
        result.put(PROPERTIES_FIELD, properties);
        result.put("required", required);
        result.put("additionalProperties", false);
        return result;
    }
    
    boolean isValidElicitedContent(final ClarificationForm form, final Map<String, Object> elicitedContent) {
        for (String each : elicitedContent.keySet()) {
            if (!form.fieldBindings().containsKey(each)) {
                return false;
            }
        }
        for (ArgumentBinding each : form.fieldBindings().values()) {
            if (!elicitedContent.containsKey(each.formPropertyName()) || !isValidElicitedValue(elicitedContent.get(each.formPropertyName()), each)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 值为空时返回 {@code false}.
     *
     * @param value 值
     * @param binding 绑定
     * @return 条件满足时返回 true
     */
    private boolean isValidElicitedValue(final Object value, final ArgumentBinding binding) {
        if (null == value) {
            return false;
        }
        if (!binding.allowedValues().isEmpty() && !binding.allowedValues().contains(value)) {
            return false;
        }
        return "boolean".equals(binding.inputType()) ? value instanceof Boolean : value instanceof String stringValue && !stringValue.trim().isEmpty();
    }
    
    /**
     * 合并参数列表.
     *
     * @param args 调用参数
     * @param form form
     * @param elicitedContent elicited content
     * @return 结果
     */
    Map<String, Object> mergeArguments(final Map<String, Object> args, final ClarificationForm form, final Map<String, Object> elicitedContent) {
        Map<String, Object> result = new LinkedHashMap<>(args);
        if (!result.containsKey(WorkflowFieldNames.PLAN_ID)) {
            result.put(WorkflowFieldNames.PLAN_ID, form.planId());
        }
        for (ArgumentBinding each : form.fieldBindings().values()) {
            putElicitedArgument(result, each, elicitedContent.get(each.formPropertyName()));
        }
        return result;
    }
    
    private void putElicitedArgument(final Map<String, Object> args, final ArgumentBinding binding, final Object value) {
        if (binding.isTopLevel()) {
            args.put(binding.argumentName(), value);
        } else {
            putNestedArgument(args, binding.argumentName(), binding.fieldName(), value);
        }
    }
    
    private void putNestedArgument(final Map<String, Object> args, final String argumentName, final String fieldName, final Object value) {
        Map<String, Object> nestedArguments = createNestedArguments(args.get(argumentName));
        nestedArguments.put(fieldName, value);
        args.put(argumentName, nestedArguments);
    }
    
    /**
     * 上层入口见 {@link #putNestedArgument}.
     *
     * @param rawValue raw value
     * @return 结果
     */
    private Map<String, Object> createNestedArguments(final Object rawValue) {
        Map<String, Object> result = new LinkedHashMap<>(rawValue instanceof Map<?, ?> ? ((Map<?, ?>) rawValue).size() + 1 : 4, 1F);
        if (rawValue instanceof Map<?, ?> rawMap) {
            for (Entry<?, ?> entry : rawMap.entrySet()) {
                result.put(Objects.toString(entry.getKey(), ""), entry.getValue());
            }
        }
        return result;
    }
    
    /**
     * 查找参数绑定.
     *
     * @param field 字段
     * @param toolDescriptor 工具描述符
     * @param formPropertyName form property name
     * @param inputType input type
     * @param allowedValues allowed values
     * @return 本次调用返回的 {@code Optional<ArgumentBinding>}
     */
    private Optional<ArgumentBinding> findArgumentBinding(final String field, final MCPToolDescriptor toolDescriptor, final String formPropertyName, final String inputType,
                                                          final List<?> allowedValues) {
        int separatorIndex = field.indexOf(DOT);
        if (0 < separatorIndex && separatorIndex < field.length() - 1 && isBindableObjectProperty(toolDescriptor, field.substring(0, separatorIndex), field.substring(separatorIndex + 1))) {
            return Optional.of(new ArgumentBinding(formPropertyName, field.substring(0, separatorIndex), field.substring(separatorIndex + 1), inputType, allowedValues));
        }
        if (hasArgument(toolDescriptor, field) && !isObjectArgument(toolDescriptor, field)) {
            return Optional.of(new ArgumentBinding(formPropertyName, field, "", inputType, allowedValues));
        }
        return findObjectArgumentName(toolDescriptor, field).map(optional -> new ArgumentBinding(formPropertyName, optional, field, inputType, allowedValues));
    }
    
    /**
     * 为 {@link #findArgumentBinding} 计算所需结果，返回路径使用 {@code acceptsObjectProperty(property, fieldName)}.
     *
     * @param toolDescriptor 工具描述符
     * @param argumentName 参数名称
     * @param fieldName 字段名称
     * @return 条件满足时返回 true
     */
    private boolean isBindableObjectProperty(final MCPToolDescriptor toolDescriptor, final String argumentName, final String fieldName) {
        Object property = getInputProperties(toolDescriptor).get(argumentName);
        return acceptsObjectProperty(property, fieldName);
    }
    
    /**
     * 上层入口见 {@link #findArgumentBinding}.
     *
     * @param toolDescriptor 工具描述符
     * @param argumentName 参数名称
     * @return 条件满足时返回 true
     */
    private boolean isObjectArgument(final MCPToolDescriptor toolDescriptor, final String argumentName) {
        Object property = getInputProperties(toolDescriptor).get(argumentName);
        return property instanceof Map<?, ?> propertyMap && "object".equals(propertyMap.get(TYPE_FIELD));
    }
    
    /**
     * 检查是否具有参数.
     *
     * @param toolDescriptor 工具描述符
     * @param argumentName 参数名称
     * @return 条件满足时返回 true
     */
    private boolean hasArgument(final MCPToolDescriptor toolDescriptor, final String argumentName) {
        return getInputProperties(toolDescriptor).containsKey(argumentName);
    }
    
    /**
     * 查找对象参数名称.
     *
     * @param toolDescriptor 工具描述符
     * @param fieldName 字段名称
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<String> findObjectArgumentName(final MCPToolDescriptor toolDescriptor, final String fieldName) {
        String result = null;
        for (Entry<String, Object> entry : getInputProperties(toolDescriptor).entrySet()) {
            if (!acceptsDeclaredObjectProperty(entry.getValue(), fieldName)) {
                continue;
            }
            if (null != result) {
                return Optional.empty();
            }
            result = entry.getKey();
        }
        return Optional.ofNullable(result);
    }
    
    private boolean acceptsDeclaredObjectProperty(final Object value, final String fieldName) {
        if (!(value instanceof Map<?, ?> objectProperty) || !"object".equals(objectProperty.get(TYPE_FIELD))) {
            return false;
        }
        Object properties = objectProperty.get(PROPERTIES_FIELD);
        return properties instanceof Map<?, ?> propertyMap && propertyMap.containsKey(fieldName);
    }
    
    private boolean acceptsObjectProperty(final Object value, final String fieldName) {
        if (!(value instanceof Map<?, ?> objectProperty) || !"object".equals(objectProperty.get(TYPE_FIELD))) {
            return false;
        }
        Object properties = objectProperty.get(PROPERTIES_FIELD);
        boolean hasDeclaredProperty = properties instanceof Map<?, ?> propertyMap && propertyMap.containsKey(fieldName);
        return hasDeclaredProperty || Boolean.TRUE.equals(objectProperty.get(ADDITIONAL_PROPERTIES_FIELD));
    }
    
    /**
     * 由 {@link #isBindableObjectProperty} 和 {@link #isObjectArgument} 复用该处理步骤.
     *
     * @param toolDescriptor 工具描述符
     * @return 按键组织的结果映射
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> getInputProperties(final MCPToolDescriptor toolDescriptor) {
        Object properties = toolDescriptor.getInputSchema().get(PROPERTIES_FIELD);
        return properties instanceof Map<?, ?> ? (Map<String, Object>) properties : Map.of();
    }
    
    /**
     * 取得字段.
     *
     * @param question question
     * @return 字段
     */
    private String getField(final Map<?, ?> question) {
        return Objects.toString(question.get(MCPPayloadFieldNames.FIELD), "").trim();
    }
    
    private String getInputType(final Map<?, ?> question) {
        return "boolean".equals(normalizeInputType(question)) ? "boolean" : "string";
    }
    
    /**
     * 上层入口见 {@link #createArgumentBinding}.
     *
     * @param question question
     * @return 结果集合，元素类型为 {@code ?}
     */
    private List<?> getAllowedValues(final Map<?, ?> question) {
        Object allowedValues = question.get(MCPPayloadFieldNames.ALLOWED_VALUES);
        return allowedValues instanceof List<?> ? (List<?>) allowedValues : List.of();
    }
    
    /**
     * 由 {@link #isSecretInputType} 和 {@link #getInputType} 复用该处理步骤.
     *
     * @param question question
     * @return {@code String} 类型的结果
     */
    private String normalizeInputType(final Map<?, ?> question) {
        return Objects.toString(question.get(MCPPayloadFieldNames.INPUT_TYPE), "").trim().toLowerCase(Locale.ENGLISH);
    }
    
    record ClarificationForm(Map<String, Object> requestedSchema, Map<String, ArgumentBinding> fieldBindings, String planId) {
    }
    
    /**
     * 从 {@link #isTopLevel} 可进入MCP 服务的处理逻辑.
     * @param allowedValues 记录组件 allowedValues
     * @param argumentName 记录组件 argumentName
     * @param fieldName 记录组件 fieldName
     * @param formPropertyName 记录组件 formPropertyName
     * @param inputType 记录组件 inputType
     */
    private record ArgumentBinding(String formPropertyName, String argumentName, String fieldName, String inputType, List<?> allowedValues) {

        /**
         * 取 {@code fieldName.isEmpty} 的返回值作为本次调用结果.
         *
         * @return 条件满足时返回 true
         */
        private boolean isTopLevel() {
            return fieldName.isEmpty();
        }
    }
}
