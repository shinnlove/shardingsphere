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

package org.apache.shardingsphere.infra.rewrite.sql.impl;

import lombok.RequiredArgsConstructor;
import org.apache.shardingsphere.infra.rewrite.sql.SQLBuilder;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Attachable;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Substitutable;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic.SubstitutableColumnNameToken;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * SQL 改写中的{@code AbstractSQLBuilder}，保存SQL、{@code sqlTokens}。
 * Abstract SQL builder.
 */
@RequiredArgsConstructor
public abstract class AbstractSQLBuilder implements SQLBuilder {
    
    private final String sql;
    
    private final List<SQLToken> sqlTokens;
    
    /**
     * {@code sqlTokens}为空时返回 {@code sql}.
     *
     * @see SQLBuilder#toSQL
     */
    @Override
    public final String toSQL() {
        if (sqlTokens.isEmpty()) {
            return sql;
        }
        Collections.sort(sqlTokens);
        StringBuilder result = new StringBuilder(sql.length());
        result.append(sql, 0, sqlTokens.get(0).getStartIndex());
        Optional<SQLToken> previousToken = Optional.empty();
        for (int i = 0; i < sqlTokens.size(); i++) {
            SQLToken each = sqlTokens.get(i);
            boolean tableShorthand = each instanceof SubstitutableColumnNameToken && ((SubstitutableColumnNameToken) each).isTableShorthand();
            int previousStopIndex = previousToken.map(SQLToken::getStopIndex).orElse(tableShorthand ? -1 : 0);
            if (isContainsAttachableToken(each, previousToken.orElse(null)) || each.getStartIndex() > previousStopIndex) {
                appendRewriteSQL(each, result, i, tableShorthand);
                previousToken = Optional.of(each);
            }
        }
        return result.toString();
    }
    
    /**
     * 最终按 {@code sqlToken instanceof Attachable || previousToken instanceof Attachable} 判断.
     *
     * @param sqlToken SQL改写标记
     * @param previousToken previous token
     * @return 条件满足时返回 true
     */
    private boolean isContainsAttachableToken(final SQLToken sqlToken, final SQLToken previousToken) {
        return sqlToken instanceof Attachable || previousToken instanceof Attachable;
    }
    
    /**
     * 上层入口见 {@link #toSQL}.
     *
     * @param sqlToken SQL改写标记
     * @param builder 构建器
     * @param currentSQLTokenIndex 当前改写标记索引
     * @param tableShorthand table shorthand
     */
    private void appendRewriteSQL(final SQLToken sqlToken, final StringBuilder builder, final int currentSQLTokenIndex, final boolean tableShorthand) {
        if (tableShorthand) {
            builder.append("SELECT ").append(getSQLTokenText(sqlToken)).append(" FROM");
        } else {
            builder.append(getSQLTokenText(sqlToken));
        }
        builder.append(getConjunctionText(sqlTokens, sql.length(), currentSQLTokenIndex));
    }
    
    /**
     * 取得改写标记文本.
     *
     * @param sqlToken SQL改写标记
     * @return 改写标记文本
     */
    protected abstract String getSQLTokenText(SQLToken sqlToken);
    
    /**
     * 为 {@link #appendRewriteSQL} 计算所需结果，返回路径使用 {@code sql.substring(startIndex, stopIndex)}.
     *
     * @param sqlTokens sql tokens
     * @param sqlLength SQL长度
     * @param currentSQLTokenIndex 当前改写标记索引
     * @return {@code String} 类型的结果
     */
    private String getConjunctionText(final List<SQLToken> sqlTokens, final int sqlLength, final int currentSQLTokenIndex) {
        SQLToken sqlToken = sqlTokens.get(currentSQLTokenIndex);
        int startIndex = getStartIndex(sqlToken, sqlLength);
        int stopIndex = getStopIndex(sqlTokens, sqlLength, startIndex, currentSQLTokenIndex);
        return sql.substring(startIndex, stopIndex);
    }
    
    /**
     * 取得片段起始位置.
     *
     * @param sqlToken SQL改写标记
     * @param sqlLength SQL长度
     * @return 片段起始位置
     */
    private int getStartIndex(final SQLToken sqlToken, final int sqlLength) {
        int startIndex = sqlToken instanceof Substitutable ? ((Substitutable) sqlToken).getStopIndex() + 1 : sqlToken.getStartIndex();
        return Math.min(startIndex, sqlLength);
    }
    
    /**
     * 取得片段结束位置.
     *
     * @param sqlTokens sql tokens
     * @param sqlLength SQL长度
     * @param startIndex 片段起始位置
     * @param currentSQLTokenIndex 当前改写标记索引
     * @return 片段结束位置
     */
    private int getStopIndex(final List<SQLToken> sqlTokens, final int sqlLength, final int startIndex, final int currentSQLTokenIndex) {
        Optional<SQLToken> nextSQLToken = getNextSQLToken(sqlTokens, currentSQLTokenIndex);
        if (!nextSQLToken.isPresent()) {
            return sqlLength;
        }
        int stopIndex = nextSQLToken.get().getStartIndex();
        return startIndex <= stopIndex ? stopIndex : getStopIndex(sqlTokens, sqlLength, startIndex, currentSQLTokenIndex + 1);
    }
    
    private Optional<SQLToken> getNextSQLToken(final List<SQLToken> sqlTokens, final int currentSQLTokenIndex) {
        return sqlTokens.size() - 1 == currentSQLTokenIndex ? Optional.empty() : Optional.ofNullable(sqlTokens.get(currentSQLTokenIndex + 1));
    }
}
