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

package org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.segment.expression.impl;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.google.common.base.Preconditions;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.calcite.sql.SqlBasicCall;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.SqlOperator;
import org.apache.calcite.sql.fun.SqlStdOperatorTable;
import org.apache.calcite.sql.parser.SqlParserPos;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.UnaryOperationExpression;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.operator.common.SQLExtensionOperatorTable;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.segment.expression.ExpressionConverter;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 从 {@link #convert} 可进入联邦查询的处理逻辑。
 * Unary operation expression converter.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UnaryOperationExpressionConverter {
    
    private static final Map<String, SqlOperator> REGISTRY = new CaseInsensitiveMap<>();
    
    static {
        register();
    }
    
    private static void register() {
        register(SqlStdOperatorTable.UNARY_PLUS);
        register(SqlStdOperatorTable.UNARY_MINUS);
        register(SQLExtensionOperatorTable.TILDE);
    }
    
    /**
     * 将调用交给 {@code REGISTRY.put}.
     *
     * @param sqlOperator SQL运算符
     */
    private static void register(final SqlOperator sqlOperator) {
        REGISTRY.put(sqlOperator.getName(), sqlOperator);
    }
    
    /**
     * 完成 {@code convert} 后返回 {@code new SqlBasicCall(operator, sqlNodes, SqlParserPos.ZERO)}.
     * Convert unary operation expression to SQL node.
     *
     * @param segment 语句片段 (unary operation expression)
     * @return SQL node
     */
    public static SqlBasicCall convert(final UnaryOperationExpression segment) {
        SqlOperator operator = convertOperator(segment);
        List<SqlNode> sqlNodes = convertSqlNodes(segment);
        return new SqlBasicCall(operator, sqlNodes, SqlParserPos.ZERO);
    }
    
    /**
     * 转换运算符.
     *
     * @param segment 语句片段
     * @return {@code SqlOperator} 类型的结果
     */
    private static SqlOperator convertOperator(final UnaryOperationExpression segment) {
        String operator = segment.getOperator();
        Preconditions.checkState(REGISTRY.containsKey(operator), "Unsupported SQL operator: %s", operator);
        return REGISTRY.get(operator);
    }
    
    /**
     * 转换SQL节点集合.
     *
     * @param segment 语句片段
     * @return 结果
     */
    private static List<SqlNode> convertSqlNodes(final UnaryOperationExpression segment) {
        SqlNode expression = ExpressionConverter.convert(segment.getExpression()).orElseThrow(IllegalStateException::new);
        List<SqlNode> result = new LinkedList<>();
        result.add(expression);
        return result;
    }
}
