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

package org.apache.shardingsphere.infra.binder.context.segment.insert.values;

import lombok.Getter;
import lombok.ToString;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 由 {@link org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementBindingContext#getInsertSelectContext} 创建，用于在该次处理过程中传递上下文。
 * Insert select context.
 */
@Getter
@ToString
public final class InsertSelectContext {
    
    /** 参数列表.  */
    private final List<Object> parameters;
    
    private final SelectStatementContext selectStatementContext;
    
    /**
     * 由 {@code getParameters(params, parametersOffset)} 初始化 {@code parameters}.
     *
     * @param selectStatementContext 选择语句上下文
     * @param params 当前调用的参数列表
     * @param parametersOffset 参数列表偏移量
     */
    public InsertSelectContext(final SelectStatementContext selectStatementContext, final List<Object> params, final int parametersOffset) {
        this.selectStatementContext = selectStatementContext;
        parameters = getParameters(params, parametersOffset);
    }
    
    /**
     * 满足 {@code params.isEmpty() || 0 == parameterCount}时返回 {@code Collections.emptyList()}.
     *
     * @param params 当前调用的参数列表
     * @param parametersOffset 参数列表偏移量
     * @return 参数列表
     */
    private List<Object> getParameters(final List<Object> params, final int parametersOffset) {
        int parameterCount = selectStatementContext.getSqlStatement().getParameterCount();
        if (params.isEmpty() || 0 == parameterCount) {
            return Collections.emptyList();
        }
        List<Object> result = new ArrayList<>(parameterCount);
        result.addAll(params.subList(parametersOffset, parametersOffset + parameterCount));
        return result;
    }
}
