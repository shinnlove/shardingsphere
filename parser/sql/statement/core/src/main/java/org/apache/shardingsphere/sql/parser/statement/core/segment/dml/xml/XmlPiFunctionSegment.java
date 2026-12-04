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

package org.apache.shardingsphere.sql.parser.statement.core.segment.dml.xml;

import lombok.Getter;
import lombok.Setter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.complex.ComplexExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;

/**
 * 用 {@code XmlPiFunctionSegment} 表示该语法片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Xml processing instruction Function segment.
 */
@Getter
@Setter
public final class XmlPiFunctionSegment implements ComplexExpressionSegment, ProjectionSegment {
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private final String functionName;
    
    private final String identifier;
    
    private final ExpressionSegment evalNameValueExpr;
    
    private final ExpressionSegment valueExpr;
    
    private final String text;
    
    /**
     * 构造时同时保存片段起始位置与片段结束位置.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param functionName 函数名称
     * @param identifier 标识符
     * @param valueExpr value expr
     * @param text 文本
     */
    public XmlPiFunctionSegment(final int startIndex, final int stopIndex, final String functionName, final String identifier, final ExpressionSegment valueExpr, final String text) {
        this.startIndex = startIndex;
        this.stopIndex = stopIndex;
        this.functionName = functionName;
        evalNameValueExpr = null;
        this.identifier = identifier;
        this.valueExpr = valueExpr;
        this.text = text;
    }
    
    /**
     * 构造时同时保存片段起始位置与片段结束位置.
     *
     * @param startIndex 片段起始位置
     * @param stopIndex 片段结束位置
     * @param functionName 函数名称
     * @param evalNameValueExpr eval name value expr
     * @param valueExpr value expr
     * @param text 文本
     */
    public XmlPiFunctionSegment(final int startIndex, final int stopIndex, final String functionName, final ExpressionSegment evalNameValueExpr, final ExpressionSegment valueExpr, final String text) {
        this.startIndex = startIndex;
        this.stopIndex = stopIndex;
        this.functionName = functionName;
        identifier = null;
        this.evalNameValueExpr = evalNameValueExpr;
        this.valueExpr = valueExpr;
        this.text = text;
    }
    
    /**
     * 返回文本.
     *
     * @see ProjectionSegment#getColumnLabel
     */
    @Override
    public String getColumnLabel() {
        return text;
    }
}
