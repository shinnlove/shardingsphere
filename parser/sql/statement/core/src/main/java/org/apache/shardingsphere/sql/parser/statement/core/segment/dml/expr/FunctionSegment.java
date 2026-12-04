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

package org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.complex.ComplexExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OwnerSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.WindowItemSegment;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 用 {@code FunctionSegment} 表示该语法片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Function segment.
 */
@RequiredArgsConstructor
@Getter
public final class FunctionSegment implements ComplexExpressionSegment {
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final String functionName;
    
    private final String text;
    
    /** 参数列表.  */
    private final Collection<ExpressionSegment> parameters = new LinkedList<>();
    
    @Setter
    private OwnerSegment owner;
    
    @Setter
    private WindowItemSegment window;
    
    @Setter
    private ExpressionSegment filter;
    
    @Setter
    private boolean ignoreNulls;
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get window.
     *
     * @return window
     */
    public Optional<WindowItemSegment> getWindow() {
        return Optional.ofNullable(window);
    }
    
    /**
     * 取得聚合函数的 FILTER 谓词，语句中省略该子句时返回 Optional.empty()。
     * Get aggregate filter predicate.
     *
     * @return aggregate filter predicate
     */
    public Optional<ExpressionSegment> getFilter() {
        return Optional.ofNullable(filter);
    }
    
}
