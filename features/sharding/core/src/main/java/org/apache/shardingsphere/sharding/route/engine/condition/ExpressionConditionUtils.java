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

package org.apache.shardingsphere.sharding.route.engine.condition;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.complex.ComplexExpressionSegment;

/**
 * 从 {@link #isNowExpression} 可进入数据分片的处理逻辑。
 * Expression judgment tool for route.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExpressionConditionUtils {
    
    /**
     * 以 {@code segment instanceof ComplexExpressionSegment && "now()".equalsIgnoreCase(segment.getText())} 的结果判断当前条件。
     * Judge now() expression.
     * @param segment 语句片段 (ExpressionSegment)
     * @return true or false
     */
    public static boolean isNowExpression(final ExpressionSegment segment) {
        return segment instanceof ComplexExpressionSegment && "now()".equalsIgnoreCase(segment.getText());
    }
}
