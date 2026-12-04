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

package org.apache.shardingsphere.sharding.rewrite.parameter.impl;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.binder.context.segment.select.pagination.PaginationContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.rewrite.parameter.builder.ParameterBuilder;
import org.apache.shardingsphere.infra.rewrite.parameter.builder.impl.GroupedParameterBuilder;
import org.apache.shardingsphere.infra.rewrite.parameter.builder.impl.StandardParameterBuilder;
import org.apache.shardingsphere.infra.rewrite.parameter.rewriter.ParameterRewriter;
import org.apache.shardingsphere.infra.route.context.RouteContext;

import java.util.List;

/**
 * 专门处理参数化分页。跨目标时调整物理查询的偏移和行数，以便结果汇总后再按原始页窗口截取。
 * Sharding pagination parameter rewriter.
 */
@RequiredArgsConstructor
public final class ShardingPaginationParameterRewriter implements ParameterRewriter {
    
    /** 本次请求的路由映射.  */
    private final RouteContext routeContext;
    
    /**
     * 限定为有分页的 SELECT 且路由跨越多个目标.单路由可以沿用原窗口.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @return 布尔值
     * @see ParameterRewriter#isNeedRewrite
     */
    @Override
    public boolean isNeedRewrite(final SQLStatementContext sqlStatementContext) {
        return sqlStatementContext instanceof SelectStatementContext && ((SelectStatementContext) sqlStatementContext).getPaginationContext().isHasPagination() && !routeContext.isSingleRouting();
    }
    
    /**
     * 把占位符形式的 offset 和 rowCount 写入参数构建器.位置来自绑定后的分页上下文，字面量改写另由 token 路径负责.
     *
     * @param paramBuilder 保存参数改写结果的构建器
     * @param sqlStatementContext 已绑定的语句上下文
     * @param params 当前调用的参数列表
     * @see ParameterRewriter#rewrite
     */
    @Override
    public void rewrite(final ParameterBuilder paramBuilder, final SQLStatementContext sqlStatementContext, final List<Object> params) {
        PaginationContext pagination = ((SelectStatementContext) sqlStatementContext).getPaginationContext();
        pagination.getOffsetParameterIndex().ifPresent(optional -> rewriteOffset(pagination, optional, paramBuilder));
        pagination.getRowCountParameterIndex().ifPresent(optional -> rewriteRowCount(pagination, optional, paramBuilder, sqlStatementContext));
    }
    
    private void rewriteOffset(final PaginationContext pagination, final int offsetParamIndex, final ParameterBuilder paramBuilder) {
        if (paramBuilder instanceof StandardParameterBuilder) {
            ((StandardParameterBuilder) paramBuilder).addReplacedParameters(offsetParamIndex, pagination.getRevisedOffset());
            return;
        }
        rewriteOffset(pagination, offsetParamIndex, (GroupedParameterBuilder) paramBuilder);
    }
    
    private void rewriteOffset(final PaginationContext pagination, final int offsetParamIndex, final GroupedParameterBuilder paramBuilder) {
        if (paramBuilder.isContainsGroupedParams()) {
            paramBuilder.getAfterGenericParameterBuilder().addReplacedParameters(offsetParamIndex - paramBuilder.getAfterGenericParameterOffset(), pagination.getRevisedOffset());
        } else {
            paramBuilder.getBeforeGenericParameterBuilder().addReplacedParameters(offsetParamIndex, pagination.getRevisedOffset());
        }
    }
    
    private void rewriteRowCount(final PaginationContext pagination, final int rowCountParamIndex, final ParameterBuilder paramBuilder, final SQLStatementContext sqlStatementContext) {
        if (paramBuilder instanceof StandardParameterBuilder) {
            ((StandardParameterBuilder) paramBuilder).addReplacedParameters(rowCountParamIndex, pagination.getRevisedRowCount((SelectStatementContext) sqlStatementContext));
            return;
        }
        rewriteRowCount(pagination, rowCountParamIndex, (GroupedParameterBuilder) paramBuilder, (SelectStatementContext) sqlStatementContext);
    }
    
    private static void rewriteRowCount(final PaginationContext pagination, final int rowCountParamIndex, final GroupedParameterBuilder paramBuilder,
                                        final SelectStatementContext sqlStatementContext) {
        if (paramBuilder.isContainsGroupedParams()) {
            paramBuilder.getAfterGenericParameterBuilder().addReplacedParameters(rowCountParamIndex - paramBuilder.getAfterGenericParameterOffset(),
                    pagination.getRevisedRowCount(sqlStatementContext));
        } else {
            paramBuilder.getBeforeGenericParameterBuilder().addReplacedParameters(rowCountParamIndex, pagination.getRevisedRowCount(sqlStatementContext));
        }
    }
}
