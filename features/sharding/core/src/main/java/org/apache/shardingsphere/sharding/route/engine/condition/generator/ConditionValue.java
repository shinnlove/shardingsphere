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

package org.apache.shardingsphere.sharding.route.engine.condition.generator;

import lombok.Getter;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.sharding.exception.data.NotImplementComparableValueException;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.LiteralExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.ParameterMarkerExpressionSegment;

import java.util.List;
import java.util.Optional;

/**
 * 由 {@link org.apache.shardingsphere.sharding.route.engine.condition.generator.impl.ConditionValueInOperatorGenerator#generate} 构造。
 * Condition value.
 */
public final class ConditionValue {
    
    private final Comparable<?> value;
    
    private final int parameterMarkerIndex;
    
    @Getter
    private boolean isNull;
    
    /**
     * 由 {@code getValue(expressionSegment, params)} 初始化 {@code value}.
     *
     * @param expressionSegment 表达式片段
     * @param params 当前调用的参数列表
     */
    public ConditionValue(final ExpressionSegment expressionSegment, final List<Object> params) {
        value = getValue(expressionSegment, params);
        parameterMarkerIndex = expressionSegment instanceof ParameterMarkerExpressionSegment ? ((ParameterMarkerExpressionSegment) expressionSegment).getParameterMarkerIndex() : -1;
    }
    
    /**
     * 取得值.
     *
     * @param expressionSegment 表达式片段
     * @param params 当前调用的参数列表
     * @return 值
     */
    private Comparable<?> getValue(final ExpressionSegment expressionSegment, final List<Object> params) {
        if (expressionSegment instanceof ParameterMarkerExpressionSegment) {
            return getValue((ParameterMarkerExpressionSegment) expressionSegment, params);
        }
        if (expressionSegment instanceof LiteralExpressionSegment) {
            return getValue((LiteralExpressionSegment) expressionSegment);
        }
        return null;
    }
    
    /**
     * 取得值.
     *
     * @param expressionSegment 表达式片段
     * @param params 当前调用的参数列表
     * @return 值
     */
    private Comparable<?> getValue(final ParameterMarkerExpressionSegment expressionSegment, final List<Object> params) {
        int parameterMarkerIndex = expressionSegment.getParameterMarkerIndex();
        if (parameterMarkerIndex < params.size()) {
            Object result = params.get(parameterMarkerIndex);
            isNull = null == result;
            ShardingSpherePreconditions.checkState(null == result || result instanceof Comparable, () -> new NotImplementComparableValueException("Sharding", result));
            return (Comparable<?>) result;
        }
        return null;
    }
    
    /**
     * 取得值.
     *
     * @param expressionSegment 表达式片段
     * @return 值
     */
    private Comparable<?> getValue(final LiteralExpressionSegment expressionSegment) {
        Object result = expressionSegment.getLiterals();
        isNull = null == result;
        ShardingSpherePreconditions.checkState(null == result || result instanceof Comparable, () -> new NotImplementComparableValueException("Sharding", result));
        return (Comparable<?>) result;
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get condition value.
     *
     * @return condition value
     */
    public Optional<Comparable<?>> getValue() {
        return Optional.ofNullable(value);
    }
    
    /**
     * Get parameter marker index.
     *
     * @return parameter marker index
     */
    public Optional<Integer> getParameterMarkerIndex() {
        return parameterMarkerIndex > -1 ? Optional.of(parameterMarkerIndex) : Optional.empty();
    }
}
