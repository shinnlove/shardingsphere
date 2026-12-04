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

package org.apache.shardingsphere.sharding.merge.dql.pagination;

import org.apache.shardingsphere.infra.binder.context.segment.select.pagination.PaginationContext;
import org.apache.shardingsphere.infra.merge.result.MergedResult;
import org.apache.shardingsphere.infra.merge.result.impl.decorator.DecoratorMergedResult;

import java.sql.SQLException;

/**
 * 由 {@link org.apache.shardingsphere.sharding.merge.dql.pagination.builder.dialect.SQLServerPaginationDecoratorMergedResultBuilder#build} 构造。调用方可通过 {@link DecoratorMergedResult}
 * 的契约使用该实现。
 * Decorator merged result for top and row number pagination.
 */
public final class TopAndRowNumberDecoratorMergedResult extends DecoratorMergedResult {
    
    private final PaginationContext paginationContext;
    
    private final boolean skipAll;
    
    private long rowNumber;
    
    /**
     * 由 {@code skipOffset()} 初始化 {@code skipAll}.
     *
     * @param mergedResult 归并后的结果游标
     * @param paginationContext 分页上下文
     * @throws SQLException 处理过程中抛出此异常
     */
    public TopAndRowNumberDecoratorMergedResult(final MergedResult mergedResult, final PaginationContext paginationContext) throws SQLException {
        super(mergedResult);
        this.paginationContext = paginationContext;
        skipAll = skipOffset();
    }
    
    private boolean skipOffset() throws SQLException {
        long end = paginationContext.getActualOffset();
        for (long count = 0L; count < end; count++) {
            if (!getMergedResult().next()) {
                return true;
            }
        }
        rowNumber = end + 1L;
        return false;
    }
    
    /**
     * 满足 {@code skipAll}时返回 {@code false}.
     *
     * @see DecoratorMergedResult#next
     */
    @Override
    public boolean next() throws SQLException {
        if (skipAll) {
            return false;
        }
        if (!paginationContext.getActualRowCount().isPresent()) {
            return getMergedResult().next();
        }
        return rowNumber++ <= paginationContext.getActualRowCount().get() && getMergedResult().next();
    }
}
