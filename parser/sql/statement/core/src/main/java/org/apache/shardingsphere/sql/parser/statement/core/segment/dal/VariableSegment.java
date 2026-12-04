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

package org.apache.shardingsphere.sql.parser.statement.core.segment.dal;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;

import java.util.Optional;

/**
 * 用 {@code VariableSegment} 表示该语法片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Variable segment.
 */
@RequiredArgsConstructor
@Getter
@Setter
public final class VariableSegment implements ExpressionSegment {
    
    /**
     * 枚举 SQL 解析中的{@code VariableType} 取值。
     * Variable type.
     */
    public enum VariableType {
        
        USER, SYSTEM, INTERNAL
    }
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final String variable;
    
    private String scope;
    
    private VariableType variableType = VariableType.SYSTEM;
    
    /**
     * 构造时同时保存片段起始位置与片段结束位置.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param variable variable
     * @param scope scope
     */
    public VariableSegment(final int startIndex, final int stopIndex, final String variable, final String scope) {
        this.startIndex = startIndex;
        this.stopIndex = stopIndex;
        this.variable = variable;
        this.scope = scope;
    }
    
    /**
     * Set variable type.
     *
     * @param variableType variable type
     * @return variable segment
     */
    public VariableSegment withVariableType(final VariableType variableType) {
        this.variableType = variableType;
        return this;
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get scope.
     *
     * @return scope
     */
    public Optional<String> getScope() {
        return Optional.ofNullable(scope);
    }
    
    /**
     * 返回当前保存的 {@code variable}.
     *
     * @see ExpressionSegment#getText
     */
    @Override
    public String getText() {
        return variable;
    }
}
