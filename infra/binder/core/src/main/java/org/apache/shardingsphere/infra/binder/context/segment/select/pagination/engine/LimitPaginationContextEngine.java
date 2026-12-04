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

package org.apache.shardingsphere.infra.binder.context.segment.select.pagination.engine;

import org.apache.shardingsphere.infra.binder.context.segment.select.pagination.PaginationContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.exception.generic.UnsupportedSQLOperationException;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.PaginationValueSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.pagination.limit.LimitSegment;

import java.util.List;

/**
 * 由 {@link PaginationContextEngine#createPaginationContext} 构造。
 * Pagination context engine for limit.
 */
public final class LimitPaginationContextEngine {
    
    /**
     * 从 LIMIT 片段提取偏移量、行数和实参，构造 PaginationContext。隐式 FETCH 行数在这里视为不支持的操作.
     * Create pagination context.
     *
     * @param limitSegment 上限片段 (limit segment)
     * @param params 当前调用的参数列表 (SQL parameters)
     * @return pagination context
     */
    public PaginationContext createPaginationContext(final LimitSegment limitSegment, final List<Object> params) {
        PaginationValueSegment offset = limitSegment.getOffset().orElse(null);
        ShardingSpherePreconditions.checkState(!limitSegment.isImplicitRowCount(), () -> new UnsupportedSQLOperationException("Implicit FETCH row count"));
        return new PaginationContext(offset, limitSegment.getRowCount().orElse(null), params);
    }
}
