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

package org.apache.shardingsphere.infra.binder.context.segment.select.pagination;

import lombok.Getter;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BinaryOperationExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.CaseWhenExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.LiteralExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.ParameterMarkerExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.ExpressionPaginationValueSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.NumberLiteralPaginationValueSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.PaginationValueSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.ParameterMarkerPaginationValueSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.limit.LimitValueSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.rownum.ExpressionRowNumberValueSegment;

import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * 同时保留用户请求的窗口和下推分片时需要读取的范围。归并阶段仍要按原始 offset、rowCount 输出最终页。
 * Pagination context.
 */
public final class PaginationContext {
    
    @Getter
    private final boolean hasPagination;
    
    /** 分页偏移的语法片段.  */
    private final PaginationValueSegment offsetSegment;
    
    /** 分页条数的语法片段.  */
    private final PaginationValueSegment rowCountSegment;
    
    /** 请求指定的原始偏移.  */
    private final Long actualOffset;
    
    /** 请求指定的原始行数.  */
    private final Long actualRowCount;
    
    /**
     * 构造时同时保存分页偏移的语法片段与分页条数的语法片段.
     *
     * @param offsetSegment 分页偏移的语法片段
     * @param rowCountSegment 分页条数的语法片段
     * @param params 当前调用的参数列表
     */
    public PaginationContext(final PaginationValueSegment offsetSegment, final PaginationValueSegment rowCountSegment, final List<Object> params) {
        hasPagination = null != offsetSegment || null != rowCountSegment;
        this.offsetSegment = offsetSegment;
        this.rowCountSegment = rowCountSegment;
        actualOffset = null == offsetSegment ? Long.valueOf(0L) : getValue(offsetSegment, params);
        actualRowCount = null == rowCountSegment ? null : getValue(rowCountSegment, params);
    }
    
    /**
     * 取得值.
     *
     * @param paginationValueSegment 分页值片段
     * @param params 当前调用的参数列表
     * @return 值
     */
    private Long getValue(final PaginationValueSegment paginationValueSegment, final List<Object> params) {
        if (paginationValueSegment instanceof ParameterMarkerPaginationValueSegment) {
            Object obj = null == params || params.isEmpty() ? 0L : params.get(((ParameterMarkerPaginationValueSegment) paginationValueSegment).getParameterIndex());
            if (null == obj) {
                return null;
            }
            return getLongValue(obj);
        }
        if (paginationValueSegment instanceof ExpressionRowNumberValueSegment) {
            return ((ExpressionRowNumberValueSegment) paginationValueSegment).getValue(params);
        }
        if (paginationValueSegment instanceof ExpressionPaginationValueSegment) {
            return getValueFromExpression(((ExpressionPaginationValueSegment) paginationValueSegment).getExpression(), params);
        }
        return ((NumberLiteralPaginationValueSegment) paginationValueSegment).getValue();
    }
    
    /**
     * 取得长整数值.
     *
     * @param value 值
     * @return 长整数值
     */
    private Long getLongValue(final Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof byte[]) {
            return Long.parseLong(new String((byte[]) value, StandardCharsets.UTF_8));
        }
        return Long.parseLong(value.toString());
    }
    
    /**
     * 由 {@link #getValue} 和 {@link #getValueFromBinaryOperationExpression} 复用该处理步骤.
     *
     * @param expressionSegment 表达式片段
     * @param params 当前调用的参数列表
     * @return 值来源于表达式
     */
    private Long getValueFromExpression(final ExpressionSegment expressionSegment, final List<Object> params) {
        if (expressionSegment instanceof BinaryOperationExpression) {
            return getValueFromBinaryOperationExpression((BinaryOperationExpression) expressionSegment, params);
        }
        if (expressionSegment instanceof CaseWhenExpression) {
            return getValueFromCaseWhenExpression((CaseWhenExpression) expressionSegment, params);
        }
        return null;
    }
    
    /**
     * 满足 {@code null == left || null == right}时返回 {@code null}.
     *
     * @param binaryOperationExpression binary operation expression
     * @param params 当前调用的参数列表
     * @return {@code Long} 类型的结果
     */
    private Long getValueFromBinaryOperationExpression(final BinaryOperationExpression binaryOperationExpression, final List<Object> params) {
        Long left = getValueFromExpression(binaryOperationExpression.getLeft(), params);
        Long right = getValueFromExpression(binaryOperationExpression.getRight(), params);
        if (null == left || null == right) {
            return null;
        }
        switch (binaryOperationExpression.getOperator()) {
            case "+":
                return left + right;
            case "-":
                return left - right;
            case "*":
                return left * right;
            case "/":
                return 0L == right ? null : left / right;
            default:
                return null;
        }
    }
    
    /**
     * 满足 {@code null != caseWhenExpression.getCaseExpr()}时返回 {@code null}.
     *
     * @param caseWhenExpression case when expression
     * @param params 当前调用的参数列表
     * @return {@code Long} 类型的结果
     */
    private Long getValueFromCaseWhenExpression(final CaseWhenExpression caseWhenExpression, final List<Object> params) {
        if (null != caseWhenExpression.getCaseExpr()) {
            return null;
        }
        Iterator<ExpressionSegment> whenIterator = caseWhenExpression.getWhenExprs().iterator();
        Iterator<ExpressionSegment> thenIterator = caseWhenExpression.getThenExprs().iterator();
        while (whenIterator.hasNext() && thenIterator.hasNext()) {
            Boolean whenValue = getBooleanValueFromExpression(whenIterator.next(), params);
            if (Boolean.TRUE.equals(whenValue)) {
                return getValueFromExpression(thenIterator.next(), params);
            }
            thenIterator.next();
        }
        return null == caseWhenExpression.getElseExpr() ? null : getValueFromExpression(caseWhenExpression.getElseExpr(), params);
    }
    
    /**
     * 上层入口见 {@link #getValueFromCaseWhenExpression}.
     *
     * @param expressionSegment 表达式片段
     * @param params 当前调用的参数列表
     * @return 布尔值值来源于表达式
     */
    private Boolean getBooleanValueFromExpression(final ExpressionSegment expressionSegment, final List<Object> params) {
        if (expressionSegment instanceof LiteralExpressionSegment) {
            Object literals = ((LiteralExpressionSegment) expressionSegment).getLiterals();
            if (literals instanceof Boolean) {
                return (Boolean) literals;
            }
            return null == literals ? null : Boolean.parseBoolean(literals.toString());
        }
        if (expressionSegment instanceof ParameterMarkerExpressionSegment) {
            Object obj = null == params || params.isEmpty() ? null : params.get(((ParameterMarkerExpressionSegment) expressionSegment).getParameterMarkerIndex());
            return null == obj ? null : Boolean.parseBoolean(obj.toString());
        }
        return null;
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get offset segment.
     *
     * @return offset segment
     */
    public Optional<PaginationValueSegment> getOffsetSegment() {
        return Optional.ofNullable(offsetSegment);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get row count segment.
     *
     * @return row count segment
     */
    public Optional<PaginationValueSegment> getRowCountSegment() {
        return Optional.ofNullable(rowCountSegment);
    }
    
    /**
     * 取得请求指定的原始偏移。
     * Get actual offset.
     *
     * @return actual offset
     */
    public long getActualOffset() {
        if (null == offsetSegment) {
            return 0L;
        }
        return offsetSegment.isBoundOpened() ? actualOffset - 1 : actualOffset;
    }
    
    /**
     * 分页条数的语法片段为空时返回 {@code Optional.empty()}。
     * Get actual row count.
     *
     * @return actual row count
     */
    public Optional<Long> getActualRowCount() {
        if (null == rowCountSegment) {
            return Optional.empty();
        }
        return Optional.of(rowCountSegment.isBoundOpened() ? actualRowCount + 1L : actualRowCount);
    }
    
    /**
     * 取得偏移量参数位置。
     * Get offset parameter index.
     *
     * @return offset parameter index
     */
    public Optional<Integer> getOffsetParameterIndex() {
        // TODO handle offsetSegment instance of ExpressionRowNumberValueSegment
        return offsetSegment instanceof ParameterMarkerPaginationValueSegment ? Optional.of(((ParameterMarkerPaginationValueSegment) offsetSegment).getParameterIndex()) : Optional.empty();
    }
    
    /**
     * 取得行数参数位置。
     * Get row count parameter index.
     *
     * @return row count parameter index
     */
    public Optional<Integer> getRowCountParameterIndex() {
        // TODO handle offsetSegment instance of ExpressionRowNumberValueSegment
        return rowCountSegment instanceof ParameterMarkerPaginationValueSegment
                ? Optional.of(((ParameterMarkerPaginationValueSegment) rowCountSegment).getParameterIndex())
                : Optional.empty();
    }
    
    /**
     * 返回固定值 {@code 0L}。
     * Get revised offset.
     *
     * @return revised offset
     */
    public long getRevisedOffset() {
        return 0L;
    }
    
    /**
     * 满足 {@code isMaxRowCount(selectStatementContext)}时返回 {@code Integer.MAX_VALUE}。
     * Get revised row count.
     *
     * @param selectStatementContext 选择语句上下文 (select statement context)
     * @return revised row count
     */
    public long getRevisedRowCount(final SelectStatementContext selectStatementContext) {
        if (isMaxRowCount(selectStatementContext)) {
            return Integer.MAX_VALUE;
        }
        return rowCountSegment instanceof LimitValueSegment ? actualOffset + actualRowCount : actualRowCount;
    }
    
    private boolean isMaxRowCount(final SelectStatementContext selectStatementContext) {
        return (!selectStatementContext.getGroupByContext().getItems().isEmpty()
                || !selectStatementContext.getProjectionsContext().getAggregationProjections().isEmpty()) && !selectStatementContext.isSameGroupByAndOrderByItems();
    }
}
