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

import com.google.common.base.Preconditions;
import lombok.Getter;
import lombok.ToString;
import org.apache.shardingsphere.sql.parser.statement.core.extractor.ExpressionExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.LiteralExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.ParameterMarkerExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.ParameterMarkerSegment;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementBindingContext#getInsertValueContexts} 创建，用于在该次处理过程中传递上下文。
 * Insert value context.
 */
@Getter
@ToString
public final class InsertValueContext {
    
    private final int parameterCount;
    
    private final List<ExpressionSegment> valueExpressions;
    
    private final List<ParameterMarkerSegment> parameterMarkerExpressions;
    
    /** 参数列表.  */
    private final List<Object> parameters;
    
    private final int parametersOffset;
    
    /**
     * 由 {@code getValueExpressions(assignments)} 初始化 {@code valueExpressions}.
     *
     * @param assignments assignments
     * @param params 当前调用的参数列表
     * @param parametersOffset 参数列表偏移量
     */
    public InsertValueContext(final Collection<ExpressionSegment> assignments, final List<Object> params, final int parametersOffset) {
        valueExpressions = getValueExpressions(assignments);
        parameterMarkerExpressions = new ArrayList<>(ExpressionExtractor.getParameterMarkerExpressions(assignments));
        parameterCount = parameterMarkerExpressions.size();
        this.parametersOffset = parametersOffset;
        parameters = getParameters(params, parametersOffset);
    }
    
    /**
     * 取得值表达式集合.
     *
     * @param assignments assignments
     * @return 值表达式集合
     */
    private List<ExpressionSegment> getValueExpressions(final Collection<ExpressionSegment> assignments) {
        List<ExpressionSegment> result = new ArrayList<>(assignments.size());
        result.addAll(assignments);
        return result;
    }
    
    /**
     * 满足 {@code params.isEmpty() || 0 == parameterCount}时返回 {@code Collections.emptyList()}.
     *
     * @param params 当前调用的参数列表
     * @param paramsOffset params offset
     * @return 参数列表
     */
    private List<Object> getParameters(final List<Object> params, final int paramsOffset) {
        if (params.isEmpty() || 0 == parameterCount) {
            return Collections.emptyList();
        }
        List<Object> result = new ArrayList<>(parameterCount);
        result.addAll(params.subList(paramsOffset, paramsOffset + parameterCount));
        return result;
    }
    
    /**
     * 取得字面量值。
     * Get literal value.
     *
     * @param index 下标 (index)
     * @return literal value
     */
    public Optional<Object> getLiteralValue(final int index) {
        ExpressionSegment valueExpression = valueExpressions.get(index);
        if (valueExpression instanceof ParameterMarkerExpressionSegment) {
            return Optional.ofNullable(parameters.get(getParameterIndex((ParameterMarkerExpressionSegment) valueExpression)));
        }
        if (valueExpression instanceof LiteralExpressionSegment) {
            return Optional.ofNullable(((LiteralExpressionSegment) valueExpression).getLiterals());
        }
        return Optional.empty();
    }
    
    /**
     * 取得参数位置。
     * Get parameter index via column index.
     *
     * @param index 下标 (column index)
     * @return parameter index
     */
    public int getParameterIndex(final int index) {
        ExpressionSegment valueExpression = valueExpressions.get(index);
        return valueExpression instanceof ParameterMarkerExpressionSegment ? getParameterIndex((ParameterMarkerExpressionSegment) valueExpression) : -1;
    }
    
    /**
     * 满足 {@code result >= 0}时返回 {@code result}.
     *
     * @param paramMarkerExpression param marker expression
     * @return 参数位置
     */
    private int getParameterIndex(final ParameterMarkerExpressionSegment paramMarkerExpression) {
        int result = getParameterMarkerIndex(paramMarkerExpression.getParameterMarkerIndex());
        if (result >= 0) {
            return result;
        }
        result = paramMarkerExpression.getParameterMarkerIndex() - parametersOffset;
        Preconditions.checkArgument(result >= 0, "Can not get parameter index.");
        return result;
    }
    
    private int getParameterMarkerIndex(final int parameterMarkerIndex) {
        for (int i = 0; i < parameterMarkerExpressions.size(); i++) {
            if (parameterMarkerExpressions.get(i).getParameterIndex() == parameterMarkerIndex) {
                return i;
            }
        }
        return -1;
    }
}
