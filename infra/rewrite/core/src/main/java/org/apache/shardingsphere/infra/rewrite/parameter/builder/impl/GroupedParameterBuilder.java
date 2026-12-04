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

package org.apache.shardingsphere.infra.rewrite.parameter.builder.impl;

import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.infra.rewrite.parameter.builder.ParameterBuilder;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.infra.rewrite.context.SQLRewriteContext#buildGroupedParameterBuilder} 构造。调用方可通过 {@link ParameterBuilder} 的契约使用该实现。
 * Grouped parameter builder.
 */
public final class GroupedParameterBuilder implements ParameterBuilder {
    
    @Getter
    private final List<StandardParameterBuilder> parameterBuilders;
    
    @Getter
    private final StandardParameterBuilder beforeGenericParameterBuilder;
    
    @Getter
    private final StandardParameterBuilder afterGenericParameterBuilder;
    
    @Setter
    private String derivedColumnName;
    
    @Getter
    private boolean containsGroupedParams;
    
    @Getter
    private int afterGenericParameterOffset;
    
    /**
     * 初始化 {@code beforeGenericParameterBuilder}，由 {@code StandardParameterBuilder} 承担该对象内的相应职责.
     *
     * @param groupedParams grouped params
     * @param beforeGenericParams before generic params
     * @param afterGenericParams after generic params
     */
    public GroupedParameterBuilder(final List<List<Object>> groupedParams, final List<Object> beforeGenericParams, final List<Object> afterGenericParams) {
        parameterBuilders = new ArrayList<>(groupedParams.size());
        afterGenericParameterOffset += beforeGenericParams.size();
        for (List<Object> each : groupedParams) {
            parameterBuilders.add(new StandardParameterBuilder(each));
            containsGroupedParams = containsGroupedParams || !each.isEmpty();
            afterGenericParameterOffset += each.size();
        }
        beforeGenericParameterBuilder = new StandardParameterBuilder(beforeGenericParams);
        afterGenericParameterBuilder = new StandardParameterBuilder(afterGenericParams);
    }
    
    /**
     * 取得参数列表.
     *
     * @see ParameterBuilder#getParameters
     */
    @Override
    public List<Object> getParameters() {
        List<Object> result = new LinkedList<>(beforeGenericParameterBuilder.getParameters());
        for (int i = 0; i < parameterBuilders.size(); i++) {
            result.addAll(getParameters(i));
        }
        result.addAll(afterGenericParameterBuilder.getParameters());
        return result;
    }
    
    /**
     * 取得参数列表。
     * Get parameters.
     *
     * @param count 数量 (parameters group count)
     * @return parameters
     */
    public List<Object> getParameters(final int count) {
        return parameterBuilders.get(count).getParameters();
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get derived column name.
     *
     * @return derived column name
     */
    public Optional<String> getDerivedColumnName() {
        return Optional.ofNullable(derivedColumnName);
    }
}
