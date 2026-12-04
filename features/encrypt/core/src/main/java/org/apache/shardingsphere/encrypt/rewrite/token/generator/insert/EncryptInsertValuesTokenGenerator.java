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

import com.google.common.base.Preconditions;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.shardingsphere.encrypt.rewrite.token.pojo.EncryptInsertAttachableColumnToken;
import org.apache.shardingsphere.encrypt.rewrite.token.pojo.EncryptInsertColumnToken;
import org.apache.shardingsphere.encrypt.rewrite.token.pojo.EncryptInsertSubstitutableColumnToken;
import org.apache.shardingsphere.encrypt.rewrite.token.pojo.EncryptInsertValuesToken;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.encrypt.rule.column.EncryptColumn;
import org.apache.shardingsphere.encrypt.rule.column.item.AssistedQueryColumnItem;
import org.apache.shardingsphere.encrypt.rule.column.item.LikeQueryColumnItem;
import org.apache.shardingsphere.encrypt.rule.table.EncryptTable;
import org.apache.shardingsphere.infra.binder.context.segment.insert.values.InsertValueContext;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.InsertStatementContext;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.rewrite.context.SQLRewriteContext;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.OptionalSQLTokenGenerator;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.aware.PreviousSQLTokensAware;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Attachable;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Substitutable;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic.InsertValue;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic.InsertValuesToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic.UseDefaultInsertColumnsToken;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.assignment.InsertValuesSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.complex.CommonExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.LiteralExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.simple.ParameterMarkerExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 识别 {@code EncryptInsertValues} 对应的改写位置，向 SQL 改写上下文提供替换或插入所需的标记。可在 {@link org.apache.shardingsphere.encrypt.rewrite.token.EncryptTokenGenerateBuilder#getSQLTokenGenerators} 查看构造位置
 * 。
 * Insert values token generator for encrypt.
 */
@RequiredArgsConstructor
@Setter
public final class EncryptInsertValuesTokenGenerator implements OptionalSQLTokenGenerator<InsertStatementContext>, PreviousSQLTokensAware {
    
    private static final Pattern TEMPORAL_LITERAL_PATTERN = Pattern.compile("^\\s*(?:\\{\\s*)?(?:DATE|TIME|TIMESTAMP)\\s*'([^']*)'\\s*}?\\s*$", Pattern.CASE_INSENSITIVE);
    
    private static final String DEFAULT_EXPRESSION = "DEFAULT";
    
    private final EncryptRule rule;
    
    private final ShardingSphereDatabase database;
    
    private final SQLRewriteContext sqlRewriteContext;
    
    private List<SQLToken> previousSQLTokens;
    
    /**
     * 判定当前语句片段是否需要生成本类负责的改写标记.
     *
     * @see org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.SQLTokenGenerator#isGenerateSQLToken
     */
    @Override
    public boolean isGenerateSQLToken(final SQLStatementContext sqlStatementContext) {
        return sqlStatementContext instanceof InsertStatementContext && !((InsertStatementContext) sqlStatementContext).getSqlStatement().getValues().isEmpty();
    }
    
    /**
     * 生成改写标记.
     *
     * @see OptionalSQLTokenGenerator#generateSQLToken
     */
    @Override
    public InsertValuesToken generateSQLToken(final InsertStatementContext insertStatementContext) {
        Optional<SQLToken> insertValuesToken = findPreviousSQLToken(InsertValuesToken.class);
        if (insertValuesToken.isPresent()) {
            processPreviousSQLToken(insertStatementContext, (InsertValuesToken) insertValuesToken.get());
            return (InsertValuesToken) insertValuesToken.get();
        }
        return generateNewSQLToken(insertStatementContext);
    }
    
    /**
     * 由 {@link #generateSQLToken} 和 {@link #encryptToken} 复用该处理步骤.
     *
     * @param sqlToken SQL改写标记
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<SQLToken> findPreviousSQLToken(final Class<?> sqlToken) {
        for (SQLToken each : previousSQLTokens) {
            if (sqlToken.isAssignableFrom(each.getClass())) {
                return Optional.of(each);
            }
        }
        return Optional.empty();
    }
    
    /**
     * 上层入口见 {@link #generateSQLToken}.
     *
     * @param insertStatementContext 插入语句上下文
     * @param insertValuesToken 插入值集合改写标记
     */
    private void processPreviousSQLToken(final InsertStatementContext insertStatementContext, final InsertValuesToken insertValuesToken) {
        String tableName = insertStatementContext.getSqlStatement().getTable().map(optional -> optional.getTableName().getIdentifier().getValue()).orElse("");
        EncryptTable encryptTable = rule.getEncryptTable(tableName);
        int count = 0;
        String schemaName = insertStatementContext.getTablesContext().getSchemaName().orElseGet(database::getDefaultSchemaName);
        for (InsertValueContext each : insertStatementContext.getInsertValueContexts()) {
            applyInsertColumnTokens(insertValuesToken.getInsertValues().get(count), encryptToken(schemaName, encryptTable, insertStatementContext, each));
            count++;
        }
    }
    
    /**
     * 生成新改写标记.
     *
     * @param insertStatementContext 插入语句上下文
     * @return 结果
     */
    private InsertValuesToken generateNewSQLToken(final InsertStatementContext insertStatementContext) {
        String tableName = insertStatementContext.getSqlStatement().getTable().map(optional -> optional.getTableName().getIdentifier().getValue()).orElse("");
        Collection<InsertValuesSegment> insertValuesSegments = insertStatementContext.getSqlStatement().getValues();
        InsertValuesToken result = new EncryptInsertValuesToken(getStartIndex(insertValuesSegments), getStopIndex(insertValuesSegments));
        EncryptTable encryptTable = rule.getEncryptTable(tableName);
        String schemaName = insertStatementContext.getTablesContext().getSchemaName().orElseGet(database::getDefaultSchemaName);
        for (InsertValueContext each : insertStatementContext.getInsertValueContexts()) {
            InsertValue insertValueToken = new InsertValue(new LinkedList<>(each.getValueExpressions()));
            applyInsertColumnTokens(insertValueToken, encryptToken(schemaName, encryptTable, insertStatementContext, each));
            result.getInsertValues().add(insertValueToken);
        }
        return result;
    }
    
    /**
     * 取得片段起始位置.
     *
     * @param segments 片段集合
     * @return 片段起始位置
     */
    private int getStartIndex(final Collection<InsertValuesSegment> segments) {
        int result = segments.iterator().next().getStartIndex();
        for (InsertValuesSegment each : segments) {
            result = Math.min(result, each.getStartIndex());
        }
        return result;
    }
    
    /**
     * 取得片段结束位置.
     *
     * @param segments 片段集合
     * @return 片段结束位置
     */
    private int getStopIndex(final Collection<InsertValuesSegment> segments) {
        int result = segments.iterator().next().getStopIndex();
        for (InsertValuesSegment each : segments) {
            result = Math.max(result, each.getStopIndex());
        }
        return result;
    }
    
    private Collection<EncryptInsertColumnToken> encryptToken(final String schemaName, final EncryptTable encryptTable,
                                                              final InsertStatementContext insertStatementContext, final InsertValueContext insertValueContext) {
        Collection<EncryptInsertColumnToken> result = new LinkedList<>();
        String tableName = encryptTable.getTable();
        Optional<SQLToken> useDefaultInsertColumnsToken = findPreviousSQLToken(UseDefaultInsertColumnsToken.class);
        Iterator<String> descendingColumnNames = insertStatementContext.getDescendingColumnNames();
        while (descendingColumnNames.hasNext()) {
            String columnName = descendingColumnNames.next();
            if (!encryptTable.isEncryptColumn(columnName)) {
                continue;
            }
            EncryptColumn encryptColumn = rule.getEncryptTable(tableName).getEncryptColumn(columnName);
            int columnIndex = useDefaultInsertColumnsToken
                    .map(optional -> ((UseDefaultInsertColumnsToken) optional).getColumns().indexOf(columnName)).orElseGet(() -> insertStatementContext.getColumnNames().indexOf(columnName));
            Object literalValue = insertValueContext.getLiteralValue(columnIndex).orElse(null);
            ExpressionSegment valueExpression = insertValueContext.getValueExpressions().get(columnIndex);
            int parameterIndexCount = getParameterIndexCount(insertValueContext.getValueExpressions());
            generateCipherColumnToken(schemaName, tableName, encryptColumn, valueExpression, columnIndex, literalValue).ifPresent(result::add);
            if (encryptColumn.getAssistedQuery().isPresent()) {
                addAssistedQueryColumn(schemaName, tableName, encryptColumn, valueExpression, columnIndex, literalValue, parameterIndexCount).ifPresent(result::add);
            }
            if (encryptColumn.getLikeQuery().isPresent()) {
                addLikeQueryColumn(schemaName, tableName, encryptColumn, valueExpression, columnIndex, literalValue, parameterIndexCount).ifPresent(result::add);
            }
        }
        return result;
    }
    
    private void applyInsertColumnTokens(final InsertValue insertValueToken, final Collection<EncryptInsertColumnToken> insertColumnTokens) {
        for (EncryptInsertColumnToken each : insertColumnTokens) {
            if (each instanceof Substitutable) {
                insertValueToken.putSubstitutedSQLToken(each.getColumnIndex(), each);
                continue;
            }
            if (each instanceof Attachable) {
                insertValueToken.addAddedSQLToken(each.getColumnIndex(), each);
            }
        }
    }
    
    /**
     * 处理 {@code generateCipherColumnToken} 时使用 {@link EncryptInsertSubstitutableColumnToken}、{@link LiteralExpressionSegment}.
     *
     * @param schemaName Schema 名称
     * @param tableName 表名
     * @param encryptColumn 加密列
     * @param valueExpression 值表达式
     * @param columnIndex 列下标
     * @param originalValue 原始值
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<EncryptInsertColumnToken> generateCipherColumnToken(final String schemaName, final String tableName, final EncryptColumn encryptColumn,
                                                                         final ExpressionSegment valueExpression, final int columnIndex, final Object originalValue) {
        if (isDefaultExpression(valueExpression)) {
            return Optional.of(new EncryptInsertSubstitutableColumnToken(columnIndex, createDefaultExpression(valueExpression)));
        }
        if (isLiteralExpression(valueExpression)) {
            return Optional.of(new EncryptInsertSubstitutableColumnToken(columnIndex, new LiteralExpressionSegment(
                    valueExpression.getStartIndex(), valueExpression.getStopIndex(),
                    encryptColumn.getCipher().encrypt(database.getName(), schemaName, tableName, encryptColumn.getName(), originalValue))));
        }
        if (valueExpression instanceof ColumnSegment) {
            return Optional.of(new EncryptInsertSubstitutableColumnToken(columnIndex, createColumnSegment((ColumnSegment) valueExpression, encryptColumn.getCipher().getName())));
        }
        return Optional.empty();
    }
    
    /**
     * 取得原始SQL表达式文本.
     *
     * @param valueExpression 值表达式
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<String> getOriginalSQLExpressionText(final ExpressionSegment valueExpression) {
        if (null == sqlRewriteContext || valueExpression.getStartIndex() < 0 || valueExpression.getStopIndex() >= sqlRewriteContext.getSql().length()) {
            return Optional.empty();
        }
        return Optional.of(sqlRewriteContext.getSql().substring(valueExpression.getStartIndex(), valueExpression.getStopIndex() + 1));
    }
    
    /**
     * 上层入口见 {@link #encryptToken}.
     *
     * @param schemaName Schema 名称
     * @param tableName 表名
     * @param encryptColumn 加密列
     * @param valueExpression 值表达式
     * @param columnIndex 列下标
     * @param originalValue 原始值
     * @param parameterIndexCount 参数位置数量
     * @return 本次调用返回的 {@code Optional<EncryptInsertColumnToken>}
     */
    private Optional<EncryptInsertColumnToken> addAssistedQueryColumn(final String schemaName, final String tableName, final EncryptColumn encryptColumn,
                                                                      final ExpressionSegment valueExpression, final int columnIndex, final Object originalValue, final int parameterIndexCount) {
        Optional<AssistedQueryColumnItem> assistedQueryColumnItem = encryptColumn.getAssistedQuery();
        Preconditions.checkState(assistedQueryColumnItem.isPresent());
        Object derivedValue = assistedQueryColumnItem.get().encrypt(database.getName(), schemaName, tableName, encryptColumn.getName(), originalValue);
        return addDerivedColumn(valueExpression, columnIndex, derivedValue, assistedQueryColumnItem.get().getName(), parameterIndexCount);
    }
    
    /**
     * 上层入口见 {@link #encryptToken}.
     *
     * @param schemaName Schema 名称
     * @param tableName 表名
     * @param encryptColumn 加密列
     * @param valueExpression 值表达式
     * @param columnIndex 列下标
     * @param originalValue 原始值
     * @param parameterIndexCount 参数位置数量
     * @return 本次调用返回的 {@code Optional<EncryptInsertColumnToken>}
     */
    private Optional<EncryptInsertColumnToken> addLikeQueryColumn(final String schemaName, final String tableName, final EncryptColumn encryptColumn,
                                                                  final ExpressionSegment valueExpression, final int columnIndex, final Object originalValue, final int parameterIndexCount) {
        Optional<LikeQueryColumnItem> likeQueryColumnItem = encryptColumn.getLikeQuery();
        Preconditions.checkState(likeQueryColumnItem.isPresent());
        Object derivedValue = likeQueryColumnItem.get().encrypt(database.getName(), schemaName, tableName, encryptColumn.getName(), originalValue);
        return addDerivedColumn(valueExpression, columnIndex, derivedValue, likeQueryColumnItem.get().getName(), parameterIndexCount);
    }
    
    /**
     * 处理 {@code addDerivedColumn} 时使用 {@link EncryptInsertAttachableColumnToken}、{@link LiteralExpressionSegment}.
     *
     * @param valueExpression 值表达式
     * @param columnIndex 列下标
     * @param derivedValue derived value
     * @param derivedColumnName derived column name
     * @param parameterIndexCount 参数位置数量
     * @return 附加到派生列的改写标记。字面量、占位符和列引用分别构造表达式，其他输入沿用原表达式
     */
    private Optional<EncryptInsertColumnToken> addDerivedColumn(final ExpressionSegment valueExpression, final int columnIndex, final Object derivedValue,
                                                                final String derivedColumnName, final int parameterIndexCount) {
        if (valueExpression instanceof LiteralExpressionSegment) {
            return Optional.of(new EncryptInsertAttachableColumnToken(columnIndex, new LiteralExpressionSegment(0, 0, derivedValue)));
        }
        if (valueExpression instanceof ParameterMarkerExpressionSegment) {
            return Optional.of(new EncryptInsertAttachableColumnToken(columnIndex, new ParameterMarkerExpressionSegment(0, 0, parameterIndexCount)));
        }
        if (valueExpression instanceof ColumnSegment) {
            return Optional.of(new EncryptInsertAttachableColumnToken(columnIndex, createColumnSegment((ColumnSegment) valueExpression, derivedColumnName)));
        }
        return Optional.of(new EncryptInsertAttachableColumnToken(columnIndex, valueExpression));
    }
    
    /**
     * 判断默认表达式条件是否成立.
     *
     * @param valueExpression 值表达式
     * @return 条件满足时返回 true
     */
    private boolean isDefaultExpression(final ExpressionSegment valueExpression) {
        return null != valueExpression.getText() && DEFAULT_EXPRESSION.equalsIgnoreCase(valueExpression.getText().trim());
    }
    
    /**
     * 创建 {@link CommonExpressionSegment} 作为返回值.
     *
     * @param valueExpression 值表达式
     * @return {@code ExpressionSegment} 类型的结果
     */
    private ExpressionSegment createDefaultExpression(final ExpressionSegment valueExpression) {
        return new CommonExpressionSegment(valueExpression.getStartIndex(), valueExpression.getStopIndex(), DEFAULT_EXPRESSION, Collections.emptyList());
    }
    
    /**
     * 以 {@code valueExpression instanceof LiteralExpressionSegment || isTemporalLiteral(valueExpression)} 的结果判断当前条件.
     *
     * @param valueExpression 值表达式
     * @return 条件满足时返回 true
     */
    private boolean isLiteralExpression(final ExpressionSegment valueExpression) {
        return valueExpression instanceof LiteralExpressionSegment || isTemporalLiteral(valueExpression);
    }
    
    /**
     * 最终按 {@code getTemporalLiteralValue(valueExpression).isPresent()} 判断.
     *
     * @param valueExpression 值表达式
     * @return 条件满足时返回 true
     */
    private boolean isTemporalLiteral(final ExpressionSegment valueExpression) {
        return getTemporalLiteralValue(valueExpression).isPresent();
    }
    
    /**
     * 返回值取自 {@code flatMap} 的调用结果，类型为 {@code Optional<String>}.
     *
     * @param valueExpression 值表达式
     * @return 本次调用返回的 {@code Optional<String>}
     */
    private Optional<String> getTemporalLiteralValue(final ExpressionSegment valueExpression) {
        return getTemporalLiteralExpressionText(valueExpression).flatMap(this::getTemporalLiteralValue);
    }
    
    /**
     * {@code expressionText}为空时返回 {@code Optional.empty()}.
     *
     * @param expressionText 表达式文本
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<String> getTemporalLiteralValue(final String expressionText) {
        if (null == expressionText) {
            return Optional.empty();
        }
        Matcher matcher = TEMPORAL_LITERAL_PATTERN.matcher(expressionText);
        return matcher.matches() ? Optional.of(matcher.group(1)) : Optional.empty();
    }
    
    private Optional<String> getTemporalLiteralExpressionText(final ExpressionSegment valueExpression) {
        if (getTemporalLiteralValue(valueExpression.getText()).isPresent()) {
            return Optional.of(valueExpression.getText());
        }
        return getOriginalSQLExpressionText(valueExpression).filter(optional -> getTemporalLiteralValue(optional).isPresent());
    }
    
    /**
     * 取得参数位置数量.
     *
     * @param expressionSegments 表达式片段集合
     * @return 参数位置数量
     */
    private int getParameterIndexCount(final Collection<ExpressionSegment> expressionSegments) {
        int result = 0;
        for (ExpressionSegment each : expressionSegments) {
            if (each instanceof ParameterMarkerExpressionSegment) {
                result++;
            }
        }
        return result;
    }
    
    /**
     * 创建列片段.
     *
     * @param originalColumn 原始列
     * @param columnName 列名
     * @return 结果
     */
    private ColumnSegment createColumnSegment(final ColumnSegment originalColumn, final String columnName) {
        ColumnSegment result = new ColumnSegment(originalColumn.getStartIndex(), originalColumn.getStopIndex(), new IdentifierValue(columnName, originalColumn.getIdentifier().getQuoteCharacter()));
        result.setNestedObjectAttributes(originalColumn.getNestedObjectAttributes());
        originalColumn.getOwner().ifPresent(result::setOwner);
        result.setColumnBoundInfo(originalColumn.getColumnBoundInfo());
        result.setOtherUsingColumnBoundInfo(originalColumn.getOtherUsingColumnBoundInfo());
        result.setVariable(originalColumn.isVariable());
        return result;
    }
}
