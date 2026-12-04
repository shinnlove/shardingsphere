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

package org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple;

import lombok.Getter;

/**
 * 由 {@link org.apache.shardingsphere.sql.parser.statement.core.util.SQLUtils#createLiteralExpression} 构造。调用方可通过 {@link LiteralExpressionSegment} 的契约使用该实现。
 * Temporal literal expression segment.
 */
public final class TemporalLiteralExpressionSegment extends LiteralExpressionSegment {
    
    private final String text;
    
    @Getter
    private final String dataType;
    
    public TemporalLiteralExpressionSegment(final int startIndex, final int stopIndex, final Object literals, final String text) {
        this(startIndex, stopIndex, literals, text, "");
    }
    
    public TemporalLiteralExpressionSegment(final int startIndex, final int stopIndex, final Object literals, final String text, final String dataType) {
        super(startIndex, stopIndex, literals);
        this.text = text;
        this.dataType = dataType;
    }
    
    /**
     * 返回文本.
     *
     * @see LiteralExpressionSegment#getText
     */
    @Override
    public String getText() {
        return text;
    }
}
