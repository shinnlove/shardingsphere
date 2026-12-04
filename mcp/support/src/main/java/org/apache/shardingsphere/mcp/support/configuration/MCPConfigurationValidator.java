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

package org.apache.shardingsphere.mcp.support.configuration;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.bval.jsr.ApacheValidationProvider;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;

import javax.validation.ConstraintViolation;
import javax.validation.ElementKind;
import javax.validation.Path;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 从 {@link #validate} 可进入MCP 服务的处理逻辑。
 * MCP configuration validator.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MCPConfigurationValidator {
    
    private static final Validator VALIDATOR = Validation.byProvider(ApacheValidationProvider.class).configure().buildValidatorFactory().getValidator();
    
    /**
     * 校验失败的分支使用 {@code IllegalArgumentException} 说明失败原因。
     * Validate MCP configuration.
     *
     * @param config 配置对象 (configuration)
     * @param configName 配置名称 (configuration name)
     */
    public static void validate(final Object config, final String configName) {
        ShardingSpherePreconditions.checkNotNull(config, () -> new IllegalArgumentException(String.format("%s cannot be null.", configName)));
        Set<ConstraintViolation<Object>> violations = VALIDATOR.validate(config);
        ShardingSpherePreconditions.checkMustEmpty(violations, () -> new IllegalArgumentException(violations.stream()
                .map(each -> formatViolation(configName, each)).distinct().sorted().collect(Collectors.joining("; "))));
    }
    
    /**
     * 上层入口见 {@link #validate}.
     *
     * @param configName 配置名称
     * @param violation violation
     * @return {@code String} 类型的结果
     */
    private static String formatViolation(final String configName, final ConstraintViolation<Object> violation) {
        if (violation.getPropertyPath().toString().isEmpty()) {
            return violation.getMessage();
        }
        String message = violation.getMessage();
        return String.format("%s property `%s` %s%s", configName, formatPropertyPath(violation.getPropertyPath()), message, message.endsWith(".") ? "" : ".");
    }
    
    /**
     * 上层入口见 {@link #formatViolation}.
     *
     * @param propertyPath 属性路径
     * @return 结果
     */
    private static String formatPropertyPath(final Path propertyPath) {
        String result = propertyPath.toString();
        for (Path.Node each : propertyPath) {
            if (ElementKind.CONTAINER_ELEMENT != each.getKind()) {
                continue;
            }
            Path.ContainerElementNode containerElementNode = each.as(Path.ContainerElementNode.class);
            if (!Map.class.equals(containerElementNode.getContainerClass())) {
                continue;
            }
            String node = String.format("[%s].%s", each.getKey(), each.getName());
            result = result.replace(node, String.format("<%s>%s", 0 == containerElementNode.getTypeArgumentIndex() ? "K" : "V", node));
        }
        return result;
    }
}
