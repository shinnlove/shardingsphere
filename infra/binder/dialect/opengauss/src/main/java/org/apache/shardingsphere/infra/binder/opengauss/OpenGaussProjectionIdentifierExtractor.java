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

package org.apache.shardingsphere.infra.binder.opengauss;

import org.apache.shardingsphere.infra.binder.context.segment.select.projection.extractor.DialectProjectionIdentifierExtractor;
import org.apache.shardingsphere.infra.binder.postgresql.PostgreSQLProjectionIdentifierExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.SubqueryProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

/**
 * 通过 {@link DialectProjectionIdentifierExtractor} 服务描述文件注册的提供者。注册实现返回的匹配标识为 {@code "openGauss"}。
 * Projection identifier extractor for openGauss.
 */
public final class OpenGaussProjectionIdentifierExtractor implements DialectProjectionIdentifierExtractor {
    
    private final PostgreSQLProjectionIdentifierExtractor delegate = new PostgreSQLProjectionIdentifierExtractor();
    
    /**
     * 取 {@code delegate.getIdentifierValue} 的返回值作为本次调用结果.
     *
     * @see DialectProjectionIdentifierExtractor#getIdentifierValue
     */
    @Override
    public String getIdentifierValue(final IdentifierValue identifierValue) {
        return delegate.getIdentifierValue(identifierValue);
    }
    
    /**
     * 取 {@code delegate.getColumnNameFromFunction} 的返回值作为本次调用结果.
     *
     * @see DialectProjectionIdentifierExtractor#getColumnNameFromFunction
     */
    @Override
    public String getColumnNameFromFunction(final String functionName, final String functionExpression) {
        return delegate.getColumnNameFromFunction(functionName, functionExpression);
    }
    
    /**
     * 取 {@code delegate.getColumnNameFromExpression} 的返回值作为本次调用结果.
     *
     * @see DialectProjectionIdentifierExtractor#getColumnNameFromExpression
     */
    @Override
    public String getColumnNameFromExpression(final ExpressionSegment expressionSegment) {
        return delegate.getColumnNameFromExpression(expressionSegment);
    }
    
    /**
     * 取 {@code delegate.getColumnNameFromSubquery} 的返回值作为本次调用结果.
     *
     * @see DialectProjectionIdentifierExtractor#getColumnNameFromSubquery
     */
    @Override
    public String getColumnNameFromSubquery(final SubqueryProjectionSegment subquerySegment) {
        return delegate.getColumnNameFromSubquery(subquerySegment);
    }
    
    /**
     * 适用的数据库方言为 {@code "openGauss"}.
     *
     * @see org.apache.shardingsphere.database.connector.core.spi.DatabaseTypedSPI#getDatabaseType
     */
    @Override
    public String getDatabaseType() {
        return "openGauss";
    }
}
