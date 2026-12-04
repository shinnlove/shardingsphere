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

package org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic;

import lombok.Getter;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.generic.UnsupportedSQLOperationException;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.sql.parser.statement.core.enums.ParameterMarkerType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.LiteralExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.ParameterMarkerExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.TemporalLiteralExpressionSegment;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/**
 * SQL 改写中的{@code InsertValue}，保存值集合、{@code substitutedSQLTokens}、{@code orderedAddedItems}。
 * Insert value.
 */
@Getter
public class InsertValue {
    
    private final List<ExpressionSegment> values;
    
    private final Map<Integer, SQLToken> substitutedSQLTokens = new HashMap<>();
    
    private final Map<Integer, Collection<Object>> orderedAddedItems = new HashMap<>();
    
    public InsertValue(final List<ExpressionSegment> values) {
        ShardingSpherePreconditions.checkNotEmpty(values, () -> new UnsupportedSQLOperationException("Insert values can not be empty"));
        this.values = values;
    }
    
    /**
     * 将调用交给 {@code substitutedSQLTokens.put}。
     * Put substituted SQL token.
     *
     * @param index 下标 (index)
     * @param sqlToken SQL改写标记 (SQL token)
     */
    public void putSubstitutedSQLToken(final int index, final SQLToken sqlToken) {
        substitutedSQLTokens.put(index, sqlToken);
    }
    
    /**
     * Add added SQL token.
     *
     * @param index index
     * @param sqlToken SQL token
     */
    public void addAddedSQLToken(final int index, final SQLToken sqlToken) {
        orderedAddedItems.computeIfAbsent(index, unused -> new LinkedList<>()).add(sqlToken);
    }
    
    /**
     * 返回值取自 {@code toString} 的调用结果，类型为 {@code String}.
     */
    @Override
    public final String toString() {
        StringJoiner result = new StringJoiner(", ", "(", ")");
        for (int i = 0; i < values.size(); i++) {
            result.add(getValue(i));
            getAddedItems(i, result);
        }
        return result.toString();
    }
    
    /**
     * {@code currentAddedItems}为空时提前结束本次处理.
     *
     * @param index 下标
     * @param joiner joiner
     */
    private void getAddedItems(final int index, final StringJoiner joiner) {
        Collection<Object> currentAddedItems = orderedAddedItems.get(index);
        if (null == currentAddedItems) {
            return;
        }
        for (Object each : currentAddedItems) {
            joiner.add(getItemValue(each));
        }
    }
    
    /**
     * 取得条目值.
     *
     * @param value 值
     * @return 条目值
     * @throws IllegalStateException 当前状态无法完成该操作
     */
    private String getItemValue(final Object value) {
        if (value instanceof ExpressionSegment) {
            return doGetValue((ExpressionSegment) value);
        }
        if (value instanceof SQLToken) {
            return value.toString();
        }
        throw new IllegalStateException("Unsupported type: " + value.getClass().getName());
    }
    
    /**
     * 取得值。
     * Get value.
     *
     * @param index 下标 (index)
     * @return value
     */
    public String getValue(final int index) {
        SQLToken substitutedSQLToken = substitutedSQLTokens.get(index);
        return null == substitutedSQLToken ? doGetValue(values.get(index)) : substitutedSQLToken.toString();
    }
    
    /**
     * 由 {@link #getItemValue} 和 {@link #getValue} 复用该处理步骤.
     *
     * @param expressionSegment 表达式片段
     * @return {@code String} 类型的结果
     */
    private String doGetValue(final ExpressionSegment expressionSegment) {
        if (expressionSegment instanceof ParameterMarkerExpressionSegment) {
            ParameterMarkerExpressionSegment segment = (ParameterMarkerExpressionSegment) expressionSegment;
            return ParameterMarkerType.QUESTION == segment.getParameterMarkerType() ? "?" : "$" + (segment.getParameterMarkerIndex() + 1);
        }
        if (expressionSegment instanceof TemporalLiteralExpressionSegment) {
            return expressionSegment.getText();
        }
        if (expressionSegment instanceof LiteralExpressionSegment) {
            Object literals = ((LiteralExpressionSegment) expressionSegment).getLiterals();
            return getLiteralValue((LiteralExpressionSegment) expressionSegment, literals);
        }
        return expressionSegment.getText();
    }
    
    /**
     * 取得字面量值.
     *
     * @param expressionSegment 表达式片段
     * @param literals literals
     * @return 字面量值
     */
    private String getLiteralValue(final LiteralExpressionSegment expressionSegment, final Object literals) {
        if (null == literals) {
            return "NULL";
        }
        return literals instanceof String ? "'" + expressionSegment.getLiterals() + "'" : String.valueOf(literals);
    }
}
