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

package org.apache.shardingsphere.infra.binder.context.segment.select.projection.impl;

import com.google.common.base.Strings;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.apache.shardingsphere.database.connector.core.metadata.database.enums.QuoteCharacter;
import org.apache.shardingsphere.database.connector.core.metadata.database.metadata.option.column.DialectColumnOption;
import org.apache.shardingsphere.database.connector.core.type.DatabaseType;
import org.apache.shardingsphere.database.connector.core.type.DatabaseTypeRegistry;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.Projection;
import org.apache.shardingsphere.infra.binder.context.segment.select.projection.extractor.ProjectionIdentifierExtractEngine;
import org.apache.shardingsphere.sql.parser.statement.core.enums.TableSourceType;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.ParenthesesSegment;
import org.apache.shardingsphere.sql.parser.statement.core.segment.generic.bound.ColumnSegmentBoundInfo;
import org.apache.shardingsphere.sql.parser.statement.core.value.identifier.IdentifierValue;

import java.util.Optional;

/**
 * SQL 绑定中的{@code ColumnProjection}，保存限定该名称的对象、名称、{@code alias}。
 * Common projection.
 */
@RequiredArgsConstructor
@Getter
@EqualsAndHashCode(exclude = "columnBoundInfo")
@ToString
public final class ColumnProjection implements Projection {
    
    private final IdentifierValue owner;
    
    private final IdentifierValue name;
    
    private final IdentifierValue alias;
    
    private final DatabaseType databaseType;
    
    private final ParenthesesSegment leftParentheses;
    
    private final ParenthesesSegment rightParentheses;
    
    private final ColumnSegmentBoundInfo columnBoundInfo;
    
    /** 结果列标签.  */
    private String columnLabel;
    
    private String columnName;
    
    public ColumnProjection(final String owner, final String name, final String alias, final DatabaseType databaseType) {
        this(null == owner ? null : new IdentifierValue(owner, QuoteCharacter.NONE), new IdentifierValue(name, QuoteCharacter.NONE),
                null == alias ? null : new IdentifierValue(alias, QuoteCharacter.NONE), databaseType, null, null, null);
    }
    
    public ColumnProjection(final IdentifierValue owner, final IdentifierValue name, final IdentifierValue alias, final DatabaseType databaseType) {
        this(owner, name, alias, databaseType, null, null, null);
    }
    
    public ColumnProjection(final IdentifierValue owner, final IdentifierValue name, final IdentifierValue alias, final DatabaseType databaseType,
                            final ParenthesesSegment leftParentheses, final ParenthesesSegment rightParentheses) {
        this(owner, name, alias, databaseType, leftParentheses, rightParentheses, null);
    }
    
    /**
     * 构造时同时保存限定该名称的对象与名称.
     *
     * @param owner 限定该名称的对象
     * @param name 名称
     * @param alias 别名
     * @param databaseType 数据库方言类型
     * @param leftParentheses left parentheses
     * @param rightParentheses right parentheses
     * @param columnBoundInfo 列绑定后的信息
     * @param initColumnNameAndLabel 初始化列名和标签
     */
    public ColumnProjection(final IdentifierValue owner, final IdentifierValue name, final IdentifierValue alias, final DatabaseType databaseType, final ParenthesesSegment leftParentheses,
                            final ParenthesesSegment rightParentheses, final ColumnSegmentBoundInfo columnBoundInfo, final boolean initColumnNameAndLabel) {
        this.owner = owner;
        this.name = name;
        this.alias = alias;
        this.databaseType = databaseType;
        this.leftParentheses = leftParentheses;
        this.rightParentheses = rightParentheses;
        this.columnBoundInfo = columnBoundInfo;
        if (initColumnNameAndLabel) {
            columnName = createColumnName(name, databaseType);
            columnLabel = createColumnLabel(name, databaseType);
        }
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get owner.
     *
     * @return owner
     */
    public Optional<IdentifierValue> getOwner() {
        return Optional.ofNullable(owner);
    }
    
    /**
     * 取得原始表。
     * Get original table.
     *
     * @return original table
     */
    public IdentifierValue getOriginalTable() {
        if (null != columnBoundInfo && TableSourceType.TEMPORARY_TABLE == columnBoundInfo.getTableSourceType()) {
            return columnBoundInfo.getOriginalTable();
        }
        if (null == columnBoundInfo || null == columnBoundInfo.getOriginalTable() || Strings.isNullOrEmpty(columnBoundInfo.getOriginalTable().getValue())) {
            return null == owner ? new IdentifierValue("") : owner;
        }
        return columnBoundInfo.getOriginalTable();
    }
    
    /**
     * 取得原始列。
     * Get original column.
     *
     * @return original column
     */
    public IdentifierValue getOriginalColumn() {
        return null == columnBoundInfo || null == columnBoundInfo.getOriginalColumn() || Strings.isNullOrEmpty(columnBoundInfo.getOriginalColumn().getValue()) ? name
                : columnBoundInfo.getOriginalColumn();
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get left parentheses.
     *
     * @return left parentheses
     */
    public Optional<ParenthesesSegment> getLeftParentheses() {
        return Optional.ofNullable(leftParentheses);
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果。
     * Get right parentheses.
     *
     * @return right parentheses
     */
    public Optional<ParenthesesSegment> getRightParentheses() {
        return Optional.ofNullable(rightParentheses);
    }
    
    /**
     * 取得列名.
     *
     * @see Projection#getColumnName
     */
    @Override
    public String getColumnName() {
        return null == columnName ? createColumnName(name, databaseType) : columnName;
    }
    
    /**
     * 取得结果列标签.
     *
     * @see Projection#getColumnLabel
     */
    @Override
    public String getColumnLabel() {
        return null == columnLabel ? createColumnLabel(name, databaseType) : columnLabel;
    }
    
    /**
     * 创建列名.构造过程使用 {@link ProjectionIdentifierExtractEngine}.
     *
     * @param name 名称
     * @param databaseType 数据库方言类型
     * @return {@code String} 类型的结果
     */
    private String createColumnName(final IdentifierValue name, final DatabaseType databaseType) {
        ProjectionIdentifierExtractEngine extractEngine = new ProjectionIdentifierExtractEngine(databaseType);
        DialectColumnOption columnOption = new DatabaseTypeRegistry(databaseType).getDialectDatabaseMetaData().getColumnOption();
        return columnOption.isColumnNameEqualsLabelInColumnProjection() ? getColumnLabel() : extractEngine.getIdentifierValue(name);
    }
    
    /**
     * 创建列标签.构造过程使用 {@link ProjectionIdentifierExtractEngine}.
     *
     * @param name 名称
     * @param databaseType 数据库方言类型
     * @return {@code String} 类型的结果
     */
    private String createColumnLabel(final IdentifierValue name, final DatabaseType databaseType) {
        ProjectionIdentifierExtractEngine extractEngine = new ProjectionIdentifierExtractEngine(databaseType);
        return getAlias().map(extractEngine::getIdentifierValue).orElseGet(() -> extractEngine.getIdentifierValue(name));
    }
    
    /**
     * 取得表达式.
     *
     * @see Projection#getExpression
     */
    @Override
    public String getExpression() {
        return null == owner ? name.getValue() : owner.getValue() + "." + name.getValue();
    }
    
    /**
     * 取 {@code Optional.ofNullable} 的返回值作为本次调用结果.
     *
     * @see Projection#getAlias
     */
    @Override
    public Optional<IdentifierValue> getAlias() {
        return Optional.ofNullable(alias);
    }
}
