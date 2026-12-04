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

package org.apache.shardingsphere.encrypt.rewrite.token.generator.projection;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.ddl.AlterViewStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.ddl.CreateViewStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContext;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.CollectionSQLTokenGenerator;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.aware.PreviousSQLTokensAware;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * 识别 {@code EncryptSelectProjection} 对应的改写位置，向 SQL 改写上下文提供替换或插入所需的标记。可在 {@link org.apache.shardingsphere.encrypt.rewrite.token.EncryptTokenGenerateBuilder#getSQLTokenGenerators}
 * 查看构造位置。
 * Select projection token generator for encrypt.
 */
@HighFrequencyInvocation
@RequiredArgsConstructor
@Setter
public final class EncryptSelectProjectionTokenGenerator implements CollectionSQLTokenGenerator<SQLStatementContext>, PreviousSQLTokensAware {
    
    private final EncryptRule rule;
    
    private List<SQLToken> previousSQLTokens;
    
    private final DatabaseIdentifierContext identifierContext;
    
    /**
     * 判定当前语句片段是否需要生成本类负责的改写标记.
     *
     * @see org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.SQLTokenGenerator#isGenerateSQLToken
     */
    @Override
    public boolean isGenerateSQLToken(final SQLStatementContext sqlStatementContext) {
        return extractSelectStatementContext(sqlStatementContext).map(each -> !each.getTablesContext().getSimpleTables().isEmpty()).orElse(false);
    }
    
    /**
     * 此方法实现 {@link CollectionSQLTokenGenerator#generateSQLTokens} 定义的契约.
     */
    @Override
    public Collection<SQLToken> generateSQLTokens(final SQLStatementContext sqlStatementContext) {
        return extractSelectStatementContext(sqlStatementContext)
                .map(each -> new EncryptProjectionTokenGenerator(previousSQLTokens, each.getSqlStatement().getDatabaseType(), rule, identifierContext).generateSQLTokens(each))
                .orElse(Collections.emptyList());
    }
    
    /**
     * 提取查询语句上下文.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<SelectStatementContext> extractSelectStatementContext(final SQLStatementContext sqlStatementContext) {
        if (sqlStatementContext instanceof SelectStatementContext) {
            return Optional.of((SelectStatementContext) sqlStatementContext);
        }
        if (sqlStatementContext instanceof CreateViewStatementContext) {
            return Optional.of(((CreateViewStatementContext) sqlStatementContext).getSelectStatementContext());
        }
        if (sqlStatementContext instanceof AlterViewStatementContext) {
            return ((AlterViewStatementContext) sqlStatementContext).getSelectStatementContext();
        }
        return Optional.empty();
    }
}
