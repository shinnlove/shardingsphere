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
 * 在底层归并游标上跳过逻辑偏移，随后限制向上游返回的行数。底层各分片可以为此预读更大的候选窗口。
 * Decorator merged result for limit pagination.
 */
public final class LimitDecoratorMergedResult extends DecoratorMergedResult {
    
    private final PaginationContext paginationContext;
    
    /** 底层游标跳过偏移后是否已耗尽.  */
    private final boolean skipAll;
    
    /** 当前游标行号.  */
    private int rowNumber;
    
    /**
     * 由 {@code skipOffset()} 初始化 {@code skipAll}.
     *
     * @param mergedResult 归并后的结果游标
     * @param paginationContext 分页上下文
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
     */
    public LimitDecoratorMergedResult(final MergedResult mergedResult, final PaginationContext paginationContext) throws SQLException {
        super(mergedResult);
        this.paginationContext = paginationContext;
        skipAll = skipOffset();
    }
    
    /**
     * 在已归并的全局游标上向前跳过 offset 行。若提前耗尽就通知调用方标记无数据，正常跳过后将窗口内的行计数归零.
     *
     * @return 尚未跳足 offset 就读到末尾时为 true
     * @throws SQLException 推进底层归并游标时数据库读取失败
     */
    private boolean skipOffset() throws SQLException {
        for (int i = 0; i < paginationContext.getActualOffset(); i++) {
            if (!getMergedResult().next()) {
                return true;
            }
        }
        rowNumber = 0;
        return false;
    }
    
    /**
     * 满足 {@code skipAll}时返回 {@code false}.
     *
     * @throws SQLException 底层 JDBC 操作失败或无法完成本次数据库请求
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
        return ++rowNumber <= paginationContext.getActualRowCount().get() && getMergedResult().next();
    }
}
