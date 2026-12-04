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

package org.apache.shardingsphere.encrypt.checker.cryptographic;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.encrypt.rewrite.token.comparator.EncryptorComparator;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.generic.UnsupportedSQLOperationException;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.QuantifySubqueryExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.RowExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.subquery.SubqueryExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.subquery.SubquerySegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ColumnProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.bound.ColumnSegmentBoundInfo;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 从 {@link #checkIsSame} 可进入列加密的处理逻辑。
 * Subquery nested in binary operation encryptor checker.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SubqueryNestedInBinaryOperationEncryptorChecker {
    
    /**
     * 满足 {@code isNotColumnAndSubquery(left) || isNotColumnAndSubquery(right)}时提前结束本次处理。
     * Check whether binary operations with subquery use same encryptor.
     *
     * @param left left expression
     * @param right right expression
     * @param encryptRule 加密规则 (encrypt rule)
     * @param scenario scenario
     */
    public static void checkIsSame(final ExpressionSegment left, final ExpressionSegment right, final EncryptRule encryptRule, final String scenario) {
        if (isNotColumnAndSubquery(left) || isNotColumnAndSubquery(right)) {
            return;
        }
        if (left instanceof RowExpression) {
            checkRowExpressionEncryptor((RowExpression) left, right, encryptRule, scenario);
            return;
        }
        if (right instanceof RowExpression) {
            checkRowExpressionEncryptor((RowExpression) right, left, encryptRule, scenario);
            return;
        }
        ColumnSegmentBoundInfo leftColumnInfo = left instanceof ColumnSegment ? ((ColumnSegment) left).getColumnBoundInfo() : getSubqueryColumnBoundInfo(left);
        ColumnSegmentBoundInfo rightColumnInfo = right instanceof ColumnSegment ? ((ColumnSegment) right).getColumnBoundInfo() : getSubqueryColumnBoundInfo(right);
        checkEncryptorIsSame(leftColumnInfo, rightColumnInfo, encryptRule, scenario);
    }
    
    /**
     * 上层入口见 {@link #checkIsSame}.
     *
     * @param rowExpression 行表达式
     * @param otherExpression other expression
     * @param encryptRule 加密规则
     * @param scenario scenario
     */
    private static void checkRowExpressionEncryptor(final RowExpression rowExpression, final ExpressionSegment otherExpression, final EncryptRule encryptRule, final String scenario) {
        List<ColumnSegmentBoundInfo> rowColumnInfos = getRowExpressionColumnBoundInfos(rowExpression);
        List<ColumnSegmentBoundInfo> otherColumnInfos = getExpressionColumnBoundInfos(otherExpression, rowColumnInfos.size());
        for (int i = 0; i < rowColumnInfos.size(); i++) {
            checkEncryptorIsSame(rowColumnInfos.get(i), otherColumnInfos.get(i), encryptRule, scenario);
        }
    }
    
    /**
     * 上层入口见 {@link #checkRowExpressionEncryptor}.
     *
     * @param rowExpression 行表达式
     * @return 结果
     */
    private static List<ColumnSegmentBoundInfo> getRowExpressionColumnBoundInfos(final RowExpression rowExpression) {
        List<ColumnSegmentBoundInfo> result = new ArrayList<>();
        for (ExpressionSegment each : rowExpression.getItems()) {
            if (each instanceof ColumnSegment) {
                result.add(((ColumnSegment) each).getColumnBoundInfo());
            }
        }
        return result;
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedSQLOperationException} 说明失败原因.
     *
     * @param expression 表达式
     * @param expectedSize expected size
     * @return 结果集合，元素类型为 {@code ColumnSegmentBoundInfo}
     * @throws UnsupportedSQLOperationException 语句属于当前路径不支持的操作
     */
    private static List<ColumnSegmentBoundInfo> getExpressionColumnBoundInfos(final ExpressionSegment expression, final int expectedSize) {
        if (expression instanceof SubqueryExpressionSegment || expression instanceof SubquerySegment) {
            return getSubqueryColumnBoundInfos(expression, expectedSize);
        }
        throw new UnsupportedSQLOperationException("Row expression can only compare with subquery");
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedSQLOperationException} 说明失败原因.
     *
     * @param expression 表达式
     * @param expectedSize expected size
     * @return 结果
     */
    private static List<ColumnSegmentBoundInfo> getSubqueryColumnBoundInfos(final ExpressionSegment expression, final int expectedSize) {
        ShardingSpherePreconditions.checkState(isSubquerySegment(expression),
                () -> new UnsupportedSQLOperationException(String.format("only support subquery segment, but got %s", expression.getClass().getName())));
        SubquerySegment subquerySegment = getSubquerySegment(expression);
        Collection<ProjectionSegment> projections = subquerySegment.getSelect().getProjections().getProjections();
        ShardingSpherePreconditions.checkState(projections.size() == expectedSize,
                () -> new UnsupportedSQLOperationException(String.format("Subquery column count %d does not match row expression column count %d", projections.size(), expectedSize)));
        List<ColumnSegmentBoundInfo> result = new ArrayList<>();
        for (ProjectionSegment each : projections) {
            result.add(each instanceof ColumnProjectionSegment
                    ? ((ColumnProjectionSegment) each).getColumn().getColumnBoundInfo()
                    : new ColumnSegmentBoundInfo(new IdentifierValue(each.getColumnLabel())));
        }
        return result;
    }
    
    /**
     * 取得子查询片段.
     *
     * @param expression 表达式
     * @return 子查询片段
     */
    private static SubquerySegment getSubquerySegment(final ExpressionSegment expression) {
        if (expression instanceof SubquerySegment) {
            return (SubquerySegment) expression;
        }
        return expression instanceof QuantifySubqueryExpression ? ((QuantifySubqueryExpression) expression).getSubquery() : ((SubqueryExpressionSegment) expression).getSubquery();
    }
    
    /**
     * 取得子查询列绑定后的信息.
     *
     * @param expression 表达式
     * @return 子查询列绑定后的信息
     */
    private static ColumnSegmentBoundInfo getSubqueryColumnBoundInfo(final ExpressionSegment expression) {
        ShardingSpherePreconditions.checkState(isSubquerySegment(expression),
                () -> new UnsupportedSQLOperationException(String.format("only support subquery segment, but got %s", expression.getClass().getName())));
        SubquerySegment subquerySegment = getSubquerySegment(expression);
        ProjectionSegment projection = subquerySegment.getSelect().getProjections().getProjections().iterator().next();
        return projection instanceof ColumnProjectionSegment
                ? ((ColumnProjectionSegment) projection).getColumn().getColumnBoundInfo()
                : new ColumnSegmentBoundInfo(new IdentifierValue(projection.getColumnLabel()));
    }
    
    private static boolean isNotColumnAndSubquery(final ExpressionSegment expression) {
        return !(expression instanceof ColumnSegment) && !(expression instanceof RowExpression) && !isSubquerySegment(expression);
    }
    
    /**
     * 由 {@link #getSubqueryColumnBoundInfos} 和 {@link #getSubqueryColumnBoundInfo} 复用该处理步骤.
     *
     * @param expression 表达式
     * @return 条件满足时返回 true
     */
    private static boolean isSubquerySegment(final ExpressionSegment expression) {
        return expression instanceof SubqueryExpressionSegment || expression instanceof SubquerySegment || expression instanceof QuantifySubqueryExpression;
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedSQLOperationException} 说明失败原因.
     *
     * @param leftColumnInfo left column info
     * @param rightColumnInfo right column info
     * @param encryptRule 加密规则
     * @param scenario scenario
     * @throws UnsupportedSQLOperationException 语句属于当前路径不支持的操作
     */
    private static void checkEncryptorIsSame(final ColumnSegmentBoundInfo leftColumnInfo, final ColumnSegmentBoundInfo rightColumnInfo, final EncryptRule encryptRule, final String scenario) {
        if (EncryptorComparator.isEquivalentFilterSame(encryptRule, leftColumnInfo, rightColumnInfo)) {
            return;
        }
        String reason = "Can not use different encryptor for " + leftColumnInfo + " and " + rightColumnInfo + " in " + scenario;
        throw new UnsupportedSQLOperationException(reason);
    }
}
