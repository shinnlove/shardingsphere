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

package org.apache.shardingsphere.encrypt.rewrite.token.generator.insert;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.encrypt.rule.column.EncryptColumn;
import org.apache.shardingsphere.encrypt.rule.table.EncryptTable;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.segment.insert.keygen.GeneratedKeyContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementContext;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.CollectionSQLTokenGenerator;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.aware.PreviousSQLTokensAware;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic.InsertColumnsToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.keygen.pojo.GeneratedKeyInsertColumnToken;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.InsertColumnsSegment;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 识别 {@code EncryptInsertDerivedColumns} 对应的改写位置，向 SQL 改写上下文提供替换或插入所需的标记。可在
 * {@link org.apache.shardingsphere.encrypt.rewrite.token.EncryptTokenGenerateBuilder#getSQLTokenGenerators} 查看构造位置。
 * Insert derived columns token generator for encrypt.
 */
@HighFrequencyInvocation
@RequiredArgsConstructor
@Setter
public final class EncryptInsertDerivedColumnsTokenGenerator implements CollectionSQLTokenGenerator<InsertStatementContext>, PreviousSQLTokensAware {
    
    private final EncryptRule rule;
    
    private List<SQLToken> previousSQLTokens;
    
    /**
     * 判定当前语句片段是否需要生成本类负责的改写标记.
     *
     * @see org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.SQLTokenGenerator#isGenerateSQLToken
     */
    @Override
    public boolean isGenerateSQLToken(final SQLStatementContext sqlStatementContext) {
        return sqlStatementContext instanceof InsertStatementContext && ((InsertStatementContext) sqlStatementContext).containsInsertColumns();
    }
    
    /**
     * 满足 {@code !encryptTable.isPresent()}时返回 {@code Collections.emptyList()}.
     *
     * @see CollectionSQLTokenGenerator#generateSQLTokens
     */
    @Override
    public Collection<SQLToken> generateSQLTokens(final InsertStatementContext insertStatementContext) {
        Optional<EncryptTable> encryptTable = rule.findEncryptTable(insertStatementContext.getSqlStatement().getTable()
                .map(optional -> optional.getTableName().getIdentifier().getValue()).orElse(""));
        if (!encryptTable.isPresent()) {
            return Collections.emptyList();
        }
        QuoteCharacter quoteCharacter = new DatabaseTypeRegistry(insertStatementContext.getSqlStatement().getDatabaseType()).getDialectDatabaseMetaData().getQuoteCharacter();
        Optional<InsertColumnsSegment> insertColumnsSegment = insertStatementContext.getSqlStatement().getInsertColumns();
        int insertColumnsStopIndex = insertColumnsSegment.isPresent() ? insertColumnsSegment.get().getStopIndex() : -1;
        Optional<GeneratedKeyContext> generatedKeyContext = insertStatementContext.getGeneratedKeyContext();
        boolean appendGeneratedKey = generatedKeyContext.isPresent() && generatedKeyContext.get().isGenerated() && !generatedKeyContext.get().getGeneratedValues().isEmpty();
        Collection<SQLToken> result = new LinkedList<>();
        for (ColumnSegment each : insertStatementContext.getSqlStatement().getColumns()) {
            List<String> derivedColumnNames = getDerivedColumnNames(encryptTable.get(), each);
            if (!derivedColumnNames.isEmpty()) {
                if (appendGeneratedKey && each.getStopIndex() + 1 == insertColumnsStopIndex) {
                    result.add(mergeGeneratedKeyColumn(each.getStopIndex() + 1, derivedColumnNames, quoteCharacter, generatedKeyContext.get().getColumnName()));
                } else {
                    result.add(new InsertColumnsToken(each.getStopIndex() + 1, derivedColumnNames, quoteCharacter));
                }
            }
        }
        return result;
    }
    
    /**
     * 满足 {@code !encryptTable.isEncryptColumn(columnName)}时返回 {@code Collections.emptyList()}.
     *
     * @param encryptTable 加密表
     * @param columnSegment 列片段
     * @return 结果
     */
    private List<String> getDerivedColumnNames(final EncryptTable encryptTable, final ColumnSegment columnSegment) {
        String columnName = columnSegment.getIdentifier().getValue();
        if (!encryptTable.isEncryptColumn(columnName)) {
            return Collections.emptyList();
        }
        List<String> result = new LinkedList<>();
        EncryptColumn encryptColumn = encryptTable.getEncryptColumn(columnName);
        encryptColumn.getAssistedQuery().ifPresent(optional -> result.add(optional.getName()));
        encryptColumn.getLikeQuery().ifPresent(optional -> result.add(optional.getName()));
        return result;
    }
    
    /**
     * 合并生成的键列.
     *
     * @param startIndex 片段起始位置
     * @param derivedColumnNames derived column names
     * @param quoteCharacter quote character
     * @param generatedKeyColumnName 生成的键列名
     * @return {@code InsertColumnsToken} 类型的结果
     */
    private InsertColumnsToken mergeGeneratedKeyColumn(final int startIndex, final List<String> derivedColumnNames, final QuoteCharacter quoteCharacter, final String generatedKeyColumnName) {
        Iterator<SQLToken> iterator = previousSQLTokens.iterator();
        SQLToken currentToken = iterator.next();
        while (!(currentToken instanceof GeneratedKeyInsertColumnToken)) {
            currentToken = iterator.next();
        }
        iterator.remove();
        derivedColumnNames.replaceAll(quoteCharacter::wrap);
        derivedColumnNames.add(generatedKeyColumnName);
        return new InsertColumnsToken(startIndex, derivedColumnNames);
    }
}
