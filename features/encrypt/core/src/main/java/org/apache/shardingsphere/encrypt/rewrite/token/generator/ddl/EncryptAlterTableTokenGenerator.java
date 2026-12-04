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
import lombok.Setter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.altertable.DialectAddColumnOption;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.altertable.DialectAlterTableOption;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.encrypt.constant.EncryptColumnDataType;
import org.apache.shardingsphere.encrypt.exception.metadata.EncryptColumnAlterException;
import org.apache.shardingsphere.encrypt.rewrite.token.pojo.EncryptAlterTableToken;
import org.apache.shardingsphere.encrypt.rewrite.token.pojo.EncryptColumnToken;
import org.apache.shardingsphere.encrypt.rule.EncryptRule;
import org.apache.shardingsphere.encrypt.rule.column.EncryptColumn;
import org.apache.shardingsphere.encrypt.rule.column.item.AssistedQueryColumnItem;
import org.apache.shardingsphere.encrypt.rule.column.item.LikeQueryColumnItem;
import org.apache.shardingsphere.encrypt.rule.table.EncryptTable;
import org.apache.shardingsphere.encrypt.spi.EncryptAlgorithm;
import org.apache.shardingsphere.infra.binder.context.statement.SQLStatementContext;
import org.apache.shardingsphere.infra.binder.context.statement.type.CommonSQLStatementContext;
import org.apache.shardingsphere.infra.exception.ShardingSpherePreconditions;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.CollectionSQLTokenGenerator;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.SQLToken;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.Substitutable;
import org.apache.shardingsphere.infra.rewrite.sql.token.common.pojo.generic.RemoveToken;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.ColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.AddColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.ChangeColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.DropColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.alter.ModifyColumnDefinitionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.ddl.column.position.ColumnPositionSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.dml.column.ColumnSegment;
import org.apache.shardingsphere.sql.parser.statement.core.statement.SQLStatement;
import org.apache.shardingsphere.sql.parser.statement.core.statement.type.ddl.table.AlterTableStatement;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 识别 {@code EncryptAlterTable} 对应的改写位置，向 SQL 改写上下文提供替换或插入所需的标记。可在 {@link org.apache.shardingsphere.encrypt.rewrite.token.EncryptTokenGenerateBuilder#getSQLTokenGenerators} 查看构造位置。
 * Alter table token generator for encrypt.
 */
@RequiredArgsConstructor
@Setter
public final class EncryptAlterTableTokenGenerator implements CollectionSQLTokenGenerator<CommonSQLStatementContext> {
    
    private static final Pattern DEFAULT_LITERAL_PATTERN = Pattern.compile("(?i)\\bDEFAULT\\s+('(?:''|[^'])*'|[-+]?\\d+(?:\\.\\d+)?)");
    
    private static final String NOT_NULL_CLAUSE = " NOT NULL";
    
    private final EncryptRule rule;
    
    /**
     * 判定当前语句片段是否需要生成本类负责的改写标记.
     *
     * @see org.apache.shardingsphere.infra.rewrite.sql.token.common.generator.SQLTokenGenerator#isGenerateSQLToken
     */
    @Override
    public boolean isGenerateSQLToken(final SQLStatementContext sqlStatementContext) {
        return sqlStatementContext.getSqlStatement() instanceof AlterTableStatement;
    }
    
    /**
     * 处理 {@code generateSQLTokens} 时使用 {@link DatabaseTypeRegistry}.
     *
     * @see CollectionSQLTokenGenerator#generateSQLTokens
     */
    @Override
    public Collection<SQLToken> generateSQLTokens(final CommonSQLStatementContext sqlStatementContext) {
        AlterTableStatement sqlStatement = (AlterTableStatement) sqlStatementContext.getSqlStatement();
        EncryptTable encryptTable = rule.getEncryptTable(sqlStatement.getTable().getTableName().getIdentifier().getValue());
        Collection<SQLToken> result = new LinkedList<>(getAddColumnTokens(encryptTable, sqlStatement.getAddColumnDefinitions(), sqlStatementContext));
        result.addAll(getModifyColumnTokens(encryptTable, sqlStatement.getModifyColumnDefinitions()));
        result.addAll(getChangeColumnTokens(encryptTable, sqlStatement.getChangeColumnDefinitions()));
        List<SQLToken> dropColumnTokens = getDropColumnTokens(encryptTable, sqlStatement.getDropColumnDefinitions());
        Optional<DialectAlterTableOption> alterTableOption = new DatabaseTypeRegistry(sqlStatement.getDatabaseType()).getDialectDatabaseMetaData().getAlterTableOption();
        if (alterTableOption.isPresent() && alterTableOption.get().isSupportMergeDropColumns()) {
            result.addAll(mergeDropColumnStatement(dropColumnTokens, alterTableOption.get().isContainsParenthesesOnMergeDropColumns()));
        } else {
            result.addAll(dropColumnTokens);
        }
        return result;
    }
    
    /**
     * 完成 {@code getAddColumnTokens} 后返回 {@code result}.
     *
     * @param encryptTable 加密表
     * @param segments 片段集合
     * @param sqlStatementContext 已绑定的语句上下文
     * @return 结果
     */
    private Collection<SQLToken> getAddColumnTokens(final EncryptTable encryptTable, final Collection<AddColumnDefinitionSegment> segments,
                                                    final CommonSQLStatementContext sqlStatementContext) {
        Collection<SQLToken> result = new LinkedList<>();
        for (AddColumnDefinitionSegment each : segments) {
            result.addAll(getAddColumnTokens(encryptTable, each, sqlStatementContext));
        }
        return result;
    }
    
    /**
     * 完成 {@code getAddColumnTokens} 后返回 {@code result}.
     *
     * @param encryptTable 加密表
     * @param segment 语句片段
     * @param sqlStatementContext 已绑定的语句上下文
     * @return 结果
     */
    private Collection<SQLToken> getAddColumnTokens(final EncryptTable encryptTable, final AddColumnDefinitionSegment segment, final CommonSQLStatementContext sqlStatementContext) {
        Collection<SQLToken> result = new LinkedList<>();
        for (ColumnDefinitionSegment each : segment.getColumnDefinitions()) {
            String columnName = each.getColumnName().getIdentifier().getValue();
            if (encryptTable.isEncryptColumn(columnName)) {
                result.addAll(getAddColumnTokens(encryptTable.getEncryptColumn(columnName), segment, each, sqlStatementContext.getSqlStatement(), encryptTable.getTable()));
            }
        }
        getAddColumnPositionToken(encryptTable, segment).ifPresent(result::add);
        return result;
    }
    
    /**
     * 处理 {@code getAddColumnTokens} 时使用 {@link RemoveToken}.
     *
     * @param encryptColumn 加密列
     * @param addColumnDefinitionSegment 加入列定义片段
     * @param columnDefinitionSegment 列定义片段
     * @param sqlStatement 语法解析得到的语句对象
     * @param tableName 表名
     * @return 结果
     */
    private Collection<SQLToken> getAddColumnTokens(final EncryptColumn encryptColumn, final AddColumnDefinitionSegment addColumnDefinitionSegment,
                                                    final ColumnDefinitionSegment columnDefinitionSegment, final SQLStatement sqlStatement, final String tableName) {
        DatabaseType databaseType = sqlStatement.getDatabaseType();
        Collection<SQLToken> result = new LinkedList<>();
        result.add(new RemoveToken(columnDefinitionSegment.getStartIndex(), columnDefinitionSegment.getStopIndex()));
        result.add(createFirstAddColumnToken(encryptColumn, columnDefinitionSegment, tableName, databaseType));
        addAssistedQueryAddColumnToken(result, encryptColumn, addColumnDefinitionSegment, columnDefinitionSegment, tableName, databaseType);
        addLikeQueryAddColumnToken(result, encryptColumn, addColumnDefinitionSegment, columnDefinitionSegment, tableName, databaseType);
        createAddColumnClauseCloseToken(databaseType, addColumnDefinitionSegment).ifPresent(result::add);
        return result;
    }
    
    private String createFirstAddColumnName(final DatabaseType databaseType, final String columnName) {
        return isContainsParenthesesOnColumnsClause(databaseType) ? "(" + columnName : columnName;
    }
    
    private String createDerivedAddColumnName(final DatabaseType databaseType, final String columnName) {
        return createDerivedAddColumnOperationType(databaseType) + " " + columnName;
    }
    
    /**
     * 处理 {@code createDerivedAddColumnOperationType} 时使用 {@link DatabaseTypeRegistry}.
     *
     * @param databaseType 数据库方言类型
     * @return {@code String} 类型的结果
     */
    private String createDerivedAddColumnOperationType(final DatabaseType databaseType) {
        String prefix = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getAlterTableOption()
                .flatMap(DialectAlterTableOption::getAddColumnOption).map(DialectAddColumnOption::getBeforeEachAddColumn).orElse("ADD COLUMN ").trim();
        return prefix.isEmpty() ? "," : ", " + prefix;
    }
    
    private Optional<SQLToken> createAddColumnClauseCloseToken(final DatabaseType databaseType, final AddColumnDefinitionSegment addColumnDefinitionSegment) {
        return isContainsParenthesesOnColumnsClause(databaseType)
                ? Optional.of(new EncryptColumnToken(addColumnDefinitionSegment.getStopIndex() + 1, addColumnDefinitionSegment.getStopIndex(), ")", null))
                : Optional.empty();
    }
    
    /**
     * 处理 {@code createFirstAddColumnToken} 时使用 {@link EncryptColumnToken}.
     *
     * @param encryptColumn 加密列
     * @param columnDefinitionSegment 列定义片段
     * @param tableName 表名
     * @param databaseType 数据库方言类型
     * @return {@code EncryptColumnToken} 类型的结果
     */
    private EncryptColumnToken createFirstAddColumnToken(final EncryptColumn encryptColumn, final ColumnDefinitionSegment columnDefinitionSegment,
                                                         final String tableName, final DatabaseType databaseType) {
        String columnName = createFirstAddColumnName(databaseType, encryptColumn.getCipher().getName());
        String columnDefinition = getCipherAddColumnDefinition(encryptColumn, columnDefinitionSegment, tableName);
        return new EncryptColumnToken(columnDefinitionSegment.getStopIndex() + 1, columnDefinitionSegment.getStopIndex(), columnName, columnDefinition);
    }
    
    /**
     * 创建 {@link EncryptColumnToken} 作为返回值.
     *
     * @param addColumnDefinitionSegment 加入列定义片段
     * @param columnName 列名
     * @param dataType 数据类型
     * @param databaseType 数据库方言类型
     * @return {@code EncryptColumnToken} 类型的结果
     */
    private EncryptColumnToken createDerivedAddColumnToken(final AddColumnDefinitionSegment addColumnDefinitionSegment, final String columnName, final String dataType,
                                                           final DatabaseType databaseType) {
        return new EncryptColumnToken(addColumnDefinitionSegment.getStopIndex() + 1, addColumnDefinitionSegment.getStopIndex(), createDerivedAddColumnName(databaseType, columnName), dataType);
    }
    
    private void addAssistedQueryAddColumnToken(final Collection<SQLToken> result, final EncryptColumn encryptColumn, final AddColumnDefinitionSegment addColumnDefinitionSegment,
                                                final ColumnDefinitionSegment columnDefinitionSegment, final String tableName, final DatabaseType databaseType) {
        encryptColumn.getAssistedQuery().ifPresent(item -> result.add(createDerivedAddColumnToken(
                addColumnDefinitionSegment, item.getName(), getAssistedQueryAddColumnDefinition(item, columnDefinitionSegment, tableName), databaseType)));
    }
    
    /**
     * 上层入口见 {@link #addAssistedQueryAddColumnToken}.
     *
     * @param item 条目
     * @param columnDefinitionSegment 列定义片段
     * @param tableName 表名
     * @return {@code String} 类型的结果
     */
    private String getAssistedQueryAddColumnDefinition(final AssistedQueryColumnItem item, final ColumnDefinitionSegment columnDefinitionSegment, final String tableName) {
        String dataType = EncryptColumnDataType.DEFAULT_DATA_TYPE;
        return appendEncryptedDefault(dataType, columnDefinitionSegment,
                plainValue -> item.encrypt("", "", tableName, columnDefinitionSegment.getColumnName().getIdentifier().getValue(), plainValue));
    }
    
    private void addLikeQueryAddColumnToken(final Collection<SQLToken> result, final EncryptColumn encryptColumn, final AddColumnDefinitionSegment addColumnDefinitionSegment,
                                            final ColumnDefinitionSegment columnDefinitionSegment, final String tableName, final DatabaseType databaseType) {
        encryptColumn.getLikeQuery().ifPresent(item -> result.add(createDerivedAddColumnToken(
                addColumnDefinitionSegment, item.getName(), getLikeQueryAddColumnDefinition(item, columnDefinitionSegment, tableName), databaseType)));
    }
    
    /**
     * 上层入口见 {@link #addLikeQueryAddColumnToken}.
     *
     * @param item 条目
     * @param columnDefinitionSegment 列定义片段
     * @param tableName 表名
     * @return {@code String} 类型的结果
     */
    private String getLikeQueryAddColumnDefinition(final LikeQueryColumnItem item, final ColumnDefinitionSegment columnDefinitionSegment, final String tableName) {
        String dataType = EncryptColumnDataType.DEFAULT_DATA_TYPE;
        return appendEncryptedDefault(dataType, columnDefinitionSegment,
                plainValue -> item.encrypt("", "", tableName, columnDefinitionSegment.getColumnName().getIdentifier().getValue(), plainValue));
    }
    
    /**
     * 上层入口见 {@link #createFirstAddColumnToken}.
     *
     * @param encryptColumn 加密列
     * @param columnDefinitionSegment 列定义片段
     * @param tableName 表名
     * @return {@code String} 类型的结果
     */
    private String getCipherAddColumnDefinition(final EncryptColumn encryptColumn, final ColumnDefinitionSegment columnDefinitionSegment, final String tableName) {
        String dataType = EncryptColumnDataType.DEFAULT_DATA_TYPE;
        return appendEncryptedDefault(dataType, columnDefinitionSegment,
                plainValue -> encryptColumn.getCipher().encrypt("", "", tableName, columnDefinitionSegment.getColumnName().getIdentifier().getValue(), plainValue));
    }
    
    /**
     * 从新建的 {@link DatabaseTypeRegistry} 开始计算，返回表达式最终取 {@code orElse} 的结果，类型为 {@code boolean}.
     *
     * @param databaseType 数据库方言类型
     * @return 条件满足时返回 true
     */
    private boolean isContainsParenthesesOnColumnsClause(final DatabaseType databaseType) {
        return new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getAlterTableOption().map(DialectAlterTableOption::isContainsParenthesesOnColumnsClause).orElse(false);
    }
    
    /**
     * 由 {@link #getAssistedQueryAddColumnDefinition} 和 {@link #getLikeQueryAddColumnDefinition} 复用该处理步骤.
     *
     * @param dataType 数据类型
     * @param columnDefinitionSegment 列定义片段
     * @param encryptor encryptor
     * @return {@code String} 类型的结果
     */
    private String appendEncryptedDefault(final String dataType, final ColumnDefinitionSegment columnDefinitionSegment, final UnaryOperator<Object> encryptor) {
        return getDefaultLiteral(columnDefinitionSegment).map(optional -> appendDefault(dataType, createDefaultLiteral(encryptor.apply(createDefaultPlainValue(optional)))))
                .map(optional -> appendNotNull(optional, columnDefinitionSegment)).orElseGet(() -> appendNotNull(dataType, columnDefinitionSegment));
    }
    
    /**
     * 取得默认字面量.
     *
     * @param columnDefinitionSegment 列定义片段
     * @return 本次调用返回的 {@code Optional<String>}
     */
    private Optional<String> getDefaultLiteral(final ColumnDefinitionSegment columnDefinitionSegment) {
        Matcher matcher = DEFAULT_LITERAL_PATTERN.matcher(columnDefinitionSegment.getText());
        return matcher.find() ? Optional.of(matcher.group(1)) : Optional.empty();
    }
    
    private Object createDefaultPlainValue(final String defaultLiteral) {
        return isQuotedDefaultLiteral(defaultLiteral) ? defaultLiteral.substring(1, defaultLiteral.length() - 1).replace("''", "'") : defaultLiteral;
    }
    
    private boolean isQuotedDefaultLiteral(final String defaultLiteral) {
        return defaultLiteral.length() > 1 && '\'' == defaultLiteral.charAt(0) && '\'' == defaultLiteral.charAt(defaultLiteral.length() - 1);
    }
    
    /**
     * 创建默认字面量.
     *
     * @param defaultValue 默认值
     * @return {@code String} 类型的结果
     */
    private String createDefaultLiteral(final Object defaultValue) {
        return "'" + String.valueOf(defaultValue).replace("'", "''") + "'";
    }
    
    /**
     * 上层入口见 {@link #appendEncryptedDefault}.
     *
     * @param dataType 数据类型
     * @param defaultLiteral 默认字面量
     * @return {@code String} 类型的结果
     */
    private String appendDefault(final String dataType, final String defaultLiteral) {
        int notNullIndex = dataType.toUpperCase().lastIndexOf(NOT_NULL_CLAUSE);
        return notNullIndex < 0 ? dataType + " DEFAULT " + defaultLiteral : dataType.substring(0, notNullIndex) + " DEFAULT " + defaultLiteral + dataType.substring(notNullIndex);
    }
    
    private String appendNotNull(final String dataType, final ColumnDefinitionSegment columnDefinitionSegment) {
        return columnDefinitionSegment.isNotNull() && !dataType.toUpperCase().contains(NOT_NULL_CLAUSE) ? dataType + NOT_NULL_CLAUSE : dataType;
    }
    
    private Optional<SQLToken> getAddColumnPositionToken(final EncryptTable encryptTable, final AddColumnDefinitionSegment segment) {
        Optional<ColumnPositionSegment> columnPositionSegment = segment.getColumnPosition().filter(optional -> null != optional.getColumnName());
        if (columnPositionSegment.isPresent()) {
            String columnName = columnPositionSegment.get().getColumnName().getIdentifier().getValue();
            if (encryptTable.isEncryptColumn(columnName)) {
                return Optional.of(getPositionColumnToken(encryptTable.getEncryptColumn(columnName), segment.getColumnPosition().get()));
            }
        }
        return Optional.empty();
    }
    
    /**
     * 创建 {@link EncryptAlterTableToken} 作为返回值.
     *
     * @param encryptColumn 加密列
     * @param segment 语句片段
     * @return 位置列改写标记
     */
    private EncryptAlterTableToken getPositionColumnToken(final EncryptColumn encryptColumn, final ColumnPositionSegment segment) {
        return new EncryptAlterTableToken(segment.getColumnName().getStartIndex(), segment.getStopIndex(), encryptColumn.getCipher().getName(), null);
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedOperationException} 说明失败原因.
     *
     * @param encryptTable 加密表
     * @param segments 片段集合
     * @return 结果
     */
    private Collection<SQLToken> getModifyColumnTokens(final EncryptTable encryptTable, final Collection<ModifyColumnDefinitionSegment> segments) {
        Collection<SQLToken> result = new LinkedList<>();
        for (ModifyColumnDefinitionSegment each : segments) {
            String columnName = each.getColumnDefinition().getColumnName().getIdentifier().getValue();
            ShardingSpherePreconditions.checkState(!encryptTable.isEncryptColumn(columnName), () -> new UnsupportedOperationException("Unsupported operation 'modify' for the cipher column"));
            each.getColumnPosition().flatMap(optional -> getColumnPositionToken(encryptTable, optional)).ifPresent(result::add);
        }
        return result;
    }
    
    /**
     * 满足 {@code null == segment.getColumnName()}时返回 {@code Optional.empty()}.
     *
     * @param encryptTable 加密表
     * @param segment 语句片段
     * @return 匹配到的值，无匹配时为 Optional.empty()
     */
    private Optional<SQLToken> getColumnPositionToken(final EncryptTable encryptTable, final ColumnPositionSegment segment) {
        if (null == segment.getColumnName()) {
            return Optional.empty();
        }
        String columnName = segment.getColumnName().getIdentifier().getValue();
        return encryptTable.isEncryptColumn(columnName) ? Optional.of(getPositionColumnToken(encryptTable.getEncryptColumn(columnName), segment)) : Optional.empty();
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedOperationException} 说明失败原因.
     *
     * @param encryptTable 加密表
     * @param segments 片段集合
     * @return 结果
     */
    private Collection<SQLToken> getChangeColumnTokens(final EncryptTable encryptTable, final Collection<ChangeColumnDefinitionSegment> segments) {
        Collection<SQLToken> result = new LinkedList<>();
        for (ChangeColumnDefinitionSegment each : segments) {
            String columnName = each.getPreviousColumn().getIdentifier().getValue();
            ShardingSpherePreconditions.checkState(!encryptTable.isEncryptColumn(columnName), () -> new UnsupportedOperationException("Unsupported operation 'change' for the cipher column"));
            result.addAll(getChangeColumnTokens(encryptTable, each));
            each.getColumnPosition().flatMap(optional -> getColumnPositionToken(encryptTable, optional)).ifPresent(result::add);
        }
        return result;
    }
    
    /**
     * 完成 {@code getChangeColumnTokens} 后返回 {@code result}.
     *
     * @param encryptTable 加密表
     * @param segment 语句片段
     * @return 结果
     */
    private Collection<SQLToken> getChangeColumnTokens(final EncryptTable encryptTable, final ChangeColumnDefinitionSegment segment) {
        String previousColumnName = segment.getPreviousColumn().getIdentifier().getValue();
        String columnName = segment.getColumnDefinition().getColumnName().getIdentifier().getValue();
        isSameEncryptColumn(encryptTable, previousColumnName, columnName);
        if (!encryptTable.isEncryptColumn(columnName) || !encryptTable.isEncryptColumn(previousColumnName)) {
            return Collections.emptyList();
        }
        Collection<SQLToken> result = new LinkedList<>();
        EncryptColumn previousEncryptColumn = encryptTable.getEncryptColumn(previousColumnName);
        EncryptColumn encryptColumn = encryptTable.getEncryptColumn(columnName);
        result.addAll(getPreviousColumnTokens(previousEncryptColumn, segment));
        result.addAll(getColumnTokens(previousEncryptColumn, encryptColumn, segment));
        return result;
    }
    
    /**
     * 满足 {@code !previousEncryptor.isPresent() && !currentEncryptor.isPresent()}时提前结束本次处理.
     *
     * @param encryptTable 加密表
     * @param previousColumnName previous column name
     * @param columnName 列名
     */
    private void isSameEncryptColumn(final EncryptTable encryptTable, final String previousColumnName, final String columnName) {
        Optional<EncryptAlgorithm> previousEncryptor = encryptTable.findEncryptor(previousColumnName);
        Optional<EncryptAlgorithm> currentEncryptor = encryptTable.findEncryptor(columnName);
        if (!previousEncryptor.isPresent() && !currentEncryptor.isPresent()) {
            return;
        }
        ShardingSpherePreconditions.checkState(previousEncryptor.equals(currentEncryptor) && checkPreviousAndAfterHasSameColumnNumber(encryptTable, previousColumnName, columnName),
                () -> new EncryptColumnAlterException(encryptTable.getTable(), columnName, previousColumnName));
    }
    
    /**
     * 上层入口见 {@link #isSameEncryptColumn}.
     *
     * @param encryptTable 加密表
     * @param previousColumnName previous column name
     * @param columnName 列名
     * @return 条件满足时返回 true
     */
    private boolean checkPreviousAndAfterHasSameColumnNumber(final EncryptTable encryptTable, final String previousColumnName, final String columnName) {
        EncryptColumn previousEncryptColumn = encryptTable.getEncryptColumn(previousColumnName);
        EncryptColumn encryptColumn = encryptTable.getEncryptColumn(columnName);
        if (previousEncryptColumn.getAssistedQuery().isPresent() && !encryptColumn.getAssistedQuery().isPresent()) {
            return false;
        }
        if (previousEncryptColumn.getLikeQuery().isPresent() && !encryptColumn.getLikeQuery().isPresent()) {
            return false;
        }
        return previousEncryptColumn.getAssistedQuery().isPresent() || !encryptColumn.getAssistedQuery().isPresent();
    }
    
    /**
     * 处理 {@code getPreviousColumnTokens} 时使用 {@link RemoveToken}、{@link EncryptAlterTableToken}.
     *
     * @param previousEncryptColumn previous encrypt column
     * @param segment 语句片段
     * @return 结果
     */
    private Collection<SQLToken> getPreviousColumnTokens(final EncryptColumn previousEncryptColumn, final ChangeColumnDefinitionSegment segment) {
        Collection<SQLToken> result = new LinkedList<>();
        result.add(new RemoveToken(segment.getPreviousColumn().getStartIndex(), segment.getPreviousColumn().getStopIndex()));
        result.add(new EncryptAlterTableToken(segment.getPreviousColumn().getStopIndex() + 1, segment.getPreviousColumn().getStopIndex(), previousEncryptColumn.getCipher().getName(), null));
        return result;
    }
    
    /**
     * 处理 {@code getColumnTokens} 时使用 {@link RemoveToken}、{@link EncryptColumnToken}.
     *
     * @param previousEncryptColumn previous encrypt column
     * @param encryptColumn 加密列
     * @param segment 语句片段
     * @return 结果
     */
    private Collection<SQLToken> getColumnTokens(final EncryptColumn previousEncryptColumn, final EncryptColumn encryptColumn, final ChangeColumnDefinitionSegment segment) {
        Collection<SQLToken> result = new LinkedList<>();
        result.add(new RemoveToken(segment.getColumnDefinition().getColumnName().getStartIndex(), segment.getColumnDefinition().getStopIndex()));
        String cipherDataType = EncryptColumnDataType.DEFAULT_DATA_TYPE;
        result.add(new EncryptColumnToken(segment.getColumnDefinition().getStopIndex() + 1, segment.getColumnDefinition().getStopIndex(),
                encryptColumn.getCipher().getName(), cipherDataType));
        previousEncryptColumn.getAssistedQuery().ifPresent(item -> {
            String dataType = EncryptColumnDataType.DEFAULT_DATA_TYPE;
            result.add(createChangedDerivedColumnToken(item.getName(), encryptColumn.getAssistedQuery().map(AssistedQueryColumnItem::getName).orElse(""), dataType, segment));
        });
        previousEncryptColumn.getLikeQuery().ifPresent(item -> {
            String dataType = EncryptColumnDataType.DEFAULT_DATA_TYPE;
            result.add(createChangedDerivedColumnToken(item.getName(), encryptColumn.getLikeQuery().map(LikeQueryColumnItem::getName).orElse(""), dataType, segment));
        });
        return result;
    }
    
    /**
     * 创建 {@link EncryptColumnToken} 作为返回值.
     *
     * @param previousColumnName previous column name
     * @param currentColumnName 当前列名
     * @param dataType 数据类型
     * @param segment 语句片段
     * @return {@code EncryptColumnToken} 类型的结果
     */
    private EncryptColumnToken createChangedDerivedColumnToken(final String previousColumnName, final String currentColumnName, final String dataType,
                                                               final ChangeColumnDefinitionSegment segment) {
        return new EncryptColumnToken(segment.getStopIndex() + 1, segment.getStopIndex(), ", CHANGE COLUMN " + previousColumnName + " " + currentColumnName, dataType);
    }
    
    private List<SQLToken> getDropColumnTokens(final EncryptTable encryptTable, final Collection<DropColumnDefinitionSegment> segments) {
        return segments.stream().flatMap(each -> getDropColumnTokens(encryptTable, each).stream()).collect(Collectors.toList());
    }
    
    /**
     * 校验失败的分支使用 {@code UnsupportedOperationException} 说明失败原因.
     *
     * @param encryptTable 加密表
     * @param segment 语句片段
     * @return 结果
     */
    private Collection<SQLToken> getDropColumnTokens(final EncryptTable encryptTable, final DropColumnDefinitionSegment segment) {
        Collection<SQLToken> result = new LinkedList<>();
        for (ColumnSegment each : segment.getColumns()) {
            ShardingSpherePreconditions.checkState(
                    !encryptTable.isEncryptColumn(each.getQualifiedName()), () -> new UnsupportedOperationException("Unsupported operation 'drop' for the cipher column"));
        }
        return result;
    }
    
    /**
     * 合并删除列语句.
     *
     * @param dropSQLTokens drop SQL tokens
     * @param containsParentheses contains parentheses
     * @return 结果
     */
    private Collection<SQLToken> mergeDropColumnStatement(final List<SQLToken> dropSQLTokens, final boolean containsParentheses) {
        Collection<SQLToken> result = new LinkedList<>();
        Collection<String> dropColumns = new LinkedList<>();
        int lastStartIndex = -1;
        for (int i = 0; i < dropSQLTokens.size(); i++) {
            SQLToken token = dropSQLTokens.get(i);
            if (token instanceof RemoveToken) {
                result.add(0 == i ? token : new RemoveToken(lastStartIndex, token.getStopIndex()));
            } else {
                EncryptAlterTableToken encryptAlterTableToken = (EncryptAlterTableToken) token;
                dropColumns.add(encryptAlterTableToken.getColumnName());
                if (i == dropSQLTokens.size() - 1) {
                    result.add(new EncryptAlterTableToken(token.getStartIndex(), encryptAlterTableToken.getStopIndex(),
                            containsParentheses ? String.format("(%s)", String.join(",", dropColumns)) : String.join(",", dropColumns), "DROP COLUMN"));
                }
            }
            lastStartIndex = ((Substitutable) token).getStartIndex();
        }
        return result;
    }
}
