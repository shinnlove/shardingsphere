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
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.DialectDatabaseMetaData;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.encrypt.checker.cryptographic.SubqueryNestedInBinaryOperationEncryptorChecker;
import org.apache.shardingsphere.encrypt.enums.EncryptDerivedColumnSuffix;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.encrypt.rule.column.EncryptColumn;
import org.apache.shardingsphere.encrypt.rule.column.item.AssistedQueryColumnItem;
import org.apache.shardingsphere.encrypt.rule.column.item.LikeQueryColumnItem;
import org.apache.shardingsphere.encrypt.rule.table.EncryptTable;
import org.apache.shardingsphere.infra.annotation.HighFrequencyInvocation;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.DerivedColumn;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.Projection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.ProjectionsContext;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.ColumnProjection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl.ShorthandProjection;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.dml.SelectStatementContext;
import org.apache.shardingsphere.infra.exception.generic.UnsupportedSQLOperationException;
import org.apache.shardingsphere.infra.metadata.identifier.DatabaseIdentifierContext;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic.SubstitutableColumnNameToken;
import org.apache.shardingsphere.sql.parser.statement.core.enums.SubqueryType;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TableSourceType;
import org.apache.shardingsphere.sql.parser.statement.core.extractor.ExpressionExtractor;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BetweenExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.BinaryOperationExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExistsSubqueryExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.ExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.InExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.QuantifySubqueryExpression;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.subquery.SubqueryExpressionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.expr.subquery.SubquerySegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ColumnProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.item.ShorthandProjectionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.OwnerSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.ParenthesesSegment;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

/**
 * 识别 {@code EncryptProjection} 对应的改写位置，向 SQL 改写上下文提供替换或插入所需的标记。可在 {@link EncryptSelectProjectionTokenGenerator#generateSQLTokens} 查看构造位置。
 * Projection token generator for encrypt.
 */
@HighFrequencyInvocation
@RequiredArgsConstructor
public final class EncryptProjectionTokenGenerator {
    
    private final List<SQLToken> previousSQLTokens;
    
    private final DatabaseType databaseType;
    
    private final EncryptRule rule;
    
    private final DialectDatabaseMetaData dialectDatabaseMetaData;
    
    private final DatabaseIdentifierContext identifierContext;
    
    /**
     * 初始化 {@code dialectDatabaseMetaData}，由 {@code DatabaseTypeRegistry} 承担该对象内的相应职责.
     *
     * @param previousSQLTokens previous SQL tokens
     * @param databaseType 数据库方言类型
     * @param rule 当前规则
     * @param identifierContext 标识符上下文
     */
    public EncryptProjectionTokenGenerator(final List<SQLToken> previousSQLTokens, final DatabaseType databaseType, final EncryptRule rule, final DatabaseIdentifierContext identifierContext) {
        this.previousSQLTokens = previousSQLTokens;
        this.databaseType = databaseType;
        this.rule = rule;
        this.identifierContext = identifierContext;
        dialectDatabaseMetaData = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData();
    }
    
    /**
     * 上层入口见 {@link #generateExpressionSQLTokens}。
     * Generate SQL tokens.
     *
     * @param sqlStatementContext 已绑定的语句上下文 (SQL statement context)
     * @return generated SQL tokens
     */
    public Collection<SQLToken> generateSQLTokens(final SQLStatementContext sqlStatementContext) {
        Collection<SQLToken> sqlTokens = sqlStatementContext instanceof SelectStatementContext
                ? generateSelectSQLTokens((SelectStatementContext) sqlStatementContext)
                : Collections.emptyList();
        Collection<SQLToken> result = new LinkedList<>(sqlTokens);
        Collection<Integer> processedSubqueryIndexes = new HashSet<>();
        Map<Integer, SelectStatementContext> subqueryContexts = getSubqueryContexts(sqlStatementContext);
        for (ExpressionSegment each : ExpressionExtractor.getNestedSubqueryCompareExpressions(sqlStatementContext.getSqlStatement())) {
            if (each instanceof BinaryOperationExpression) {
                BinaryOperationExpression binaryExpression = (BinaryOperationExpression) each;
                checkBinaryOperationEncryptor(binaryExpression);
                generateExpressionSQLTokens(binaryExpression.getLeft(), subqueryContexts, processedSubqueryIndexes, result);
                generateExpressionSQLTokens(binaryExpression.getRight(), subqueryContexts, processedSubqueryIndexes, result);
            } else if (each instanceof InExpression) {
                InExpression inExpression = (InExpression) each;
                checkInExpressionEncryptor(inExpression);
                generateExpressionSQLTokens(inExpression.getLeft(), subqueryContexts, processedSubqueryIndexes, result);
                generateExpressionSQLTokens(inExpression.getRight(), subqueryContexts, processedSubqueryIndexes, result);
            } else if (each instanceof BetweenExpression) {
                BetweenExpression betweenExpression = (BetweenExpression) each;
                generateExpressionSQLTokens(betweenExpression.getLeft(), subqueryContexts, processedSubqueryIndexes, result);
                generateExpressionSQLTokens(betweenExpression.getBetweenExpr(), subqueryContexts, processedSubqueryIndexes, result);
                generateExpressionSQLTokens(betweenExpression.getAndExpr(), subqueryContexts, processedSubqueryIndexes, result);
            }
        }
        for (Entry<Integer, SelectStatementContext> entry : subqueryContexts.entrySet()) {
            if (!processedSubqueryIndexes.contains(entry.getKey())) {
                result.addAll(generateSQLTokens(entry.getValue()));
            }
        }
        return result;
    }
    
    /**
     * 取得子查询上下文集合.
     *
     * @param sqlStatementContext 已绑定的语句上下文
     * @return 子查询上下文集合
     */
    private Map<Integer, SelectStatementContext> getSubqueryContexts(final SQLStatementContext sqlStatementContext) {
        if (sqlStatementContext instanceof SelectStatementContext) {
            return ((SelectStatementContext) sqlStatementContext).getSubqueryContexts();
        }
        return Collections.emptyMap();
    }
    
    /**
     * 将调用交给 {@code SubqueryNestedInBinaryOperationEncryptorChecker.checkIsSame}.
     *
     * @param binaryExpression 二进制表达式
     */
    private void checkBinaryOperationEncryptor(final BinaryOperationExpression binaryExpression) {
        SubqueryNestedInBinaryOperationEncryptorChecker.checkIsSame(binaryExpression.getLeft(), binaryExpression.getRight(), rule, "binary operation with subquery");
    }
    
    /**
     * 将调用交给 {@code SubqueryNestedInBinaryOperationEncryptorChecker.checkIsSame}.
     *
     * @param inExpression 中表达式
     */
    private void checkInExpressionEncryptor(final InExpression inExpression) {
        SubqueryNestedInBinaryOperationEncryptorChecker.checkIsSame(inExpression.getLeft(), inExpression.getRight(), rule, "IN expression with subquery");
    }
    
    /**
     * 上层入口见 {@link #generateSQLTokens}.
     *
     * @param expressionSegment 表达式片段
     * @param subqueryContexts 子查询上下文集合
     * @param processedSubqueryIndexes processed subquery indexes
     * @param sqlTokens sql tokens
     */
    private void generateExpressionSQLTokens(final ExpressionSegment expressionSegment, final Map<Integer, SelectStatementContext> subqueryContexts,
                                             final Collection<Integer> processedSubqueryIndexes, final Collection<SQLToken> sqlTokens) {
        Integer subqueryStartIndex = getSubqueryStartIndex(expressionSegment);
        if (null != subqueryStartIndex && processedSubqueryIndexes.add(subqueryStartIndex)) {
            SelectStatementContext subqueryContext = subqueryContexts.get(subqueryStartIndex);
            if (null != subqueryContext) {
                sqlTokens.addAll(generateSQLTokens(subqueryContext));
            }
        }
    }
    
    /**
     * 取得子查询片段起始位置.
     *
     * @param expressionSegment 表达式片段
     * @return 子查询片段起始位置
     */
    private Integer getSubqueryStartIndex(final ExpressionSegment expressionSegment) {
        if (expressionSegment instanceof SubqueryExpressionSegment) {
            return ((SubqueryExpressionSegment) expressionSegment).getSubquery().getStartIndex();
        }
        if (expressionSegment instanceof SubquerySegment) {
            return expressionSegment.getStartIndex();
        }
        if (expressionSegment instanceof QuantifySubqueryExpression) {
            return ((QuantifySubqueryExpression) expressionSegment).getSubquery().getStartIndex();
        }
        if (expressionSegment instanceof ExistsSubqueryExpression) {
            return ((ExistsSubqueryExpression) expressionSegment).getSubquery().getStartIndex();
        }
        return null;
    }
    
    /**
     * 上层入口见 {@link #generateSQLTokens}.
     *
     * @param selectStatementContext 选择语句上下文
     * @return 结果
     */
    private Collection<SQLToken> generateSelectSQLTokens(final SelectStatementContext selectStatementContext) {
        Collection<SQLToken> result = new LinkedList<>();
        for (ProjectionSegment each : selectStatementContext.getSqlStatement().getProjections().getProjections()) {
            if (each instanceof ColumnProjectionSegment) {
                generateSQLToken(selectStatementContext, (ColumnProjectionSegment) each).ifPresent(result::add);
            } else if (each instanceof ShorthandProjectionSegment) {
                ShorthandProjectionSegment shorthandSegment = (ShorthandProjectionSegment) each;
                Collection<Projection> actualColumns = getShorthandProjection(shorthandSegment, selectStatementContext.getProjectionsContext()).getActualColumns();
                if (!actualColumns.isEmpty()) {
                    result.add(generateSQLToken(shorthandSegment, actualColumns, selectStatementContext));
                }
            }
        }
        return result;
    }
    
    /**
     * 生成改写标记.
     *
     * @param selectStatementContext 选择语句上下文
     * @param columnSegment 列片段
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<SubstitutableColumnNameToken> generateSQLToken(final SelectStatementContext selectStatementContext, final ColumnProjectionSegment columnSegment) {
        ColumnProjection columnProjection = buildColumnProjection(columnSegment);
        String columnName = columnProjection.getOriginalColumn().getValue();
        Optional<EncryptTable> encryptTable = rule.findEncryptTable(columnProjection.getOriginalTable().getValue());
        if (encryptTable.isPresent() && encryptTable.get().isEncryptColumn(columnName)) {
            EncryptColumn encryptColumn = encryptTable.get().getEncryptColumn(columnName);
            Collection<Projection> projections = generateProjections(encryptColumn, columnProjection, selectStatementContext.getSubqueryType());
            int startIndex = getStartIndex(columnSegment);
            int stopIndex = getStopIndex(columnSegment);
            previousSQLTokens.removeIf(each -> each.getStartIndex() == startIndex);
            return Optional.of(new SubstitutableColumnNameToken(startIndex, stopIndex, projections, databaseType));
        }
        return Optional.empty();
    }
    
    /**
     * 生成改写标记.
     *
     * @param segment 语句片段
     * @param actualColumns 实际各列
     * @param selectStatementContext 选择语句上下文
     * @return {@code SubstitutableColumnNameToken} 类型的结果
     */
    private SubstitutableColumnNameToken generateSQLToken(final ShorthandProjectionSegment segment, final Collection<Projection> actualColumns, final SelectStatementContext selectStatementContext) {
        DatabaseType databaseType = selectStatementContext.getSqlStatement().getDatabaseType();
        SubqueryType subqueryType = selectStatementContext.getSubqueryType();
        Collection<Projection> projections = new LinkedList<>();
        for (Projection each : actualColumns) {
            if (each instanceof ColumnProjection) {
                ColumnProjection columnProjection = (ColumnProjection) each;
                Optional<EncryptTable> encryptTable = rule.findEncryptTable(columnProjection.getOriginalTable().getValue());
                if (encryptTable.isPresent() && encryptTable.get().isEncryptColumn(columnProjection.getOriginalColumn().getValue())) {
                    EncryptColumn encryptColumn = encryptTable.get().getEncryptColumn(columnProjection.getOriginalColumn().getValue());
                    projections.addAll(generateProjections(encryptColumn, columnProjection, subqueryType));
                    continue;
                }
            }
            projections.add(each.getAlias().filter(alias -> !DerivedColumn.isDerivedColumnName(alias.getValue()))
                    .map(optional -> (Projection) new ColumnProjection(null, optional, null, databaseType)).orElse(each));
        }
        int startIndex = segment.getOwner().isPresent() ? Math.min(segment.getStartIndex(), segment.getOwner().get().getStartIndex()) : segment.getStartIndex();
        previousSQLTokens.removeIf(each -> each.getStartIndex() == startIndex);
        return new SubstitutableColumnNameToken(startIndex, segment.getStopIndex(), projections, databaseType, selectStatementContext.getSqlStatement().getProjections().isTableShorthand());
    }
    
    /**
     * 取得片段起始位置.
     *
     * @param columnSegment 列片段
     * @return 片段起始位置
     */
    private int getStartIndex(final ColumnProjectionSegment columnSegment) {
        if (columnSegment.getColumn().getLeftParentheses().isPresent()) {
            return columnSegment.getColumn().getLeftParentheses().get().getStartIndex();
        }
        return columnSegment.getColumn().getOwner().isPresent() ? columnSegment.getColumn().getOwner().get().getStartIndex() : columnSegment.getColumn().getStartIndex();
    }
    
    /**
     * 取得片段结束位置.
     *
     * @param columnSegment 列片段
     * @return 片段结束位置
     */
    private int getStopIndex(final ColumnProjectionSegment columnSegment) {
        if (columnSegment.getAliasSegment().isPresent()) {
            return columnSegment.getAliasSegment().get().getStopIndex();
        }
        return columnSegment.getColumn().getRightParentheses().isPresent() ? columnSegment.getColumn().getRightParentheses().get().getStopIndex() : columnSegment.getColumn().getStopIndex();
    }
    
    /**
     * 构建列投影.
     *
     * @param segment 语句片段
     * @return {@code ColumnProjection} 类型的结果
     */
    private ColumnProjection buildColumnProjection(final ColumnProjectionSegment segment) {
        IdentifierValue owner = segment.getColumn().getOwner().map(OwnerSegment::getIdentifier).orElse(null);
        return new ColumnProjection(owner, segment.getColumn().getIdentifier(), segment.getAliasName().isPresent() ? segment.getAlias().orElse(null) : null, databaseType,
                segment.getColumn().getLeftParentheses().orElse(null), segment.getColumn().getRightParentheses().orElse(null), segment.getColumn().getColumnBoundInfo());
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedSQLOperationException} 说明失败原因.
     *
     * @param encryptColumn 加密列
     * @param columnProjection 列投影
     * @param subqueryType 子查询类型
     * @return 结果集合，元素类型为 {@code Projection}
     * @throws UnsupportedSQLOperationException 语句属于当前路径不支持的操作
     */
    private Collection<Projection> generateProjections(final EncryptColumn encryptColumn, final ColumnProjection columnProjection, final SubqueryType subqueryType) {
        if (null == subqueryType || SubqueryType.PROJECTION == subqueryType) {
            return Collections.singleton(generateProjection(encryptColumn, columnProjection));
        }
        if (SubqueryType.VIEW_DEFINITION == subqueryType) {
            return Collections.singleton(generateViewDefinitionProjection(encryptColumn, columnProjection));
        }
        if (SubqueryType.TABLE == subqueryType || SubqueryType.JOIN == subqueryType || SubqueryType.WITH == subqueryType) {
            return generateProjectionsInTableSegmentSubquery(encryptColumn, columnProjection);
        }
        if (SubqueryType.PREDICATE == subqueryType) {
            return Collections.singleton(generateProjectionInPredicateSubquery(encryptColumn, columnProjection));
        }
        if (SubqueryType.INSERT_SELECT == subqueryType) {
            return generateProjectionsInInsertSelectSubquery(encryptColumn, columnProjection);
        }
        throw new UnsupportedSQLOperationException(
                "Projections not in simple select, table subquery, join subquery, predicate subquery and insert select subquery are not supported in encrypt feature.");
    }
    
    /**
     * 生成投影.
     *
     * @param encryptColumn 加密列
     * @param columnProjection 列投影
     * @return {@code Projection} 类型的结果
     */
    private Projection generateProjection(final EncryptColumn encryptColumn, final ColumnProjection columnProjection) {
        String encryptColumnName = getEncryptColumnName(columnProjection, encryptColumn);
        QuoteCharacter quoteCharacter = getQuoteCharacter(columnProjection);
        IdentifierValue cipherColumnName = new IdentifierValue(encryptColumnName, quoteCharacter);
        IdentifierValue cipherColumnAlias = columnProjection.getAlias().orElse(columnProjection.getName());
        return new ColumnProjection(columnProjection.getOwner().orElse(null), cipherColumnName, cipherColumnAlias,
                databaseType, columnProjection.getLeftParentheses().orElse(null), columnProjection.getRightParentheses().orElse(null));
    }
    
    /**
     * 处理 {@code generateViewDefinitionProjection} 时使用 {@link IdentifierValue}、{@link ColumnProjection}.
     *
     * @param encryptColumn 加密列
     * @param columnProjection 列投影
     * @return {@code ColumnProjection} 类型的结果
     */
    private ColumnProjection generateViewDefinitionProjection(final EncryptColumn encryptColumn, final ColumnProjection columnProjection) {
        String encryptColumnName = getEncryptColumnName(columnProjection, encryptColumn);
        QuoteCharacter quoteCharacter = getQuoteCharacter(columnProjection);
        IdentifierValue cipherColumnName = new IdentifierValue(encryptColumnName, quoteCharacter);
        return new ColumnProjection(columnProjection.getOwner().orElse(null), cipherColumnName, null,
                databaseType, columnProjection.getLeftParentheses().orElse(null), columnProjection.getRightParentheses().orElse(null));
    }
    
    /**
     * 由 {@link #generateProjection} 和 {@link #generateViewDefinitionProjection} 复用该处理步骤.
     *
     * @param columnProjection 列投影
     * @return {@code QuoteCharacter} 类型的结果
     */
    private QuoteCharacter getQuoteCharacter(final ColumnProjection columnProjection) {
        return TableSourceType.PHYSICAL_TABLE == columnProjection.getColumnBoundInfo().getTableSourceType()
                ? dialectDatabaseMetaData.getQuoteCharacter()
                : columnProjection.getName().getQuoteCharacter();
    }
    
    /**
     * 取得加密列名.
     *
     * @param columnProjection 列投影
     * @param encryptColumn 加密列
     * @return 加密列名
     */
    private String getEncryptColumnName(final ColumnProjection columnProjection, final EncryptColumn encryptColumn) {
        IdentifierValue columnName = columnProjection.getName();
        return TableSourceType.TEMPORARY_TABLE == columnProjection.getColumnBoundInfo().getTableSourceType()
                ? EncryptDerivedColumnSuffix.CIPHER.getDerivedColumnName(columnName.getValue(), identifierContext)
                : encryptColumn.getCipher().getName();
    }
    
    /**
     * 取 {@code generateCipherProjectionsInTableSegmentSubquery} 的返回值作为本次调用结果.
     *
     * @param encryptColumn 加密列
     * @param columnProjection 列投影
     * @return 结果集合，元素类型为 {@code Projection}
     */
    private Collection<Projection> generateProjectionsInTableSegmentSubquery(final EncryptColumn encryptColumn, final ColumnProjection columnProjection) {
        return generateCipherProjectionsInTableSegmentSubquery(encryptColumn, columnProjection);
    }
    
    /**
     * 处理 {@code generateCipherProjectionsInTableSegmentSubquery} 时使用 {@link IdentifierValue}、{@link ColumnProjection}.
     *
     * @param encryptColumn 加密列
     * @param columnProjection 列投影
     * @return 结果
     */
    private Collection<Projection> generateCipherProjectionsInTableSegmentSubquery(final EncryptColumn encryptColumn, final ColumnProjection columnProjection) {
        Collection<Projection> result = new LinkedList<>();
        IdentifierValue cipherColumnName = TableSourceType.TEMPORARY_TABLE == columnProjection.getColumnBoundInfo().getTableSourceType()
                ? new IdentifierValue(EncryptDerivedColumnSuffix.CIPHER.getDerivedColumnName(columnProjection.getName().getValue(), identifierContext),
                        columnProjection.getName().getQuoteCharacter())
                : new IdentifierValue(encryptColumn.getCipher().getName(), dialectDatabaseMetaData.getQuoteCharacter());
        IdentifierValue columnAlias = columnProjection.getAlias().orElse(columnProjection.getName());
        IdentifierValue cipherColumnAlias = getEncryptColumnAliasInTableSegmentSubquery(columnProjection, columnAlias, EncryptDerivedColumnSuffix.CIPHER);
        ParenthesesSegment leftParentheses = columnProjection.getLeftParentheses().orElse(null);
        ParenthesesSegment rightParentheses = columnProjection.getRightParentheses().orElse(null);
        ColumnProjection projection = new ColumnProjection(columnProjection.getOwner().orElse(null), cipherColumnName, cipherColumnAlias, databaseType, leftParentheses, rightParentheses,
                columnProjection.getColumnBoundInfo());
        result.add(projection);
        encryptColumn.getAssistedQuery().ifPresent(optional -> addAssistedQueryColumn(columnProjection, optional, columnAlias, result));
        encryptColumn.getLikeQuery().ifPresent(optional -> addLikeQueryColumn(columnProjection, optional, columnAlias, result));
        return result;
    }
    
    /**
     * 取得加密列别名中表片段子查询.
     *
     * @param columnProjection 列投影
     * @param columnAlias 列别名
     * @param suffix 后缀
     * @return 加密列别名中表片段子查询
     */
    private IdentifierValue getEncryptColumnAliasInTableSegmentSubquery(final ColumnProjection columnProjection, final IdentifierValue columnAlias, final EncryptDerivedColumnSuffix suffix) {
        if (TableSourceType.TEMPORARY_TABLE == columnProjection.getColumnBoundInfo().getTableSourceType()) {
            return columnProjection.getAlias()
                    .map(optional -> new IdentifierValue(suffix.getDerivedColumnName(optional.getValue(), identifierContext), optional.getQuoteCharacter())).orElse(null);
        }
        return new IdentifierValue(suffix.getDerivedColumnName(columnAlias.getValue(), identifierContext), columnAlias.getQuoteCharacter());
    }
    
    /**
     * 处理 {@code addAssistedQueryColumn} 时使用 {@link IdentifierValue}、{@link ColumnProjection}.
     *
     * @param columnProjection 列投影
     * @param assistedQueryColumnItem assisted query column item
     * @param columnAlias 列别名
     * @param result 结果
     */
    private void addAssistedQueryColumn(final ColumnProjection columnProjection, final AssistedQueryColumnItem assistedQueryColumnItem, final IdentifierValue columnAlias,
                                        final Collection<Projection> result) {
        IdentifierValue assistedQueryName = TableSourceType.TEMPORARY_TABLE == columnProjection.getColumnBoundInfo().getTableSourceType()
                ? new IdentifierValue(EncryptDerivedColumnSuffix.ASSISTED_QUERY.getDerivedColumnName(columnProjection.getName().getValue(), identifierContext),
                        columnProjection.getName().getQuoteCharacter())
                : new IdentifierValue(assistedQueryColumnItem.getName(), columnProjection.getName().getQuoteCharacter());
        IdentifierValue assistedQueryAlias = getEncryptColumnAliasInTableSegmentSubquery(columnProjection, columnAlias, EncryptDerivedColumnSuffix.ASSISTED_QUERY);
        result.add(new ColumnProjection(columnProjection.getOwner().orElse(null), assistedQueryName, assistedQueryAlias, databaseType, columnProjection.getLeftParentheses().orElse(null),
                columnProjection.getRightParentheses().orElse(null)));
    }
    
    /**
     * 处理 {@code addLikeQueryColumn} 时使用 {@link IdentifierValue}、{@link ColumnProjection}.
     *
     * @param columnProjection 列投影
     * @param likeQueryColumnItem like query column item
     * @param columnAlias 列别名
     * @param result 结果
     */
    private void addLikeQueryColumn(final ColumnProjection columnProjection, final LikeQueryColumnItem likeQueryColumnItem, final IdentifierValue columnAlias, final Collection<Projection> result) {
        IdentifierValue likeQueryName = TableSourceType.TEMPORARY_TABLE == columnProjection.getColumnBoundInfo().getTableSourceType()
                ? new IdentifierValue(EncryptDerivedColumnSuffix.LIKE_QUERY.getDerivedColumnName(columnProjection.getName().getValue(), identifierContext),
                        columnProjection.getName().getQuoteCharacter())
                : new IdentifierValue(likeQueryColumnItem.getName(), columnProjection.getName().getQuoteCharacter());
        IdentifierValue likeQueryAlias = getEncryptColumnAliasInTableSegmentSubquery(columnProjection, columnAlias, EncryptDerivedColumnSuffix.LIKE_QUERY);
        result.add(new ColumnProjection(columnProjection.getOwner().orElse(null), likeQueryName, likeQueryAlias, databaseType, columnProjection.getLeftParentheses().orElse(null),
                columnProjection.getRightParentheses().orElse(null)));
    }
    
    /**
     * 处理 {@code generateProjectionInPredicateSubquery} 时使用 {@link ColumnProjection}、{@link IdentifierValue}.
     *
     * @param encryptColumn 加密列
     * @param columnProjection 列投影
     * @return {@code Projection} 类型的结果
     */
    private Projection generateProjectionInPredicateSubquery(final EncryptColumn encryptColumn, final ColumnProjection columnProjection) {
        QuoteCharacter quoteCharacter = columnProjection.getName().getQuoteCharacter();
        ParenthesesSegment leftParentheses = columnProjection.getLeftParentheses().orElse(null);
        ParenthesesSegment rightParentheses = columnProjection.getRightParentheses().orElse(null);
        IdentifierValue owner = columnProjection.getOwner().orElse(null);
        Optional<String> derivedColumnName = getDerivedColumnName(encryptColumn, columnProjection);
        String columnProjectionName = derivedColumnName.orElseGet(() -> columnProjection.getName().getValue());
        if (!derivedColumnName.isPresent()) {
            columnProjectionName = encryptColumn.getAssistedQuery().map(AssistedQueryColumnItem::getName).orElse(encryptColumn.getCipher().getName());
        }
        return new ColumnProjection(owner, new IdentifierValue(columnProjectionName, quoteCharacter),
                columnProjection.getAlias().orElse(columnProjection.getName()), databaseType, leftParentheses, rightParentheses);
    }
    
    /**
     * 返回值取自 {@code empty} 的调用结果，类型为 {@code Optional<String>}.
     *
     * @param encryptColumn 加密列
     * @param columnProjection 列投影
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<String> getDerivedColumnName(final EncryptColumn encryptColumn, final ColumnProjection columnProjection) {
        if (TableSourceType.TEMPORARY_TABLE == columnProjection.getColumnBoundInfo().getTableSourceType()) {
            EncryptDerivedColumnSuffix derivedColumnSuffix = encryptColumn.getAssistedQuery().map(optional -> EncryptDerivedColumnSuffix.ASSISTED_QUERY).orElse(EncryptDerivedColumnSuffix.CIPHER);
            return Optional.of(derivedColumnSuffix.getDerivedColumnName(columnProjection.getName().getValue(), identifierContext));
        }
        return Optional.empty();
    }
    
    /**
     * 可从本类的 {@link #generateProjectionsInInsertSelectSubquery} 跟入此方法.
     *
     * @param columnProjection 列投影
     * @param actualColumnName 实际列名
     * @param suffix 后缀
     * @return {@code String} 类型的结果
     */
    private String getDerivedColumnName(final ColumnProjection columnProjection, final String actualColumnName, final EncryptDerivedColumnSuffix suffix) {
        return TableSourceType.TEMPORARY_TABLE == columnProjection.getColumnBoundInfo().getTableSourceType() ? getDerivedColumnName(columnProjection, suffix) : actualColumnName;
    }
    
    /**
     * 处理 {@code getDerivedColumnName}，将结果作为 {@code String} 交还调用方.
     *
     * @param columnProjection 列投影
     * @param suffix 后缀
     * @return {@code String} 类型的结果
     */
    private String getDerivedColumnName(final ColumnProjection columnProjection, final EncryptDerivedColumnSuffix suffix) {
        return null == suffix ? columnProjection.getName().getValue() : suffix.getDerivedColumnName(columnProjection.getName().getValue(), identifierContext);
    }
    
    /**
     * 处理 {@code generateProjectionsInInsertSelectSubquery} 时使用 {@link IdentifierValue}、{@link ColumnProjection}.
     *
     * @param encryptColumn 加密列
     * @param columnProjection 列投影
     * @return 结果
     */
    private Collection<Projection> generateProjectionsInInsertSelectSubquery(final EncryptColumn encryptColumn, final ColumnProjection columnProjection) {
        String derivedColumnName = getDerivedColumnName(columnProjection, encryptColumn.getCipher().getName(), EncryptDerivedColumnSuffix.CIPHER);
        QuoteCharacter quoteCharacter = getQuoteCharacter(columnProjection);
        IdentifierValue columnName = new IdentifierValue(derivedColumnName, quoteCharacter);
        Collection<Projection> result = new LinkedList<>();
        ParenthesesSegment leftParentheses = columnProjection.getLeftParentheses().orElse(null);
        ParenthesesSegment rightParentheses = columnProjection.getRightParentheses().orElse(null);
        result.add(new ColumnProjection(columnProjection.getOwner().orElse(null), columnName, null, databaseType, leftParentheses, rightParentheses));
        IdentifierValue columOwner = columnProjection.getOwner().orElse(null);
        encryptColumn.getAssistedQuery().ifPresent(optional -> result.add(new ColumnProjection(columOwner,
                new IdentifierValue(getDerivedColumnName(columnProjection, optional.getName(), EncryptDerivedColumnSuffix.ASSISTED_QUERY), quoteCharacter), null,
                databaseType, leftParentheses, rightParentheses)));
        encryptColumn.getLikeQuery().ifPresent(optional -> result.add(new ColumnProjection(columOwner,
                new IdentifierValue(getDerivedColumnName(columnProjection, optional.getName(), EncryptDerivedColumnSuffix.LIKE_QUERY), quoteCharacter), null, databaseType,
                leftParentheses, rightParentheses)));
        return result;
    }
    
    /**
     * 校验失败的分支使用 {@code IllegalStateException} 说明失败原因.
     *
     * @param segment 语句片段
     * @param projectionsContext projections context
     * @return {@code ShorthandProjection} 类型的结果
     * @throws IllegalStateException 当前状态无法完成该操作
     */
    private ShorthandProjection getShorthandProjection(final ShorthandProjectionSegment segment, final ProjectionsContext projectionsContext) {
        Optional<String> owner = segment.getOwner().isPresent() ? Optional.of(segment.getOwner().get().getIdentifier().getValue()) : Optional.empty();
        for (Projection each : projectionsContext.getProjections()) {
            if (each instanceof ShorthandProjection) {
                if (!owner.isPresent() && !((ShorthandProjection) each).getOwner().isPresent()) {
                    return (ShorthandProjection) each;
                }
                if (owner.isPresent() && owner.get().equals(((ShorthandProjection) each).getOwner().map(IdentifierValue::getValue).orElse(null))) {
                    return (ShorthandProjection) each;
                }
            }
        }
        throw new IllegalStateException(String.format("Can not find shorthand projection segment, owner is `%s`", owner.orElse(null)));
    }
}
