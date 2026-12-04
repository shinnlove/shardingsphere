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

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.calcite.sql.SqlNode;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.QuantifySubqueryExpression;
import org.apache.shardingsphere.sqlfederation.compiler.sql.ast.converter.statement.type.SelectStatementConverter;

/**
 * 从 {@link #convert} 可进入联邦查询的处理逻辑。
 * Quantify subquery expression converter.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class QuantifySubqueryExpressionConverter {
    
    /**
     * 从新建的 {@link SelectStatementConverter} 开始计算，返回表达式最终取 {@code convert} 的结果，类型为 {@code SqlNode}.
     * Convert quantify subquery expression to SQL node.
     *
     * @param expression 表达式 (quantify subquery expression)
     * @return SQL node
     */
    public static SqlNode convert(final QuantifySubqueryExpression expression) {
        return new SelectStatementConverter().convert(expression.getSubquery().getSelect());
    }
}
