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

package org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.builder;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.SQLTokenGenerator;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.generic.RemoveTokenGenerator;

import java.util.Collection;
import java.util.LinkedList;

/**
 * 由 {@link org.apache.shardingsphere.infra.rewrite.SQLRewriteEntry#createSQLRewriteContext} 构造。调用方可通过 {@link SQLTokenGeneratorBuilder} 的契约使用该实现。
 * Default SQL token generator builder.
 */
@RequiredArgsConstructor
public final class DefaultTokenGeneratorBuilder implements SQLTokenGeneratorBuilder {
    
    /** 已绑定的语句上下文.  */
    private final SQLStatementContext sqlStatementContext;
    
    /**
     * 处理 {@code getSQLTokenGenerators} 时使用 {@link RemoveTokenGenerator}.
     *
     * @see SQLTokenGeneratorBuilder#getSQLTokenGenerators
     */
    @Override
    public Collection<SQLTokenGenerator> getSQLTokenGenerators() {
        Collection<SQLTokenGenerator> result = new LinkedList<>();
        addSQLTokenGenerator(result, new RemoveTokenGenerator());
        return result;
    }
    
    /**
     * 添加改写标记生成器.
     *
     * @param sqlTokenGenerators sql token generators
     * @param toBeAddedSQLTokenGenerator to be added SQL token generator
     */
    private void addSQLTokenGenerator(final Collection<SQLTokenGenerator> sqlTokenGenerators, final SQLTokenGenerator toBeAddedSQLTokenGenerator) {
        if (toBeAddedSQLTokenGenerator.isGenerateSQLToken(sqlStatementContext)) {
            sqlTokenGenerators.add(toBeAddedSQLTokenGenerator);
        }
    }
}
