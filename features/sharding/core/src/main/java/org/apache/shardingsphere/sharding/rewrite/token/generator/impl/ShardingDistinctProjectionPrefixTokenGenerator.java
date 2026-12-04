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

package org.apache.shardingsphere.sharding.rewrite.token.generator.impl;

import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.OptionalSQLTokenGenerator;
import org.apache.shardingsphere.sharding.rewrite.token.generator.IgnoreForSingleRoute;
import org.apache.shardingsphere.sharding.rewrite.token.pojo.DistinctProjectionPrefixToken;

/**
 * 识别 {@code ShardingDistinctProjectionPrefix} 对应的改写位置，向 SQL 改写上下文提供替换或插入所需的标记。可在
 * {@link org.apache.shardingsphere.sharding.rewrite.token.ShardingTokenGenerateBuilder#getSQLTokenGenerators} 查看构造位置。
 * Sharding distinct projection prefix token generator.
 */
@HighFrequencyInvocation
public final class ShardingDistinctProjectionPrefixTokenGenerator implements OptionalSQLTokenGenerator<SelectStatementContext>, IgnoreForSingleRoute {
    
    /**
     * 判定当前语句片段是否需要生成本类负责的改写标记.
     *
     * @see org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.SQLTokenGenerator#isGenerateSQLToken
     */
    @Override
    public boolean isGenerateSQLToken(final SQLStatementContext sqlStatementContext) {
        return sqlStatementContext instanceof SelectStatementContext && !((SelectStatementContext) sqlStatementContext).getProjectionsContext().getAggregationDistinctProjections().isEmpty();
    }
    
    /**
     * 创建 {@link DistinctProjectionPrefixToken} 作为返回值.
     *
     * @see OptionalSQLTokenGenerator#generateSQLToken
     */
    @Override
    public DistinctProjectionPrefixToken generateSQLToken(final SelectStatementContext selectStatementContext) {
        return new DistinctProjectionPrefixToken(selectStatementContext.getProjectionsContext().getStartIndex());
    }
}
