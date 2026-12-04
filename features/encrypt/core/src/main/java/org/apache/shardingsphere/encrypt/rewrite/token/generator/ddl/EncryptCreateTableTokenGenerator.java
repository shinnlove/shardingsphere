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

package org.apache.shardingsphere.encrypt.rewrite.token.generator.ddl;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.encrypt.constant.EncryptColumnDataType;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.encrypt.rule.column.EncryptColumn;
import org.apache.shardingsphere.encrypt.rule.table.EncryptTable;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.CommonSQLStatementContext;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.CollectionSQLTokenGenerator;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic.ColumnDefinitionToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic.SubstituteColumnDefinitionToken;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.ColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table.CreateTableStatement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * 识别 {@code EncryptCreateTable} 对应的改写位置，向 SQL 改写上下文提供替换或插入所需的标记。可在 {@link org.apache.shardingsphere.encrypt.rewrite.token.EncryptTokenGenerateBuilder#getSQLTokenGenerators} 查看构造位置。
 * Create table token generator for encrypt.
 */
@RequiredArgsConstructor
public final class EncryptCreateTableTokenGenerator implements CollectionSQLTokenGenerator<CommonSQLStatementContext> {
    
    private final EncryptRule rule;
    
    /**
     * 判定当前语句片段是否需要生成本类负责的改写标记.
     *
     * @see org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.SQLTokenGenerator#isGenerateSQLToken
     */
    @Override
    public boolean isGenerateSQLToken(final SQLStatementContext sqlStatementContext) {
        return sqlStatementContext.getSqlStatement() instanceof CreateTableStatement && !((CreateTableStatement) sqlStatementContext.getSqlStatement()).getColumnDefinitions().isEmpty();
    }
    
    /**
     * 此方法实现 {@link CollectionSQLTokenGenerator#generateSQLTokens} 定义的契约.
     */
    @Override
    public Collection<SQLToken> generateSQLTokens(final CommonSQLStatementContext sqlStatementContext) {
        CreateTableStatement sqlStatement = (CreateTableStatement) sqlStatementContext.getSqlStatement();
        List<ColumnDefinitionSegment> columns = new ArrayList<>(sqlStatement.getColumnDefinitions());
        EncryptTable encryptTable = rule.getEncryptTable(sqlStatement.getTable().getTableName().getIdentifier().getValue());
        Collection<SQLToken> result = new LinkedList<>();
        for (int index = 0; index < columns.size(); index++) {
            getSubstituteColumnToken(encryptTable, columns, index).ifPresent(result::add);
        }
        return result;
    }
    
    /**
     * 满足 {@code !encryptTable.isEncryptColumn(columnName)}时返回 {@code Optional.empty()}.
     *
     * @param encryptTable 加密表
     * @param columns 列集合
     * @param index 下标
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<SQLToken> getSubstituteColumnToken(final EncryptTable encryptTable, final List<ColumnDefinitionSegment> columns, final int index) {
        ColumnDefinitionSegment column = columns.get(index);
        String columnName = column.getColumnName().getIdentifier().getValue();
        if (!encryptTable.isEncryptColumn(columnName)) {
            return Optional.empty();
        }
        boolean lastColumn = columns.size() - 1 == index;
        int columnStopIndex = lastColumn ? column.getStopIndex() : columns.get(index + 1).getStartIndex() - 1;
        return Optional.of(new SubstituteColumnDefinitionToken(column.getStartIndex(), columnStopIndex, lastColumn,
                createColumnDefinitionTokens(encryptTable.getEncryptColumn(columnName), column)));
    }
    
    /**
     * 上层入口见 {@link #getSubstituteColumnToken}.
     *
     * @param encryptColumn 加密列
     * @param column 列
     * @return 结果
     */
    private Collection<SQLToken> createColumnDefinitionTokens(final EncryptColumn encryptColumn, final ColumnDefinitionSegment column) {
        Collection<SQLToken> result = new LinkedList<>();
        String cipherDataType = EncryptColumnDataType.DEFAULT_DATA_TYPE;
        result.add(createColumnDefinitionToken(encryptColumn.getCipher().getName(), cipherDataType, column.getStartIndex()));
        encryptColumn.getAssistedQuery().ifPresent(item -> {
            String dataType = EncryptColumnDataType.DEFAULT_DATA_TYPE;
            result.add(createColumnDefinitionToken(item.getName(), dataType, column.getStartIndex()));
        });
        encryptColumn.getLikeQuery().ifPresent(item -> {
            String dataType = EncryptColumnDataType.DEFAULT_DATA_TYPE;
            result.add(createColumnDefinitionToken(item.getName(), dataType, column.getStartIndex()));
        });
        return result;
    }
    
    /**
     * 创建 {@link ColumnDefinitionToken} 作为返回值.
     *
     * @param columnName 列名
     * @param dataType 数据类型
     * @param startIndex 片段起始位置
     * @return {@code ColumnDefinitionToken} 类型的结果
     */
    private ColumnDefinitionToken createColumnDefinitionToken(final String columnName, final String dataType, final int startIndex) {
        return new ColumnDefinitionToken(columnName, dataType, startIndex);
    }
}
