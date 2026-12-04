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

package org.apache.shardingsphere.infra.binder.oracle;

import org.apache.shardingsphere.infra.binder.context.segment.select.projection.extractor.DialectProjectionIdentifierExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.LiteralExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ExpressionProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.SubqueryProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

/**
 * 通过 {@link DialectProjectionIdentifierExtractor} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "Oracle"}。
 * Projection identifier extractor or Oracle.
 */
public final class OracleProjectionIdentifierExtractor implements DialectProjectionIdentifierExtractor {
    
    /**
     * 取得标识符值.
     *
     * @see DialectProjectionIdentifierExtractor#getIdentifierValue
     */
    @Override
    public String getIdentifierValue(final IdentifierValue identifierValue) {
        return identifierValue.getValue().toUpperCase();
    }
    
    /**
     * 此方法实现 {@link DialectProjectionIdentifierExtractor#getColumnNameFromFunction} 定义的契约.
     */
    @Override
    public String getColumnNameFromFunction(final String functionName, final String functionExpression) {
        return functionExpression.replace(" ", "").toUpperCase();
    }
    
    /**
     * 此方法实现 {@link DialectProjectionIdentifierExtractor#getColumnNameFromExpression} 定义的契约.
     */
    @Override
    public String getColumnNameFromExpression(final ExpressionSegment expressionSegment) {
        if (expressionSegment instanceof ExpressionProjectionSegment && ((ExpressionProjectionSegment) expressionSegment).getExpr() instanceof LiteralExpressionSegment) {
            LiteralExpressionSegment literalExpression = (LiteralExpressionSegment) ((ExpressionProjectionSegment) expressionSegment).getExpr();
            if (literalExpression.isNullLiteral()) {
                return "NULL";
            }
            Object literal = literalExpression.getLiterals();
            if (literal instanceof String) {
                return String.format("'%s'", literal.toString().replace("'", "''"));
            }
        }
        String text = expressionSegment.getText();
        return null == text ? "" : text.replace(" ", "").toUpperCase();
    }
    
    /**
     * 此方法实现 {@link DialectProjectionIdentifierExtractor#getColumnNameFromSubquery} 定义的契约.
     */
    @Override
    public String getColumnNameFromSubquery(final SubqueryProjectionSegment subquerySegment) {
        return subquerySegment.getText().replace(" ", "").toUpperCase();
    }
    
    /**
     * 适用的数据库方言为 {@code "Oracle"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "Oracle";
    }
}
