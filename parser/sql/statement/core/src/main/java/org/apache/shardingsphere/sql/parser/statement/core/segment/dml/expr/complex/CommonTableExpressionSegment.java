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

package org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.complex;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.subquery.SubquerySegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.table.TableSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.dml.DMLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 用 {@code CommonTableExpressionSegment} 表示该语法片段。原始 SQL 中的位置用于将该片段与绑定或改写阶段对应起来。
 * Common table expression segment.
 * The body is a SELECT subquery or a data-modifying statement; the other body field is null.
 */
@AllArgsConstructor
@Getter
public final class CommonTableExpressionSegment implements TableSegment {
    
    /** 片段起始位置.  */
    private final int startIndex;
    
    /** 片段结束位置.  */
    private final int stopIndex;
    
    private AliasSegment aliasSegment;
    
    private final SubquerySegment subquery;
    
    private final DMLStatement dataModification;
    
    private final Collection<ColumnSegment> columns = new LinkedList<>();
    
    private final Collection<ColumnSegment> searchColumns = new LinkedList<>();
    
    private final Collection<ColumnSegment> cycleColumns = new LinkedList<>();
    
    /**
     * 取得语句。
     * Get the actual statement of the common table expression.
     *
     * @return SELECT or data-modifying statement
     */
    public DMLStatement getStatement() {
        return null == dataModification ? subquery.getSelect() : dataModification;
    }
    
    /**
     * 取得别名名称.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#getAliasName
     */
    @Override
    public Optional<String> getAliasName() {
        return getAlias().map(IdentifierValue::getValue);
    }
    
    /**
     * 取得别名.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#getAlias
     */
    @Override
    public Optional<IdentifierValue> getAlias() {
        return Optional.of(aliasSegment).map(AliasSegment::getIdentifier);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#getAliasSegment
     */
    @Override
    public Optional<AliasSegment> getAliasSegment() {
        return Optional.ofNullable(aliasSegment);
    }
    
    /**
     * 设置别名.
     *
     * @see org.apache.shardingsphere.sql.parser.statement.core.segment.generic.AliasAvailable#setAlias
     */
    @Override
    public void setAlias(final AliasSegment alias) {
        aliasSegment = alias;
    }
}
