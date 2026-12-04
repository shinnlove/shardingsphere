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

package org.apache.shardingsphere.infra.binder.context.available;

import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BinaryOperationExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.predicate.WhereSegment;

import java.util.Collection;

/**
 * 定义 SQL 绑定中的扩展契约。可从实现 {@link org.apache.shardingsphere.infra.binder.context.statement.type.ddl.CursorStatementContext} 进入具体处理。
 * Where context available.
 */
public interface WhereContextAvailable {
    
    /**
     * Get where segments.
     *
     * @return where segments
     */
    Collection<WhereSegment> getWhereSegments();
    
    /**
     * 取得列片段集合。
     * Get column segments.
     *
     * @return column segments
     */
    Collection<ColumnSegment> getColumnSegments();
    
    /**
     * Get join condition segments.
     *
     * @return join condition segments
     */
    Collection<BinaryOperationExpression> getJoinConditions();
}
